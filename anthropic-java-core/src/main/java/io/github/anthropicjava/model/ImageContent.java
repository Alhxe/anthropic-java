package io.github.anthropicjava.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Image content block, used to send images to Claude (vision).
 *
 * <pre>{@code
 * new ImageContent(ImageSource.base64("image/jpeg", base64Bytes));
 * new ImageContent(ImageSource.url("https://example.com/cat.jpg"));
 * }</pre>
 */
public final class ImageContent extends MessageContent {

    private final ImageSource source;

    @JsonCreator
    public ImageContent(@JsonProperty("source") ImageSource source) {
        this.source = source;
    }

    @Override
    @JsonIgnore
    public String getType() {
        return "image";
    }

    public ImageSource getSource() {
        return source;
    }
}
