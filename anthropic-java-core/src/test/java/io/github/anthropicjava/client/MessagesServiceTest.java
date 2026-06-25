package io.github.anthropicjava.client;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.github.anthropicjava.exception.AuthenticationException;
import io.github.anthropicjava.exception.RateLimitException;
import io.github.anthropicjava.model.ClaudeModel;
import io.github.anthropicjava.model.request.MessageRequest;
import io.github.anthropicjava.model.response.MessageResponse;
import io.github.anthropicjava.model.stream.StreamEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.configureFor;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MessagesServiceTest {

    private WireMockServer wireMock;
    private AnthropicClient client;

    @BeforeEach
    void setUp() {
        wireMock = new WireMockServer(options().dynamicPort());
        wireMock.start();
        configureFor(wireMock.port());
        client = AnthropicClient.builder()
                .apiKey("test-key")
                .baseUrl("http://localhost:" + wireMock.port())
                .maxRetries(0)
                .build();
    }

    @AfterEach
    void tearDown() {
        wireMock.stop();
    }

    @Test
    void createReturnsParsedResponse() {
        stubFor(post(urlEqualTo("/v1/messages"))
                .withHeader("x-api-key", equalTo("test-key"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{"
                                + "\"id\":\"msg_1\","
                                + "\"type\":\"message\","
                                + "\"role\":\"assistant\","
                                + "\"model\":\"claude-sonnet-4-6\","
                                + "\"stop_reason\":\"end_turn\","
                                + "\"content\":[{\"type\":\"text\",\"text\":\"Hello!\"}],"
                                + "\"usage\":{\"input_tokens\":10,\"output_tokens\":5}"
                                + "}")));

        MessageResponse response = client.messages().create(
                MessageRequest.builder()
                        .model(ClaudeModel.CLAUDE_SONNET_4_6)
                        .maxTokens(1024)
                        .addUserMessage("Hello")
                        .build());

        assertThat(response.getId()).isEqualTo("msg_1");
        assertThat(response.getText()).isEqualTo("Hello!");
        assertThat(response.getStopReason()).isEqualTo("end_turn");
        assertThat(response.getUsage().getTotalTokens()).isEqualTo(15);
    }

    @Test
    void mapsUnauthorizedToAuthenticationException() {
        stubFor(post(urlEqualTo("/v1/messages"))
                .willReturn(aResponse()
                        .withStatus(401)
                        .withBody("{\"error\":{\"type\":\"authentication_error\",\"message\":\"invalid key\"}}")));

        assertThatThrownBy(() -> client.messages().create(
                MessageRequest.builder()
                        .model(ClaudeModel.CLAUDE_SONNET_4_6)
                        .maxTokens(10)
                        .addUserMessage("hi")
                        .build()))
                .isInstanceOf(AuthenticationException.class)
                .hasMessageContaining("invalid key");
    }

    @Test
    void mapsTooManyRequestsToRateLimitException() {
        stubFor(post(urlEqualTo("/v1/messages"))
                .willReturn(aResponse()
                        .withStatus(429)
                        .withBody("{\"error\":{\"type\":\"rate_limit_error\",\"message\":\"slow down\"}}")));

        assertThatThrownBy(() -> client.messages().create(
                MessageRequest.builder()
                        .model(ClaudeModel.CLAUDE_SONNET_4_6)
                        .maxTokens(10)
                        .addUserMessage("hi")
                        .build()))
                .isInstanceOf(RateLimitException.class);
    }

    @Test
    void streamParsesContentDeltas() {
        String sse = "event: message_start\n"
                + "data: {\"type\":\"message_start\"}\n\n"
                + "event: content_block_delta\n"
                + "data: {\"type\":\"content_block_delta\",\"delta\":{\"type\":\"text_delta\",\"text\":\"Hello\"}}\n\n"
                + "event: content_block_delta\n"
                + "data: {\"type\":\"content_block_delta\",\"delta\":{\"type\":\"text_delta\",\"text\":\" world\"}}\n\n"
                + "event: message_stop\n"
                + "data: {\"type\":\"message_stop\"}\n\n";

        stubFor(post(urlEqualTo("/v1/messages"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "text/event-stream")
                        .withBody(sse)));

        String text;
        try (Stream<StreamEvent> events = client.messages().stream(
                MessageRequest.builder()
                        .model(ClaudeModel.CLAUDE_SONNET_4_6)
                        .maxTokens(64)
                        .addUserMessage("Hello")
                        .build())) {
            text = events.filter(StreamEvent::hasTextDelta)
                    .map(StreamEvent::getTextDelta)
                    .collect(Collectors.joining());
        }

        assertThat(text).isEqualTo("Hello world");
    }

    @Test
    void createAsyncReturnsParsedResponse() throws Exception {
        stubFor(post(urlEqualTo("/v1/messages"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\":\"msg_async\",\"type\":\"message\",\"role\":\"assistant\","
                                + "\"content\":[{\"type\":\"text\",\"text\":\"hi\"}],"
                                + "\"usage\":{\"input_tokens\":1,\"output_tokens\":1}}")));

        MessageResponse response = client.messages().createAsync(
                MessageRequest.builder()
                        .model(ClaudeModel.CLAUDE_SONNET_4_6)
                        .maxTokens(10)
                        .addUserMessage("hi")
                        .build())
                .get();

        assertThat(response.getId()).isEqualTo("msg_async");
        assertThat(response.getText()).isEqualTo("hi");
    }

    @Test
    void rateLimitExceptionCarriesRetryAfter() {
        stubFor(post(urlEqualTo("/v1/messages"))
                .willReturn(aResponse()
                        .withStatus(429)
                        .withHeader("Retry-After", "7")
                        .withBody("{\"error\":{\"type\":\"rate_limit_error\",\"message\":\"slow down\"}}")));

        assertThatThrownBy(() -> client.messages().create(
                MessageRequest.builder()
                        .model(ClaudeModel.CLAUDE_SONNET_4_6)
                        .maxTokens(10)
                        .addUserMessage("hi")
                        .build()))
                .isInstanceOfSatisfying(RateLimitException.class,
                        e -> assertThat(e.getRetryAfterSeconds()).hasValue(7L));
    }

    @Test
    void streamParsesToolInputDeltas() {
        String sse = "event: content_block_delta\n"
                + "data: {\"type\":\"content_block_delta\",\"delta\":{\"type\":\"input_json_delta\","
                + "\"partial_json\":\"{\\\"loc\\\":\"}}\n\n"
                + "event: content_block_delta\n"
                + "data: {\"type\":\"content_block_delta\",\"delta\":{\"type\":\"input_json_delta\","
                + "\"partial_json\":\"\\\"Seville\\\"}\"}}\n\n"
                + "event: message_delta\n"
                + "data: {\"type\":\"message_delta\",\"delta\":{\"stop_reason\":\"tool_use\"},"
                + "\"usage\":{\"output_tokens\":12}}\n\n"
                + "event: message_stop\n"
                + "data: {\"type\":\"message_stop\"}\n\n";

        stubFor(post(urlEqualTo("/v1/messages"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "text/event-stream")
                        .withBody(sse)));

        List<StreamEvent> events;
        try (Stream<StreamEvent> stream = client.messages().stream(
                MessageRequest.builder()
                        .model(ClaudeModel.CLAUDE_SONNET_4_6)
                        .maxTokens(64)
                        .addUserMessage("weather?")
                        .build())) {
            events = stream.collect(Collectors.toList());
        }

        String json = events.stream()
                .filter(StreamEvent::hasPartialJson)
                .map(StreamEvent::getPartialJson)
                .collect(Collectors.joining());
        assertThat(json).isEqualTo("{\"loc\":\"Seville\"}");

        StreamEvent delta = events.stream()
                .filter(e -> "message_delta".equals(e.getType()))
                .findFirst().orElseThrow();
        assertThat(delta.getStopReason()).isEqualTo("tool_use");
        assertThat(delta.getUsage().getOutputTokens()).isEqualTo(12);
    }

    @Test
    void customHeadersSentWithRequest() {
        stubFor(post(urlEqualTo("/v1/messages"))
                .withHeader("anthropic-beta", equalTo("prompt-caching-2024-07-31"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\":\"m\",\"content\":[],"
                                + "\"usage\":{\"input_tokens\":0,\"output_tokens\":0}}")));

        try (AnthropicClient beta = AnthropicClient.builder()
                .apiKey("test-key")
                .baseUrl("http://localhost:" + wireMock.port())
                .maxRetries(0)
                .header("anthropic-beta", "prompt-caching-2024-07-31")
                .build()) {

            MessageResponse response = beta.messages().create(
                    MessageRequest.builder()
                            .model(ClaudeModel.CLAUDE_SONNET_4_6)
                            .maxTokens(10)
                            .addUserMessage("hi")
                            .build());

            // The stub only matches when the beta header is present.
            assertThat(response.getId()).isEqualTo("m");
        }
    }

    @Test
    void blankApiKeyRejected() {
        assertThatThrownBy(() -> AnthropicClient.builder().apiKey("  ").build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("apiKey");
    }
}
