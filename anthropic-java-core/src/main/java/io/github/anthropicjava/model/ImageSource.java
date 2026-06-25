package io.github.anthropicjava.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Source of an {@link ImageContent} block. Either a base64-encoded payload or a
 * URL, matching the two shapes the API accepts.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class ImageSource {

    private final String type;

    @JsonProperty("media_type")
    private final String mediaType;

    private final String data;

    private final String url;

    @JsonCreator
    public ImageSource(
            @JsonProperty("type") String type,
            @JsonProperty("media_type") String mediaType,
            @JsonProperty("data") String data,
            @JsonProperty("url") String url) {
        this.type = type;
        this.mediaType = mediaType;
        this.data = data;
        this.url = url;
    }

    /**
     * Creates a base64 image source, e.g.
     * {@code base64("image/jpeg", "/9j/4AAQ...")}.
     */
    public static ImageSource base64(String mediaType, String data) {
        return new ImageSource("base64", mediaType, data, null);
    }

    /**
     * Creates a URL image source.
     */
    public static ImageSource url(String url) {
        return new ImageSource("url", null, null, url);
    }

    public String getType() {
        return type;
    }

    public String getMediaType() {
        return mediaType;
    }

    public String getData() {
        return data;
    }

    public String getUrl() {
        return url;
    }
}
