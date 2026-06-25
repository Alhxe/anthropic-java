package io.github.anthropicjava.client;

import io.github.anthropicjava.http.HttpTransport;

import java.time.Duration;
import java.util.Objects;

/**
 * Main entry point for interacting with the Anthropic API.
 *
 * <p>Create an instance with {@link #builder()} and access API services through
 * the provided accessor methods, e.g. {@link #messages()}.
 *
 * <pre>{@code
 * AnthropicClient client = AnthropicClient.builder()
 *         .apiKey("sk-ant-...")
 *         .build();
 *
 * MessageResponse response = client.messages().create(request);
 * }</pre>
 *
 * <p>Instances are thread-safe and intended to be reused for the lifetime of
 * the application. Call {@link #close()} on shutdown to release the async
 * thread pool, or use try-with-resources for short-lived clients.
 */
public final class AnthropicClient implements AutoCloseable {

    private final HttpTransport transport;
    private final MessagesService messages;

    private AnthropicClient(AnthropicClientConfig config) {
        this.transport = new HttpTransport(config);
        this.messages = new MessagesService(transport);
    }

    /**
     * Creates a client from an existing configuration.
     */
    public static AnthropicClient create(AnthropicClientConfig config) {
        Objects.requireNonNull(config, "config must not be null");
        return new AnthropicClient(config);
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns the service for the Messages API.
     */
    public MessagesService messages() {
        return messages;
    }

    @Override
    public void close() {
        transport.close();
    }

    /**
     * Convenience builder that delegates to {@link AnthropicClientConfig.Builder}.
     */
    public static final class Builder {

        private final AnthropicClientConfig.Builder configBuilder = AnthropicClientConfig.builder();

        private Builder() {
        }

        public Builder apiKey(String apiKey) {
            configBuilder.apiKey(apiKey);
            return this;
        }

        public Builder apiKeyFromEnvironment() {
            configBuilder.apiKeyFromEnvironment();
            return this;
        }

        public Builder baseUrl(String baseUrl) {
            configBuilder.baseUrl(baseUrl);
            return this;
        }

        public Builder apiVersion(String apiVersion) {
            configBuilder.apiVersion(apiVersion);
            return this;
        }

        public Builder timeout(Duration timeout) {
            configBuilder.timeout(timeout);
            return this;
        }

        public Builder maxRetries(int maxRetries) {
            configBuilder.maxRetries(maxRetries);
            return this;
        }

        public Builder header(String name, String value) {
            configBuilder.header(name, value);
            return this;
        }

        public AnthropicClient build() {
            return new AnthropicClient(configBuilder.build());
        }
    }
}
