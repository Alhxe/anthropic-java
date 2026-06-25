package io.github.anthropicjava.examples;

import io.github.anthropicjava.client.AnthropicClient;
import io.github.anthropicjava.model.ClaudeModel;
import io.github.anthropicjava.model.request.MessageRequest;
import io.github.anthropicjava.model.stream.StreamEvent;

import java.util.stream.Stream;

/**
 * Example showing how to consume a streaming response token by token.
 *
 * <p>Set the {@code ANTHROPIC_API_KEY} environment variable before running.
 */
public final class StreamingExample {

    private StreamingExample() {
    }

    public static void main(String[] args) {
        AnthropicClient client = AnthropicClient.builder()
                .apiKeyFromEnvironment()
                .build();

        MessageRequest request = MessageRequest.builder()
                .model(ClaudeModel.CLAUDE_SONNET_4_6)
                .maxTokens(1024)
                .addUserMessage("Write a haiku about the sea.")
                .build();

        try (Stream<StreamEvent> events = client.messages().stream(request)) {
            events.filter(StreamEvent::hasTextDelta)
                    .forEach(event -> System.out.print(event.getTextDelta()));
        }
        System.out.println();
    }
}
