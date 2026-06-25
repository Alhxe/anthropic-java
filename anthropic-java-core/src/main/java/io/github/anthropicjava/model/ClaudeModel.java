package io.github.anthropicjava.model;

/**
 * Supported Claude models.
 *
 * <p>Use the constants defined here to avoid hardcoding model strings.
 * New models will be added as they become available.
 */
public enum ClaudeModel {

    CLAUDE_HAIKU_4_5("claude-haiku-4-5-20251001"),
    CLAUDE_SONNET_4_6("claude-sonnet-4-6"),
    CLAUDE_OPUS_4_6("claude-opus-4-6"),
    CLAUDE_OPUS_4_7("claude-opus-4-7"),
    CLAUDE_OPUS_4_8("claude-opus-4-8"),
    CLAUDE_FABLE_5("claude-fable-5");

    private final String modelId;

    ClaudeModel(String modelId) {
        this.modelId = modelId;
    }

    public String getModelId() {
        return modelId;
    }

    @Override
    public String toString() {
        return modelId;
    }
}
