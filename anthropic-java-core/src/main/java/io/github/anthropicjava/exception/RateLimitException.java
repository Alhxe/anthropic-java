package io.github.anthropicjava.exception;

import java.util.Optional;

/**
 * Exception thrown when the Anthropic API rate limit is exceeded (HTTP 429).
 */
public class RateLimitException extends AnthropicApiException {

    private final Long retryAfterSeconds;

    public RateLimitException(String errorMessage) {
        this(errorMessage, null);
    }

    public RateLimitException(String errorMessage, Long retryAfterSeconds) {
        super(429, "rate_limit_error", errorMessage);
        this.retryAfterSeconds = retryAfterSeconds;
    }

    /**
     * The value of the {@code Retry-After} response header, in seconds, if the
     * server provided one.
     */
    public Optional<Long> getRetryAfterSeconds() {
        return Optional.ofNullable(retryAfterSeconds);
    }
}
