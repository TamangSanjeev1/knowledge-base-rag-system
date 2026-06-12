package com.corp.kb.service;

import com.corp.kb.dto.Dtos;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStoreService;

    private static final int TOP_K = 5;

    public Dtos.ChatResponse query(String question) {
        log.debug("Processing query: {}", question);

        // Embed the question
        List<Double> questionEmbedding = embeddingService.embed(question);

        // Retrieve relevant chunks
        List<VectorStoreService.QueryResult> results = vectorStoreService.query(questionEmbedding, TOP_K);

        if (results.isEmpty()) {
            return new Dtos.ChatResponse(
                    "I could not find relevant information in the knowledge base to answer your question.",
                    List.of()
            );
        }

        // Build context
        StringBuilder context = new StringBuilder();
        List<Dtos.SourceRef> sources = new ArrayList<>();

        for (VectorStoreService.QueryResult result : results) {
            context.append(result.content()).append("\n\n");
            String filename = result.metadata().getOrDefault("filename", "unknown");
            String chunkIndexStr = result.metadata().getOrDefault("chunkIndex", "0");
            int chunkIndex = 0;
            try { chunkIndex = Integer.parseInt(chunkIndexStr); } catch (NumberFormatException ignored) {}
            sources.add(new Dtos.SourceRef(filename, chunkIndex, truncate(result.content(), 200)));
        }

        // Build prompt
        String prompt = buildPrompt(context.toString(), question);

        // Generate answer
        String answer = embeddingService.generate(prompt);

        return new Dtos.ChatResponse(answer.trim(), sources);
    }

    private String buildPrompt(String context, String question) {
        return """
                You are a helpful corporate knowledge base assistant.
                Answer the question using ONLY the context provided below.
                If the context does not contain enough information, say so clearly.
                Be concise and accurate.
                
                Context:
                %s
                
                Question: %s
                
                Answer:""".formatted(context.trim(), question);
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() <= maxLen ? text : text.substring(0, maxLen) + "...";
    }
}
