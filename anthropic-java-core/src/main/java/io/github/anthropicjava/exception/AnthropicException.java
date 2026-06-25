package io.github.anthropicjava.exception;

/**
 * Base exception for all Anthropic SDK errors.
 */
public class AnthropicException extends RuntimeException {

    /**
     * Status code used when the error did not originate from an HTTP response
     * (e.g. a connection failure or serialization error).
     */
    public static final int NO_STATUS = 0;

    private final int statusCode;

    public AnthropicException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public AnthropicException(String message, int statusCode, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
