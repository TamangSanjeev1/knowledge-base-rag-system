package com.corp.kb.service;

import com.corp.kb.model.Chunk;
import com.corp.kb.model.Document;
import com.corp.kb.repository.ChunkRepository;
import com.corp.kb.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final ChunkRepository chunkRepository;
    private final TextExtractionService textExtractionService;
    private final ChunkingService chunkingService;
    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStoreService;

    @Transactional
    public Document ingest(MultipartFile file) {
        // Persist document record
        Document doc = new Document();
        doc.setFilename(file.getOriginalFilename());
        doc.setContentType(file.getContentType());
        doc.setFileSize(file.getSize());
        doc.setStatus(Document.DocumentStatus.PROCESSING);
        doc = documentRepository.save(doc);

        try {
            // Extract text
            String text = textExtractionService.extract(file);
            if (text.isBlank()) {
                throw new RuntimeException("No text could be extracted from the file");
            }

            // Split into chunks
            List<String> chunks = chunkingService.chunk(text);
            log.info("Document {} split into {} chunks", doc.getId(), chunks.size());

            // Embed and store each chunk
            for (int i = 0; i < chunks.size(); i++) {
                String chunkText = chunks.get(i);
                String chromaId = doc.getId().toString() + "_chunk_" + i;

                List<Double> embedding = embeddingService.embed(chunkText);

                Map<String, String> metadata = Map.of(
                        "documentId", doc.getId().toString(),
                        "filename", doc.getFilename() != null ? doc.getFilename() : "",
                        "chunkIndex", String.valueOf(i)
                );

                vectorStoreService.upsert(chromaId, embedding, chunkText, metadata);

                Chunk chunk = new Chunk();
                chunk.setDocument(doc);
                chunk.setChunkIndex(i);
                chunk.setContent(chunkText);
                chunk.setChromaId(chromaId);
                chunkRepository.save(chunk);
            }

            doc.setStatus(Document.DocumentStatus.READY);
        } catch (Exception e) {
            log.error("Failed to ingest document {}: {}", doc.getId(), e.getMessage(), e);
            doc.setStatus(Document.DocumentStatus.FAILED);
            doc.setErrorMsg(e.getMessage());
        }

        return documentRepository.save(doc);
    }

    public List<Document> listAll() {
        return documentRepository.findAll();
    }

    @Transactional
    public void delete(UUID id) {
        List<Chunk> chunks = chunkRepository.findByDocumentId(id);
        List<String> chromaIds = chunks.stream().map(Chunk::getChromaId).collect(Collectors.toList());
        if (!chromaIds.isEmpty()) {
            vectorStoreService.deleteByIds(chromaIds);
        }
        documentRepository.deleteById(id);
    }
}
