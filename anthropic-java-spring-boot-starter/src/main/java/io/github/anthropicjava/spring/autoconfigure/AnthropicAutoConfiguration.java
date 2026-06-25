package io.github.anthropicjava.spring.autoconfigure;

import io.github.anthropicjava.client.AnthropicClient;
import io.github.anthropicjava.client.AnthropicClientConfig;
import io.github.anthropicjava.spring.properties.AnthropicProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Auto-configuration that exposes an {@link AnthropicClient} bean when an API
 * key is present.
 *
 * <p>The client is only created if the application has not already defined its
 * own {@link AnthropicClient} bean.
 */
@Configuration
@EnableConfigurationProperties(AnthropicProperties.class)
@ConditionalOnProperty(prefix = "anthropic", name = "api-key")
public class AnthropicAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public AnthropicClient anthropicClient(AnthropicProperties properties) {
        AnthropicClientConfig config = AnthropicClientConfig.builder()
                .apiKey(properties.getApiKey())
                .baseUrl(properties.getBaseUrl())
                .apiVersion(properties.getApiVersion())
                .timeout(properties.getTimeout())
                .maxRetries(properties.getMaxRetries())
                .build();
        return AnthropicClient.create(config);
    }
}
