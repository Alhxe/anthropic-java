package io.github.anthropicjava.http;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.anthropicjava.exception.AnthropicException;
import io.github.anthropicjava.model.response.Usage;
import io.github.anthropicjava.model.stream.StreamEvent;
import io.github.anthropicjava.util.JsonMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Parses an Anthropic Server-Sent Events stream into a lazy {@link Stream} of
 * {@link StreamEvent} objects.
 *
 * <p>The returned stream is backed by the underlying {@link InputStream}; it
 * must be closed (e.g. via try-with-resources) to release the connection.
 */
public final class SseEventParser {

    private static final String DATA_PREFIX = "data:";
    private static final String EVENT_PREFIX = "event:";

    private final ObjectMapper mapper = JsonMapper.getInstance();

    /**
     * Converts the given input stream into a stream of parsed events.
     */
    public Stream<StreamEvent> parse(InputStream inputStream) {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8));

        Iterator<StreamEvent> iterator = new EventIterator(reader);
        Stream<StreamEvent> stream = StreamSupport.stream(
                Spliterators.spliteratorUnknownSize(iterator, Spliterator.ORDERED), false);

        return stream.onClose(() -> {
            try {
                reader.close();
            } catch (IOException e) {
                throw new AnthropicException("Failed to close stream", 0, e);
            }
        });
    }

    private final class EventIterator implements Iterator<StreamEvent> {

        private final BufferedReader reader;
        private StreamEvent next;
        private boolean finished;
        private String currentEventType;

        EventIterator(BufferedReader reader) {
            this.reader = reader;
        }

        @Override
        public boolean hasNext() {
            if (next != null) {
                return true;
            }
            if (finished) {
                return false;
            }
            next = readNext();
            return next != null;
        }

        @Override
        public StreamEvent next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            StreamEvent result = next;
            next = null;
            return result;
        }

        private StreamEvent readNext() {
            try {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isEmpty()) {
                        continue;
                    }
                    if (line.startsWith(EVENT_PREFIX)) {
                        currentEventType = line.substring(EVENT_PREFIX.length()).trim();
                        continue;
                    }
                    if (line.startsWith(DATA_PREFIX)) {
                        String data = line.substring(DATA_PREFIX.length()).trim();
                        StreamEvent event = toEvent(currentEventType, data);
                        if (event != null) {
                            return event;
                        }
                    }
                }
                finished = true;
                return null;
            } catch (IOException e) {
                finished = true;
                throw new AnthropicException("Error reading event stream", 0, e);
            }
        }

        private StreamEvent toEvent(String eventType, String data) {
            try {
                JsonNode node = mapper.readTree(data);
                String type = node.path("type").asText(eventType);

                switch (type) {
                    case "message_stop":
                        finished = true;
                        return StreamEvent.done(type);
                    case "content_block_delta": {
                        JsonNode delta = node.path("delta");
                        if ("input_json_delta".equals(delta.path("type").asText(""))) {
                            return StreamEvent.inputJson(type, delta.path("partial_json").asText(""));
                        }
                        return StreamEvent.text(type, delta.path("text").asText(""));
                    }
                    case "message_delta": {
                        String stopReason = node.path("delta").path("stop_reason").asText(null);
                        JsonNode usageNode = node.path("usage");
                        Usage usage = usageNode.isMissingNode() ? null
                                : mapper.convertValue(usageNode, Usage.class);
                        return StreamEvent.messageDelta(type, stopReason, usage);
                    }
                    default:
                        return StreamEvent.of(type);
                }
            } catch (IOException e) {
                throw new AnthropicException("Failed to parse stream event: " + data, 0, e);
            }
        }
    }
}
