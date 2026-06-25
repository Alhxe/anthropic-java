package io.github.anthropicjava.examples;

import io.github.anthropicjava.client.AnthropicClient;
import io.github.anthropicjava.model.ClaudeModel;
import io.github.anthropicjava.model.ImageContent;
import io.github.anthropicjava.model.ImageSource;
import io.github.anthropicjava.model.TextContent;
import io.github.anthropicjava.model.request.MessageRequest;
import io.github.anthropicjava.model.response.MessageResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

/**
 * Example showing how to send an image to Claude (vision).
 *
 * <p>Usage: pass the path to a local image as the first argument, e.g.
 * {@code java ImageVisionExample foto.jpg}. Set {@code ANTHROPIC_API_KEY} first.
 */
public final class ImageVisionExample {

    private ImageVisionExample() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            System.err.println("Usage: ImageVisionExample <path-to-image>");
            return;
        }

        Path imagePath = Path.of(args[0]);
        String mediaType = probeMediaType(imagePath);
        String base64 = Base64.getEncoder().encodeToString(Files.readAllBytes(imagePath));

        try (AnthropicClient client = AnthropicClient.builder()
                .apiKeyFromEnvironment()
                .build()) {

            MessageRequest request = MessageRequest.builder()
                    .model(ClaudeModel.CLAUDE_SONNET_4_6)
                    .maxTokens(1024)
                    .addUserMessage(
                            new TextContent("Describe this image in one sentence."),
                            new ImageContent(ImageSource.base64(mediaType, base64)))
                    .build();

            MessageResponse response = client.messages().create(request);
            System.out.println(response.getText());
        }
    }

    private static String probeMediaType(Path path) throws IOException {
        String detected = Files.probeContentType(path);
        // Fall back to JPEG; the API accepts image/jpeg, image/png, image/gif, image/webp.
        return detected != null && detected.startsWith("image/") ? detected : "image/jpeg";
    }
}
