package io.github.anthropicjava.model.stream;

import io.github.anthropicjava.model.response.Usage;

/**
 * A single Server-Sent Event emitted during a streaming message response.
 *
 * <p>The Anthropic streaming API emits several event types. This type exposes
 * the parts useful to most consumers:
 * <ul>
 *   <li>incremental assistant text via {@link #getTextDelta()}
 *       ({@code content_block_delta} / {@code text_delta});</li>
 *   <li>incremental tool-call JSON via {@link #getPartialJson()}
 *       ({@code content_block_delta} / {@code input_json_delta});</li>
 *   <li>the final {@code stop_reason} and {@link Usage} via
 *       {@link #getStopReason()} / {@link #getUsage()} ({@code message_delta}).</li>
 * </ul>
 */
public final class StreamEvent {

    private final String type;
    private final String textDelta;
    private final String partialJson;
    private final String stopReason;
    private final Usage usage;
    private final boolean done;

    private StreamEvent(String type, String textDelta, String partialJson,
                        String stopReason, Usage usage, boolean done) {
        this.type = type;
        this.textDelta = textDelta;
        this.partialJson = partialJson;
        this.stopReason = stopReason;
        this.usage = usage;
        this.done = done;
    }

    public static StreamEvent text(String type, String textDelta) {
        return new StreamEvent(type, textDelta, null, null, null, false);
    }

    public static StreamEvent inputJson(String type, String partialJson) {
        return new StreamEvent(type, null, partialJson, null, null, false);
    }

    public static StreamEvent messageDelta(String type, String stopReason, Usage usage) {
        return new StreamEvent(type, null, null, stopReason, usage, false);
    }

    public static StreamEvent of(String type) {
        return new StreamEvent(type, null, null, null, null, false);
    }

    public static StreamEvent done(String type) {
        return new StreamEvent(type, null, null, null, null, true);
    }

    public String getType() {
        return type;
    }

    /**
     * The incremental assistant text produced by this event, or {@code null} if
     * the event carries no text delta.
     */
    public String getTextDelta() {
        return textDelta;
    }

    public boolean hasTextDelta() {
        return textDelta != null && !textDelta.isEmpty();
    }

    /**
     * The incremental tool-input JSON fragment produced by this event, or
     * {@code null} if the event carries no tool-input delta. Fragments must be
     * concatenated across events to reconstruct the full tool input.
     */
    public String getPartialJson() {
        return partialJson;
    }

    public boolean hasPartialJson() {
        return partialJson != null && !partialJson.isEmpty();
    }

    /**
     * The reason generation stopped, present on the terminal {@code message_delta}
     * event, or {@code null} otherwise.
     */
    public String getStopReason() {
        return stopReason;
    }

    /**
     * Cumulative token usage, present on the {@code message_delta} event, or
     * {@code null} otherwise.
     */
    public Usage getUsage() {
        return usage;
    }

    /**
     * Whether this event signals the end of the stream.
     */
    public boolean isDone() {
        return done;
    }
}
