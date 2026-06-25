package io.github.anthropicjava.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Collections;
import java.util.Map;

/**
 * Plain text content block.
 *
 * <p>A block can be marked cacheable via {@link #cacheable(String)}, which emits
 * {@code cache_control: {"type": "ephemeral"}}. Combined with the
 * {@code anthropic-beta: prompt-caching-*} header, the API caches the prefix up
 * to and including this block, so repeated large prompts are billed and
 * processed at a fraction of the cost.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class TextContent extends MessageContent {

    private final String text;

    @JsonProperty("cache_control")
    private final Map<String, Object> cacheControl;

    public TextContent(@JsonProperty("text") String text) {
        this(text, null);
    }

    private TextContent(String text, Map<String, Object> cacheControl) {
        this.text = text;
        this.cacheControl = cacheControl;
    }

    /**
     * Creates a cacheable text block (ephemeral cache).
     */
    public static TextContent cacheable(String text) {
        return new TextContent(text, Collections.singletonMap("type", "ephemeral"));
    }

    @Override
    @JsonIgnore
    public String getType() {
        return "text";
    }

    public String getText() {
        return text;
    }

    /**
     * The {@code cache_control} marker, or {@code null} if this block is not
     * cacheable.
     */
    public Map<String, Object> getCacheControl() {
        return cacheControl;
    }
}
