package io.github.anthropicjava.exception;

/**
 * Exception thrown when the Anthropic API returns an error response (4xx, 5xx).
 */
public class AnthropicApiException extends AnthropicException {

    private final String errorType;
    private final String errorMessage;

    public AnthropicApiException(int statusCode, String errorType, String errorMessage) {
        super(String.format("Anthropic API error [%d] %s: %s", statusCode, errorType, errorMessage), statusCode);
        this.errorType = errorType;
        this.errorMessage = errorMessage;
    }

    public String getErrorType() {
        return errorType;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
