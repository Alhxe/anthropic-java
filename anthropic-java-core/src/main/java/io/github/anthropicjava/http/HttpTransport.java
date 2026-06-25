package io.github.anthropicjava.http;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.anthropicjava.client.AnthropicClientConfig;
import io.github.anthropicjava.exception.AnthropicApiException;
import io.github.anthropicjava.exception.AnthropicException;
import io.github.anthropicjava.exception.AuthenticationException;
import io.github.anthropicjava.exception.RateLimitException;
import io.github.anthropicjava.util.JsonMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Low-level HTTP transport built on the JDK {@link HttpClient}.
 *
 * <p>Handles header injection, JSON (de)serialization, retry with exponential
 * backoff (honouring {@code Retry-After}) for transient failures, and mapping of
 * error responses to typed exceptions.
 */
public final class HttpTransport {

    private static final Logger log = LoggerFactory.getLogger(HttpTransport.class);

    private static final Duration MAX_CONNECT_TIMEOUT = Duration.ofSeconds(10);
    private static final String USER_AGENT = "anthropic-java/"
            + Optional.ofNullable(HttpTransport.class.getPackage().getImplementationVersion()).orElse("dev");

    private final AnthropicClientConfig config;
    private final HttpClient httpClient;
    private final ObjectMapper mapper;
    private final ExecutorService asyncExecutor;

    public HttpTransport(AnthropicClientConfig config) {
        this.config = config;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(connectTimeout(config.getTimeout()))
                .build();
        this.mapper = JsonMapper.getInstance();
        this.asyncExecutor = Executors.newCachedThreadPool(runnable -> {
            Thread thread = new Thread(runnable, "anthropic-async");
            thread.setDaemon(true);
            return thread;
        });
    }

    /**
     * Releases resources held by this transport (the async thread pool). The
     * underlying JDK {@link HttpClient} requires no explicit shutdown on Java 11.
     */
    public void close() {
        asyncExecutor.shutdown();
    }

    private static Duration connectTimeout(Duration requestTimeout) {
        return requestTimeout.compareTo(MAX_CONNECT_TIMEOUT) < 0 ? requestTimeout : MAX_CONNECT_TIMEOUT;
    }

    /**
     * Executes a POST request with a JSON body and deserializes the response.
     *
     * @param path         the API path (e.g. {@code /v1/messages})
     * @param body         the request payload to serialize as JSON
     * @param responseType the type to deserialize the response into
     * @return the deserialized response
     */
    public <T> T post(String path, Object body, Class<T> responseType) {
        String json = serialize(body);
        HttpRequest request = baseRequestBuilder(path)
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = executeWithRetry(request,
                HttpResponse.BodyHandlers.ofString());
        ensureSuccess(response.statusCode(), response.body(), retryAfterSeconds(response));
        return deserialize(response.body(), responseType);
    }

    /**
     * Asynchronous variant of {@link #post(String, Object, Class)}. The blocking
     * call (including retries) runs on a dedicated daemon thread pool.
     */
    public <T> CompletableFuture<T> postAsync(String path, Object body, Class<T> responseType) {
        return CompletableFuture.supplyAsync(() -> post(path, body, responseType), asyncExecutor);
    }

    /**
     * Executes a POST request and returns the raw response body as a stream,
     * used for Server-Sent Events.
     */
    public InputStream postStream(String path, Object body) {
        String json = serialize(body);
        HttpRequest request = baseRequestBuilder(path)
                .header("Accept", "text/event-stream")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();

        HttpResponse<InputStream> response = executeWithRetry(request,
                HttpResponse.BodyHandlers.ofInputStream());
        if (response.statusCode() >= 400) {
            ensureSuccess(response.statusCode(), readBody(response.body()), retryAfterSeconds(response));
        }
        return response.body();
    }

    private HttpRequest.Builder baseRequestBuilder(String path) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(config.getBaseUrl() + path))
                .timeout(config.getTimeout())
                .header("Content-Type", "application/json")
                .header("User-Agent", USER_AGENT)
                .header("x-api-key", config.getApiKey())
                .header("anthropic-version", config.getApiVersion());
        config.getHeaders().forEach(builder::header);
        return builder;
    }

    private <T> HttpResponse<T> executeWithRetry(HttpRequest request,
                                                 HttpResponse.BodyHandler<T> handler) {
        int attempt = 0;
        while (true) {
            try {
                HttpResponse<T> response = httpClient.send(request, handler);
                int status = response.statusCode();
                if (isRetryable(status) && attempt < config.getMaxRetries()) {
                    closeQuietly(response.body());
                    backoff(attempt, retryAfterSeconds(response));
                    attempt++;
                    log.debug("Retrying request after status {} (attempt {})", status, attempt);
                    continue;
                }
                return response;
            } catch (IOException e) {
                if (attempt < config.getMaxRetries()) {
                    backoff(attempt, null);
                    attempt++;
                    log.debug("Retrying request after I/O error (attempt {})", attempt);
                    continue;
                }
                throw new AnthropicException("I/O error during request", AnthropicException.NO_STATUS, e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new AnthropicException("Request interrupted", AnthropicException.NO_STATUS, e);
            }
        }
    }

    private boolean isRetryable(int status) {
        return status == 429 || status == 500 || status == 502 || status == 503 || status == 529;
    }

    private Long retryAfterSeconds(HttpResponse<?> response) {
        return response.headers().firstValue("retry-after")
                .map(value -> {
                    try {
                        return Long.parseLong(value.trim());
                    } catch (NumberFormatException e) {
                        return null;
                    }
                })
                .orElse(null);
    }

    private void backoff(int attempt, Long retryAfterSeconds) {
        long base = retryAfterSeconds != null && retryAfterSeconds > 0
                ? retryAfterSeconds * 1000L
                : (long) (Math.pow(2, attempt) * 500);
        long jitter = ThreadLocalRandom.current().nextLong(base / 4 + 1);
        try {
            Thread.sleep(base + jitter);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void ensureSuccess(int statusCode, String body, Long retryAfterSeconds) {
        if (statusCode < 400) {
            return;
        }
        String errorType = "api_error";
        String errorMessage = body;
        try {
            JsonNode root = mapper.readTree(body);
            JsonNode error = root.path("error");
            if (!error.isMissingNode()) {
                errorType = error.path("type").asText(errorType);
                errorMessage = error.path("message").asText(errorMessage);
            }
        } catch (IOException ignored) {
            // Fall back to the raw body if it is not valid JSON.
        }

        switch (statusCode) {
            case 401:
                throw new AuthenticationException(errorMessage);
            case 429:
                throw new RateLimitException(errorMessage, retryAfterSeconds);
            default:
                throw new AnthropicApiException(statusCode, errorType, errorMessage);
        }
    }

    private String serialize(Object body) {
        try {
            return mapper.writeValueAsString(body);
        } catch (IOException e) {
            throw new AnthropicException("Failed to serialize request body", AnthropicException.NO_STATUS, e);
        }
    }

    private <T> T deserialize(String body, Class<T> type) {
        try {
            return mapper.readValue(body, type);
        } catch (IOException e) {
            throw new AnthropicException("Failed to deserialize response body", AnthropicException.NO_STATUS, e);
        }
    }

    private String readBody(InputStream in) {
        try {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "";
        }
    }

    private void closeQuietly(Object body) {
        if (body instanceof AutoCloseable) {
            try {
                ((AutoCloseable) body).close();
            } catch (Exception ignored) {
                // best effort
            }
        }
    }
}
