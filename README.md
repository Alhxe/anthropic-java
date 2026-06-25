# anthropic-java

[![CI](https://github.com/Alhxe/anthropic-java/actions/workflows/ci.yml/badge.svg)](https://github.com/Alhxe/anthropic-java/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-17%2B-blue.svg)](https://adoptium.net/)
[![Maintained](https://img.shields.io/badge/Maintained%3F-yes-brightgreen.svg)](https://github.com/Alhxe/anthropic-java/commits/master)
[![PRs welcome](https://img.shields.io/badge/PRs-welcome-orange.svg)](https://github.com/Alhxe/anthropic-java/pulls)

Unofficial Java SDK for the [Anthropic API](https://docs.anthropic.com/), built
on the JDK `HttpClient` with minimal dependencies.

> This is a community project and is not affiliated with or endorsed by Anthropic.

## Features

- Messages API, synchronous and asynchronous (`CompletableFuture`)
- Streaming responses via Server-Sent Events (text and tool-input deltas)
- Tool use, including `tool_choice` to force or disable tools
- Typed exceptions for API errors, authentication and rate limiting
- Automatic retry with jittered exponential backoff, honouring `Retry-After`
- Spring Boot starter with auto-configuration
- Java 17+, minimal dependencies (JDK `HttpClient` + Jackson)

## Modules

| Module | Description |
| --- | --- |
| `anthropic-java-core` | Core client, models and HTTP transport |
| `anthropic-java-spring-boot-starter` | Spring Boot auto-configuration |
| `anthropic-java-examples` | Runnable usage examples |

## Installation

Available on Maven Central.

### Maven

```xml
<dependency>
    <groupId>io.github.alhxe</groupId>
    <artifactId>anthropic-java-core</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle

```kotlin
// build.gradle.kts
implementation("io.github.alhxe:anthropic-java-core:1.0.0")
```

```groovy
// build.gradle
implementation 'io.github.alhxe:anthropic-java-core:1.0.0'
```

For the Spring Boot integration, use the starter instead (it pulls in the core):
`anthropic-java-spring-boot-starter`.

## Usage

### Basic message

```java
AnthropicClient client = AnthropicClient.builder()
        .apiKeyFromEnvironment() // reads ANTHROPIC_API_KEY
        .build();

MessageResponse response = client.messages().create(
        MessageRequest.builder()
                .model(ClaudeModel.CLAUDE_SONNET_4_6)
                .maxTokens(1024)
                .addUserMessage("Hello, Claude")
                .build());

System.out.println(response.getText());
```

### Streaming

```java
try (Stream<StreamEvent> events = client.messages().stream(request)) {
    events.filter(StreamEvent::hasTextDelta)
          .forEach(e -> System.out.print(e.getTextDelta()));
}
```

The stream is backed by a network connection, so always close it
(try-with-resources is the simplest way).

### Asynchronous

```java
CompletableFuture<MessageResponse> future = client.messages().createAsync(request);
future.thenAccept(response -> System.out.println(response.getText()));
```

### Tool use

```java
Tool weather = Tool.builder()
        .name("get_weather")
        .description("Get the current weather for a location")
        .inputSchema(Map.of(
                "type", "object",
                "properties", Map.of(
                        "location", Map.of("type", "string")),
                "required", List.of("location")))
        .build();

MessageRequest request = MessageRequest.builder()
        .model(ClaudeModel.CLAUDE_SONNET_4_6)
        .maxTokens(1024)
        .addTool(weather)
        .addUserMessage("What's the weather in Seville?")
        .build();

MessageResponse response = client.messages().create(request);
response.firstToolUse().ifPresent(toolUse -> {
    // toolUse.getName(), toolUse.getInput()
});
```

### Vision (images)

```java
MessageRequest request = MessageRequest.builder()
        .model(ClaudeModel.CLAUDE_SONNET_4_6)
        .maxTokens(1024)
        .addUserMessage(
                new TextContent("What's in this image?"),
                new ImageContent(ImageSource.base64("image/jpeg", base64Bytes)))
        .build();
```

`ImageSource.url("https://...")` is also supported. The system prompt likewise
accepts content blocks via `system(List<TextContent>)`.

### Beta features and custom headers

Add arbitrary headers (e.g. to opt into a beta) on the client builder; they are
sent with every request:

```java
AnthropicClient client = AnthropicClient.builder()
        .apiKeyFromEnvironment()
        .header("anthropic-beta", "prompt-caching-2024-07-31")
        .build();
```

#### Prompt caching

Mark a large, stable prefix as cacheable so repeated calls reuse it cheaply
(needs the beta header above):

```java
MessageRequest request = MessageRequest.builder()
        .model(ClaudeModel.CLAUDE_SONNET_4_6)
        .maxTokens(256)
        .system(List.of(TextContent.cacheable(longStableInstructions)))
        .addUserMessage("...")
        .build();

MessageResponse response = client.messages().create(request);
response.getUsage().getCacheReadInputTokens(); // tokens served from cache
```

See [`PromptCachingExample`](anthropic-java-examples/src/main/java/io/github/anthropicjava/examples/PromptCachingExample.java).

### Error handling

API errors map to typed exceptions, all extending `AnthropicException`:

```java
try {
    client.messages().create(request);
} catch (RateLimitException e) {
    e.getRetryAfterSeconds().ifPresent(seconds -> { /* back off */ });
} catch (AuthenticationException e) {
    // invalid or missing API key
} catch (AnthropicApiException e) {
    int status = e.getStatusCode();
}
```

Transient failures (429, 5xx, I/O) are retried automatically with jittered
exponential backoff before the exception surfaces.

### Lifecycle

`AnthropicClient` is thread-safe and meant to be reused for the application's
lifetime. It implements `AutoCloseable`; call `close()` on shutdown (or use
try-with-resources for short-lived clients) to release the async thread pool.

### Spring Boot

Add the starter dependency and configure your key:

```yaml
anthropic:
  api-key: ${ANTHROPIC_API_KEY}
  timeout: 60s
  max-retries: 2
```

Then inject the client:

```java
@Service
public class ChatService {

    private final AnthropicClient client;

    public ChatService(AnthropicClient client) {
        this.client = client;
    }
}
```

## Building

```bash
mvn clean install
```

## License

[MIT](LICENSE)
