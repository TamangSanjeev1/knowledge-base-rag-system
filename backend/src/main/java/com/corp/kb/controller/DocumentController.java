package com.corp.kb.controller;

import com.corp.kb.dto.Dtos;
import com.corp.kb.model.Document;
import com.corp.kb.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping("/upload")
    public ResponseEntity<Dtos.DocumentResponse> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        Document doc = documentService.ingest(file);
        return ResponseEntity.ok(Dtos.DocumentResponse.from(doc));
    }

    @GetMapping
    public ResponseEntity<List<Dtos.DocumentResponse>> list() {
        List<Dtos.DocumentResponse> docs = documentService.listAll()
                .stream()
                .map(Dtos.DocumentResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(docs);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        documentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
