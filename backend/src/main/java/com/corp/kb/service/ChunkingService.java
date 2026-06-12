package com.corp.kb.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChunkingService {

    @Value("${chunking.chunk-size:500}")
    private int chunkSize;

    @Value("${chunking.chunk-overlap:50}")
    private int chunkOverlap;

    public List<String> chunk(String text) {
        List<String> chunks = new ArrayList<>();
        if (text == null || text.isBlank()) return chunks;

        String[] words = text.split("\\s+");
        int start = 0;

        while (start < words.length) {
            int end = Math.min(start + chunkSize, words.length);
            StringBuilder sb = new StringBuilder();
            for (int i = start; i < end; i++) {
                if (i > start) sb.append(' ');
                sb.append(words[i]);
            }
            String chunk = sb.toString().trim();
            if (!chunk.isBlank()) {
                chunks.add(chunk);
            }
            if (end >= words.length) break;
            start += chunkSize - chunkOverlap;
        }

        return chunks;
    }
}
