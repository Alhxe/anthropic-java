package io.github.anthropicjava.model.tool;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;
import java.util.Objects;

/**
 * Definition of a tool that Claude may invoke.
 *
 * <p>The {@code inputSchema} must be a JSON Schema object describing the
 * tool's expected input parameters.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class Tool {

    private final String name;
    private final String description;

    @JsonProperty("input_schema")
    private final Map<String, Object> inputSchema;

    private Tool(Builder builder) {
        this.name = Objects.requireNonNull(builder.name, "name must not be null");
        this.description = builder.description;
        this.inputSchema = Objects.requireNonNull(builder.inputSchema, "inputSchema must not be null");
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Map<String, Object> getInputSchema() {
        return inputSchema;
    }

    /**
     * Builder for {@link Tool}.
     */
    public static final class Builder {

        private String name;
        private String description;
        private Map<String, Object> inputSchema;

        private Builder() {
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder inputSchema(Map<String, Object> inputSchema) {
            this.inputSchema = inputSchema;
            return this;
        }

        public Tool build() {
            return new Tool(this);
        }
    }
}
