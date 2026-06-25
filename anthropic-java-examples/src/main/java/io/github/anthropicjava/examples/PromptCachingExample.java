package io.github.anthropicjava.examples;

import io.github.anthropicjava.client.AnthropicClient;
import io.github.anthropicjava.model.ClaudeModel;
import io.github.anthropicjava.model.TextContent;
import io.github.anthropicjava.model.request.MessageRequest;
import io.github.anthropicjava.model.response.MessageResponse;
import io.github.anthropicjava.model.response.Usage;

import java.util.List;

/**
 * Example showing prompt caching: a large, stable system prompt is marked
 * cacheable so repeated calls reuse it cheaply.
 *
 * <p>The first call writes the prefix to the cache
 * ({@code cache_creation_input_tokens}); the second reads it back
 * ({@code cache_read_input_tokens}) at a fraction of the cost.
 *
 * <p>Set the {@code ANTHROPIC_API_KEY} environment variable before running.
 */
public final class PromptCachingExample {

    private PromptCachingExample() {
    }

    public static void main(String[] args) {
        // The beta header enables prompt caching; the cacheable() block marks
        // what to cache.
        try (AnthropicClient client = AnthropicClient.builder()
                .apiKeyFromEnvironment()
                .header("anthropic-beta", "prompt-caching-2024-07-31")
                .build()) {

            // Imagine thousands of stable tokens here (rulebook, docs, context).
            TextContent systemPrompt = TextContent.cacheable(
                    "You are an expert assistant on football refereeing. "
                            + "You know the full IFAB Laws of the Game and answer concisely.");

            MessageResponse first = client.messages()
                    .create(ask(systemPrompt, "When is a player offside?"));
            printUsage("1st call (writes cache)", first.getUsage());

            MessageResponse second = client.messages()
                    .create(ask(systemPrompt, "And an indirect free kick?"));
            printUsage("2nd call (reads cache)", second.getUsage());
        }
    }

    private static MessageRequest ask(TextContent system, String question) {
        return MessageRequest.builder()
                .model(ClaudeModel.CLAUDE_SONNET_4_6)
                .maxTokens(256)
                .system(List.of(system))
                .addUserMessage(question)
                .build();
    }

    private static void printUsage(String label, Usage usage) {
        System.out.printf("%s -> in=%d out=%d cacheWrite=%s cacheRead=%s%n",
                label,
                usage.getInputTokens(),
                usage.getOutputTokens(),
                usage.getCacheCreationInputTokens(),
                usage.getCacheReadInputTokens());
    }
}
