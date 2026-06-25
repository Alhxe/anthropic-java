package io.github.anthropicjava.model.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.anthropicjava.model.ClaudeModel;
import io.github.anthropicjava.model.Message;
import io.github.anthropicjava.model.MessageContent;
import io.github.anthropicjava.model.TextContent;
import io.github.anthropicjava.model.tool.Tool;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Request body for the Messages API endpoint.
 *
 * <p>Build instances using {@link #builder()}, or derive a modified copy from an
 * existing request via {@link #toBuilder()}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class MessageRequest {

    private final String model;

    @JsonProperty("max_tokens")
    private final int maxTokens;

    private final List<Message> messages;

    private final Object system;

    private final Double temperature;

    @JsonProperty("top_p")
    private final Double topP;

    @JsonProperty("top_k")
    private final Integer topK;

    @JsonProperty("stop_sequences")
    private final List<String> stopSequences;

    private final List<Tool> tools;

    @JsonProperty("tool_choice")
    private final Object toolChoice;

    private final Map<String, Object> metadata;

    private final Boolean stream;

    private MessageRequest(Builder builder) {
        this.model = Objects.requireNonNull(builder.model, "model must not be null");
        if (builder.maxTokens <= 0) {
            throw new IllegalArgumentException("maxTokens must be greater than 0");
        }
        if (builder.messages.isEmpty()) {
            throw new IllegalArgumentException("at least one message is required");
        }
        this.maxTokens = builder.maxTokens;
        this.messages = Collections.unmodifiableList(new ArrayList<>(builder.messages));
        this.system = builder.system;
        this.temperature = builder.temperature;
        this.topP = builder.topP;
        this.topK = builder.topK;
        this.stopSequences = builder.stopSequences == null ? null
                : Collections.unmodifiableList(new ArrayList<>(builder.stopSequences));
        this.tools = builder.tools.isEmpty() ? null
                : Collections.unmodifiableList(new ArrayList<>(builder.tools));
        this.toolChoice = builder.toolChoice;
        this.metadata = builder.metadata == null ? null
                : Collections.unmodifiableMap(new LinkedHashMap<>(builder.metadata));
        this.stream = builder.stream;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getModel() {
        return model;
    }

    public int getMaxTokens() {
        return maxTokens;
    }

    public List<Message> getMessages() {
        return messages;
    }

    /**
     * The system prompt, either a {@link String} or a list of content blocks.
     */
    public Object getSystem() {
        return system;
    }

    public Double getTemperature() {
        return temperature;
    }

    public Double getTopP() {
        return topP;
    }

    public Integer getTopK() {
        return topK;
    }

    public List<String> getStopSequences() {
        return stopSequences;
    }

    public List<Tool> getTools() {
        return tools;
    }

    public Object getToolChoice() {
        return toolChoice;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public Boolean getStream() {
        return stream;
    }

    /**
     * Returns a builder pre-populated with this request's values, for deriving a
     * modified copy.
     */
    public Builder toBuilder() {
        Builder b = new Builder();
        b.model = this.model;
        b.maxTokens = this.maxTokens;
        b.messages.addAll(this.messages);
        b.system = this.system;
        b.temperature = this.temperature;
        b.topP = this.topP;
        b.topK = this.topK;
        if (this.stopSequences != null) {
            b.stopSequences = new ArrayList<>(this.stopSequences);
        }
        if (this.tools != null) {
            b.tools.addAll(this.tools);
        }
        b.toolChoice = this.toolChoice;
        if (this.metadata != null) {
            b.metadata = new LinkedHashMap<>(this.metadata);
        }
        b.stream = this.stream;
        return b;
    }

    /**
     * Returns a copy of this request with streaming enabled or disabled.
     * Used internally so callers don't need to set the flag manually.
     */
    public MessageRequest withStream(boolean streamEnabled) {
        return toBuilder().stream(streamEnabled).build();
    }

    /**
     * Builder for {@link MessageRequest}.
     */
    public static final class Builder {

        private String model;
        private int maxTokens;
        private final List<Message> messages = new ArrayList<>();
        private Object system;
        private Double temperature;
        private Double topP;
        private Integer topK;
        private List<String> stopSequences;
        private final List<Tool> tools = new ArrayList<>();
        private Object toolChoice;
        private Map<String, Object> metadata;
        private Boolean stream;

        private Builder() {
        }

        public Builder model(ClaudeModel model) {
            this.model = model.getModelId();
            return this;
        }

        public Builder model(String model) {
            this.model = model;
            return this;
        }

        public Builder maxTokens(int maxTokens) {
            this.maxTokens = maxTokens;
            return this;
        }

        public Builder messages(List<Message> messages) {
            this.messages.clear();
            this.messages.addAll(messages);
            return this;
        }

        public Builder addMessage(Message message) {
            this.messages.add(message);
            return this;
        }

        public Builder addUserMessage(String text) {
            this.messages.add(Message.user(text));
            return this;
        }

        /**
         * Adds a user message with explicit content blocks (e.g. text + image).
         */
        public Builder addUserMessage(MessageContent... content) {
            this.messages.add(Message.user(Arrays.asList(content)));
            return this;
        }

        public Builder addAssistantMessage(String text) {
            this.messages.add(Message.assistant(text));
            return this;
        }

        public Builder system(String system) {
            this.system = system;
            return this;
        }

        /**
         * Sets the system prompt as a list of content blocks, e.g. to mark part
         * of it as cacheable.
         */
        public Builder system(List<TextContent> system) {
            this.system = system;
            return this;
        }

        public Builder temperature(Double temperature) {
            if (temperature != null && (temperature < 0.0 || temperature > 1.0)) {
                throw new IllegalArgumentException("temperature must be between 0.0 and 1.0");
            }
            this.temperature = temperature;
            return this;
        }

        public Builder topP(Double topP) {
            this.topP = topP;
            return this;
        }

        public Builder topK(Integer topK) {
            this.topK = topK;
            return this;
        }

        public Builder stopSequences(List<String> stopSequences) {
            this.stopSequences = stopSequences;
            return this;
        }

        public Builder tools(List<Tool> tools) {
            this.tools.clear();
            this.tools.addAll(tools);
            return this;
        }

        public Builder addTool(Tool tool) {
            this.tools.add(tool);
            return this;
        }

        /**
         * Sets the {@code tool_choice} field. Pass a map matching the API shape,
         * e.g. {@code Map.of("type", "auto")} or
         * {@code Map.of("type", "tool", "name", "get_weather")}.
         */
        public Builder toolChoice(Object toolChoice) {
            this.toolChoice = toolChoice;
            return this;
        }

        public Builder metadata(Map<String, Object> metadata) {
            this.metadata = metadata;
            return this;
        }

        public Builder stream(boolean stream) {
            this.stream = stream;
            return this;
        }

        public MessageRequest build() {
            return new MessageRequest(this);
        }
    }
}
