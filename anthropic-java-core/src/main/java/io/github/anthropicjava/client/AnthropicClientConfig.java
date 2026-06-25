package io.github.anthropicjava.client;

import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Immutable configuration for the Anthropic client.
 */
public final class AnthropicClientConfig {

    private static final String DEFAULT_BASE_URL = "https://api.anthropic.com";
    private static final String DEFAULT_API_VERSION = "2023-06-01";
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(60);
    private static final int DEFAULT_MAX_RETRIES = 2;

    private final String apiKey;
    private final String baseUrl;
    private final String apiVersion;
    private final Duration timeout;
    private final int maxRetries;
    private final Map<String, String> headers;

    private AnthropicClientConfig(Builder builder) {
        if (builder.apiKey == null || builder.apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "apiKey must not be null or blank. Set it explicitly or via the ANTHROPIC_API_KEY environment variable.");
        }
        this.apiKey = builder.apiKey;
        this.baseUrl = builder.baseUrl;
        this.apiVersion = builder.apiVersion;
        this.timeout = builder.timeout;
        this.maxRetries = builder.maxRetries;
        this.headers = Collections.unmodifiableMap(new LinkedHashMap<>(builder.headers));
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getApiVersion() {
        return apiVersion;
    }

    public Duration getTimeout() {
        return timeout;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    /**
     * Extra headers sent with every request (e.g. {@code anthropic-beta}).
     */
    public Map<String, String> getHeaders() {
        return headers;
    }

    /**
     * Builder for {@link AnthropicClientConfig}.
     */
    public static final class Builder {

        private String apiKey;
        private String baseUrl = DEFAULT_BASE_URL;
        private String apiVersion = DEFAULT_API_VERSION;
        private Duration timeout = DEFAULT_TIMEOUT;
        private int maxRetries = DEFAULT_MAX_RETRIES;
        private final Map<String, String> headers = new LinkedHashMap<>();

        private Builder() {
        }

        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        /**
         * Reads the API key from the {@code ANTHROPIC_API_KEY} environment variable.
         */
        public Builder apiKeyFromEnvironment() {
            this.apiKey = System.getenv("ANTHROPIC_API_KEY");
            return this;
        }

        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        public Builder apiVersion(String apiVersion) {
            this.apiVersion = apiVersion;
            return this;
        }

        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        public Builder maxRetries(int maxRetries) {
            if (maxRetries < 0) {
                throw new IllegalArgumentException("maxRetries must not be negative");
            }
            this.maxRetries = maxRetries;
            return this;
        }

        /**
         * Adds an extra header sent with every request. Useful for beta features,
         * e.g. {@code header("anthropic-beta", "prompt-caching-2024-07-31")}.
         */
        public Builder header(String name, String value) {
            this.headers.put(name, value);
            return this;
        }

        public AnthropicClientConfig build() {
            return new AnthropicClientConfig(this);
        }
    }
}
