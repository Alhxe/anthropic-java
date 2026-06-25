package io.github.anthropicjava.exception;

/**
 * Exception thrown when the API key is invalid or missing (HTTP 401).
 */
public class AuthenticationException extends AnthropicApiException {

    public AuthenticationException(String errorMessage) {
        super(401, "authentication_error", errorMessage);
    }
}
