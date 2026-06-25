package io.github.anthropicjava.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Base type for a content block within a message.
 *
 * <p>Concrete block types live in their own files: {@link TextContent},
 * {@link ToolUseContent} and {@link ToolResultContent}. Jackson resolves the
 * subtype from the {@code type} discriminator on the wire.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = TextContent.class, name = "text"),
    @JsonSubTypes.Type(value = ImageContent.class, name = "image"),
    @JsonSubTypes.Type(value = ToolUseContent.class, name = "tool_use"),
    @JsonSubTypes.Type(value = ToolResultContent.class, name = "tool_result")
})
public abstract class MessageContent {

    @JsonIgnore
    public abstract String getType();
}
