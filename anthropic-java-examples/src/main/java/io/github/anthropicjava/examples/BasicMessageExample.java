package io.github.anthropicjava.examples;

import io.github.anthropicjava.client.AnthropicClient;
import io.github.anthropicjava.model.ClaudeModel;
import io.github.anthropicjava.model.request.MessageRequest;
import io.github.anthropicjava.model.response.MessageResponse;

/**
 * Minimal example showing a single non-streaming message exchange.
 *
 * <p>Set the {@code ANTHROPIC_API_KEY} environment variable before running.
 */
public final class BasicMessageExample {

    private BasicMessageExample() {
    }

    public static void main(String[] args) {
        AnthropicClient client = AnthropicClient.builder()
                .apiKeyFromEnvironment()
                .build();

        MessageRequest request = MessageRequest.builder()
                .model(ClaudeModel.CLAUDE_SONNET_4_6)
                .maxTokens(1024)
                .system("Answer concisely.")
                .addUserMessage("Explain hexagonal architecture in one sentence.")
                .build();

        MessageResponse response = client.messages().create(request);

        System.out.println(response.getText());
        System.out.printf("Tokens: %d in / %d out%n",
                response.getUsage().getInputTokens(),
                response.getUsage().getOutputTokens());
    }
}
