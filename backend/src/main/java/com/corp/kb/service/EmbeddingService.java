package com.corp.kb.service;

import com.corp.kb.config.OllamaConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmbeddingService {

    @Qualifier("ollamaWebClient")
    private final WebClient ollamaWebClient;
    private final OllamaConfig.OllamaProperties ollamaProperties;

    public List<Double> embed(String text) {
        log.debug("Generating embedding for text length={}", text.length());

        Map<String, Object> body = Map.of(
                "model", ollamaProperties.getEmbedModel(),
                "prompt", text
        );

        @SuppressWarnings("unchecked")
        Map<String, Object> response = ollamaWebClient.post()
                .uri("/api/embeddings")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        if (response == null || !response.containsKey("embedding")) {
            throw new RuntimeException("No embedding returned from Ollama");
        }

        @SuppressWarnings("unchecked")
        List<Double> embedding = (List<Double>) response.get("embedding");
        return embedding;
    }

    public String generate(String prompt) {
        log.debug("Generating LLM response");

        Map<String, Object> body = Map.of(
                "model", ollamaProperties.getChatModel(),
                "prompt", prompt,
                "stream", false
        );

        @SuppressWarnings("unchecked")
        Map<String, Object> response = ollamaWebClient.post()
                .uri("/api/generate")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        if (response == null || !response.containsKey("response")) {
            throw new RuntimeException("No response from Ollama LLM");
        }

        return (String) response.get("response");
    }
}
