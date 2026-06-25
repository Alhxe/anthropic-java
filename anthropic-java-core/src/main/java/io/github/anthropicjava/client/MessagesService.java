package io.github.anthropicjava.client;

import io.github.anthropicjava.http.HttpTransport;
import io.github.anthropicjava.http.SseEventParser;
import io.github.anthropicjava.model.request.MessageRequest;
import io.github.anthropicjava.model.response.MessageResponse;
import io.github.anthropicjava.model.stream.StreamEvent;

import java.io.InputStream;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

/**
 * Service exposing operations on the Messages API ({@code /v1/messages}).
 */
public final class MessagesService {

    private static final String MESSAGES_PATH = "/v1/messages";

    private final HttpTransport transport;
    private final SseEventParser sseParser;

    MessagesService(HttpTransport transport) {
        this.transport = transport;
        this.sseParser = new SseEventParser();
    }

    /**
     * Creates a message (non-streaming).
     *
     * @param request the message request
     * @return the complete message response
     */
    public MessageResponse create(MessageRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        return transport.post(MESSAGES_PATH, request, MessageResponse.class);
    }

    /**
     * Asynchronous variant of {@link #create(MessageRequest)}.
     *
     * @param request the message request
     * @return a future completing with the message response
     */
    public CompletableFuture<MessageResponse> createAsync(MessageRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        return transport.postAsync(MESSAGES_PATH, request, MessageResponse.class);
    }

    /**
     * Creates a message with a streaming response.
     *
     * <p>The returned stream is lazy and backed by a network connection; it
     * must be closed when consumption finishes, ideally with try-with-resources:
     *
     * <pre>{@code
     * try (Stream<StreamEvent> events = client.messages().stream(request)) {
     *     events.filter(StreamEvent::hasTextDelta)
     *           .forEach(e -> System.out.print(e.getTextDelta()));
     * }
     * }</pre>
     *
     * @param request the message request
     * @return a stream of incremental events
     */
    public Stream<StreamEvent> stream(MessageRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        MessageRequest streamingRequest = request.withStream(true);
        InputStream body = transport.postStream(MESSAGES_PATH, streamingRequest);
        return sseParser.parse(body);
    }
}
