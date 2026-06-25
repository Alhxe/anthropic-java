package io.github.anthropicjava.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Tool result content block — the result of a tool call to send back to Claude.
 *
 * <p>The {@code content} may be a plain {@link String} or a structured value
 * (e.g. a list of content blocks for image results), matching what the API
 * accepts.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class ToolResultContent extends MessageContent {

    @JsonProperty("tool_use_id")
    private final String toolUseId;

    private final Object content;

    @JsonCreator
    public ToolResultContent(
            @JsonProperty("tool_use_id") String toolUseId,
            @JsonProperty("content") Object content) {
        this.toolUseId = toolUseId;
        this.content = content;
    }

    /**
     * Convenience constructor for a plain-text tool result.
     */
    public ToolResultContent(String toolUseId, String content) {
        this(toolUseId, (Object) content);
    }

    @Override
    @JsonIgnore
    public String getType() {
        return "tool_result";
    }

    public String getToolUseId() {
        return toolUseId;
    }

    public Object getContent() {
        return content;
    }
}
