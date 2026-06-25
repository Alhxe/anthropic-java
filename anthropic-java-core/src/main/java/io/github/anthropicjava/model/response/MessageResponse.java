package io.github.anthropicjava.model.response;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.anthropicjava.model.MessageContent;
import io.github.anthropicjava.model.TextContent;
import io.github.anthropicjava.model.ToolUseContent;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Response from the Messages API endpoint.
 */
public final class MessageResponse {

    private final String id;
    private final String type;
    private final String role;
    private final List<MessageContent> content;
    private final String model;

    @JsonProperty("stop_reason")
    private final String stopReason;

    @JsonProperty("stop_sequence")
    private final String stopSequence;

    private final Usage usage;

    @JsonCreator
    public MessageResponse(
            @JsonProperty("id") String id,
            @JsonProperty("type") String type,
            @JsonProperty("role") String role,
            @JsonProperty("content") List<MessageContent> content,
            @JsonProperty("model") String model,
            @JsonProperty("stop_reason") String stopReason,
            @JsonProperty("stop_sequence") String stopSequence,
            @JsonProperty("usage") Usage usage) {
        this.id = id;
        this.type = type;
        this.role = role;
        this.content = content == null ? Collections.emptyList()
                : Collections.unmodifiableList(content);
        this.model = model;
        this.stopReason = stopReason;
        this.stopSequence = stopSequence;
        this.usage = usage;
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getRole() {
        return role;
    }

    public List<MessageContent> getContent() {
        return content;
    }

    public String getModel() {
        return model;
    }

    public String getStopReason() {
        return stopReason;
    }

    public String getStopSequence() {
        return stopSequence;
    }

    public Usage getUsage() {
        return usage;
    }

    /**
     * Convenience method returning the concatenated text from all text content
     * blocks in the response.
     *
     * @return the combined text, or an empty string if there is no text content
     */
    public String getText() {
        StringBuilder sb = new StringBuilder();
        for (MessageContent block : content) {
            if (block instanceof TextContent) {
                sb.append(((TextContent) block).getText());
            }
        }
        return sb.toString();
    }

    /**
     * Returns the first tool use block in the response, if any.
     */
    public Optional<ToolUseContent> firstToolUse() {
        for (MessageContent block : content) {
            if (block instanceof ToolUseContent) {
                return Optional.of((ToolUseContent) block);
            }
        }
        return Optional.empty();
    }
}
