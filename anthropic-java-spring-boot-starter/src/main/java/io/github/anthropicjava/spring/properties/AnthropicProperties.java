package io.github.anthropicjava.spring.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Configuration properties for the Anthropic Java Spring Boot starter.
 *
 * <p>Bind under the {@code anthropic} prefix, e.g.:
 *
 * <pre>{@code
 * anthropic:
 *   api-key: ${ANTHROPIC_API_KEY}
 *   timeout: 60s
 *   max-retries: 2
 * }</pre>
 */
@ConfigurationProperties(prefix = "anthropic")
public class AnthropicProperties {

    /**
     * API key used to authenticate with the Anthropic API.
     */
    private String apiKey;

    /**
     * Base URL of the Anthropic API.
     */
    private String baseUrl = "https://api.anthropic.com";

    /**
     * API version header sent with every request.
     */
    private String apiVersion = "2023-06-01";

    /**
     * Per-request timeout.
     */
    private Duration timeout = Duration.ofSeconds(60);

    /**
     * Maximum number of retries for transient failures.
     */
    private int maxRetries = 2;

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getApiVersion() {
        return apiVersion;
    }

    public void setApiVersion(String apiVersion) {
        this.apiVersion = apiVersion;
    }

    public Duration getTimeout() {
        return timeout;
    }

    public void setTimeout(Duration timeout) {
        this.timeout = timeout;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(int maxRetries) {
        this.maxRetries = maxRetries;
    }
}
