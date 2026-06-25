package io.github.anthropicjava.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A single message in a conversation, consisting of a role and one or more
 * content blocks.
 */
public final class Message {

    private final Role role;
    private final List<MessageContent> content;

    @JsonCreator
    public Message(
            @JsonProperty("role") Role role,
            @JsonProperty("content") List<MessageContent> content) {
        this.role = Objects.requireNonNull(role, "role must not be null");
        this.content = content == null ? Collections.emptyList()
                : Collections.unmodifiableList(content);
    }

    /**
     * Convenience factory for a simple text message.
     *
     * @param role the author role
     * @param text the message text
     * @return a new message with a single text content block
     */
    public static Message ofText(Role role, String text) {
        return new Message(role, List.of(new TextContent(text)));
    }

    /**
     * Factory for a message with explicit content blocks (e.g. text + image).
     */
    public static Message of(Role role, List<MessageContent> content) {
        return new Message(role, content);
    }

    /**
     * Convenience factory for a user text message.
     */
    public static Message user(String text) {
        return ofText(Role.USER, text);
    }

    /**
     * Convenience factory for a user message with explicit content blocks.
     */
    public static Message user(List<MessageContent> content) {
        return new Message(Role.USER, content);
    }

    /**
     * Convenience factory for an assistant text message.
     */
    public static Message assistant(String text) {
        return ofText(Role.ASSISTANT, text);
    }

    public Role getRole() {
        return role;
    }

    public List<MessageContent> getContent() {
        return content;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Message)) {
            return false;
        }
        Message message = (Message) o;
        return role == message.role && content.equals(message.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(role, content);
    }
}
