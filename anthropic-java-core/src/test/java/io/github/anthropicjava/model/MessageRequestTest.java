package io.github.anthropicjava.model;

import io.github.anthropicjava.model.request.MessageRequest;
import io.github.anthropicjava.util.JsonMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MessageRequestTest {

    @Test
    void buildsValidRequest() {
        MessageRequest request = MessageRequest.builder()
                .model(ClaudeModel.CLAUDE_SONNET_4_6)
                .maxTokens(1024)
                .addUserMessage("Hello Claude")
                .build();

        assertThat(request.getModel()).isEqualTo("claude-sonnet-4-6");
        assertThat(request.getMaxTokens()).isEqualTo(1024);
        assertThat(request.getMessages()).hasSize(1);
        assertThat(request.getMessages().get(0).getRole()).isEqualTo(Role.USER);
    }

    @Test
    void rejectsZeroMaxTokens() {
        assertThatThrownBy(() -> MessageRequest.builder()
                .model(ClaudeModel.CLAUDE_SONNET_4_6)
                .maxTokens(0)
                .addUserMessage("hi")
                .build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("maxTokens");
    }

    @Test
    void rejectsEmptyMessages() {
        assertThatThrownBy(() -> MessageRequest.builder()
                .model(ClaudeModel.CLAUDE_SONNET_4_6)
                .maxTokens(1024)
                .build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("message");
    }

    @Test
    void rejectsTemperatureOutOfRange() {
        assertThatThrownBy(() -> MessageRequest.builder()
                .temperature(1.5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("temperature");
    }

    @Test
    void serializesImageAndSystemBlocks() throws Exception {
        MessageRequest request = MessageRequest.builder()
                .model(ClaudeModel.CLAUDE_SONNET_4_6)
                .maxTokens(100)
                .system(List.of(new TextContent("be brief")))
                .addUserMessage(
                        new TextContent("what is this?"),
                        new ImageContent(ImageSource.base64("image/jpeg", "abc")))
                .build();

        String json = JsonMapper.getInstance().writeValueAsString(request);

        assertThat(json)
                .contains("\"type\":\"image\"")
                .contains("\"media_type\":\"image/jpeg\"")
                .contains("\"data\":\"abc\"")
                .contains("\"type\":\"text\"");
        // A base64 source must not emit a null "url".
        assertThat(json).doesNotContain("\"url\"");
    }

    @Test
    void cacheableTextEmitsCacheControl() throws Exception {
        MessageRequest request = MessageRequest.builder()
                .model(ClaudeModel.CLAUDE_SONNET_4_6)
                .maxTokens(100)
                .system(List.of(TextContent.cacheable("fixed instructions")))
                .addUserMessage("hello")
                .build();

        String json = JsonMapper.getInstance().writeValueAsString(request);

        assertThat(json).contains("\"cache_control\":{\"type\":\"ephemeral\"}");
        // A plain user text block must not carry cache_control.
        assertThat(json.indexOf("cache_control")).isEqualTo(json.lastIndexOf("cache_control"));
    }

    @Test
    void withStreamProducesIndependentCopy() {
        MessageRequest base = MessageRequest.builder()
                .model(ClaudeModel.CLAUDE_SONNET_4_6)
                .maxTokens(512)
                .addUserMessage("hi")
                .build();

        MessageRequest streaming = base.withStream(true);

        assertThat(base.getStream()).isNull();
        assertThat(streaming.getStream()).isTrue();
        assertThat(streaming.getMaxTokens()).isEqualTo(512);
        assertThat(streaming.getMessages()).hasSize(1);
    }
}
