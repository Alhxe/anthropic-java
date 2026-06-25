package io.github.anthropicjava.model.response;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Token usage information returned with a message response.
 */
public final class Usage {

    @JsonProperty("input_tokens")
    private final int inputTokens;

    @JsonProperty("output_tokens")
    private final int outputTokens;

    @JsonProperty("cache_creation_input_tokens")
    private final Integer cacheCreationInputTokens;

    @JsonProperty("cache_read_input_tokens")
    private final Integer cacheReadInputTokens;

    @JsonCreator
    public Usage(
            @JsonProperty("input_tokens") int inputTokens,
            @JsonProperty("output_tokens") int outputTokens,
            @JsonProperty("cache_creation_input_tokens") Integer cacheCreationInputTokens,
            @JsonProperty("cache_read_input_tokens") Integer cacheReadInputTokens) {
        this.inputTokens = inputTokens;
        this.outputTokens = outputTokens;
        this.cacheCreationInputTokens = cacheCreationInputTokens;
        this.cacheReadInputTokens = cacheReadInputTokens;
    }

    public int getInputTokens() {
        return inputTokens;
    }

    public int getOutputTokens() {
        return outputTokens;
    }

    /**
     * Tokens written to the prompt cache on this request, or {@code null} if
     * caching was not used.
     */
    public Integer getCacheCreationInputTokens() {
        return cacheCreationInputTokens;
    }

    /**
     * Tokens read from the prompt cache on this request, or {@code null} if
     * caching was not used.
     */
    public Integer getCacheReadInputTokens() {
        return cacheReadInputTokens;
    }

    public int getTotalTokens() {
        return inputTokens + outputTokens;
    }
}
