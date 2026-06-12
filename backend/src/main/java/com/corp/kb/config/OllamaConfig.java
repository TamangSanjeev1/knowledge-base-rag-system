package com.corp.kb.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class OllamaConfig {

    @Bean
    @ConfigurationProperties(prefix = "ollama")
    public OllamaProperties ollamaProperties() {
        return new OllamaProperties();
    }

    @Bean("ollamaWebClient")
    public WebClient ollamaWebClient(OllamaProperties props) {
        return WebClient.builder()
                .baseUrl(props.getBaseUrl())
                .codecs(c -> c.defaultCodecs().maxInMemorySize(10 * 1024 * 1024))
                .build();
    }

    @Data
    public static class OllamaProperties {
        private String baseUrl;
        private String embedModel;
        private String chatModel;
    }
}
