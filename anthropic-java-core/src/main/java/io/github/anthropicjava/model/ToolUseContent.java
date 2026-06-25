package io.github.anthropicjava.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Tool use content block — Claude is requesting to call a tool.
 */
public final class ToolUseContent extends MessageContent {

    private final String id;
    private final String name;
    private final Object input;

    public ToolUseContent(
            @JsonProperty("id") String id,
            @JsonProperty("name") String name,
            @JsonProperty("input") Object input) {
        this.id = id;
        this.name = name;
        this.input = input;
    }

    @Override
    @JsonIgnore
    public String getType() {
        return "tool_use";
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Object getInput() {
        return input;
    }
}
