package io.github.anthropicjava.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

/**
 * Provides a shared, pre-configured Jackson {@link ObjectMapper} for the SDK.
 *
 * <p>The mapper ignores unknown properties so that new fields added by the API
 * do not break deserialization.
 */
public final class JsonMapper {

    private static final ObjectMapper INSTANCE = create();

    private JsonMapper() {
    }

    private static ObjectMapper create() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        return mapper;
    }

    /**
     * Returns the shared {@link ObjectMapper} instance. The returned mapper is
     * thread-safe for read and write operations.
     */
    public static ObjectMapper getInstance() {
        return INSTANCE;
    }
}
