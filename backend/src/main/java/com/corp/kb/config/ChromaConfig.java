package com.corp.kb.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class ChromaConfig {

    @Bean
    @ConfigurationProperties(prefix = "chroma")
    public ChromaProperties chromaProperties() {
        return new ChromaProperties();
    }

    @Bean("chromaWebClient")
    public WebClient chromaWebClient(ChromaProperties props) {
        return WebClient.builder()
                .baseUrl(props.getBaseUrl())
                .codecs(c -> c.defaultCodecs().maxInMemorySize(20 * 1024 * 1024))
                .build();
    }

    @Data
    public static class ChromaProperties {
        private String baseUrl;
        private String collectionName;
        private String tenant   = "default_tenant";
        private String database = "default_database";
    }
}
