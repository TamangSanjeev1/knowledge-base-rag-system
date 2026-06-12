package com.corp.kb.dto;

import com.corp.kb.model.Document;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class Dtos {

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DocumentResponse {
        private UUID id;
        private String filename;
        private String contentType;
        private Long fileSize;
        private String status;
        private Instant uploadedAt;

        public static DocumentResponse from(Document doc) {
            DocumentResponse r = new DocumentResponse();
            r.id = doc.getId();
            r.filename = doc.getFilename();
            r.contentType = doc.getContentType();
            r.fileSize = doc.getFileSize();
            r.status = doc.getStatus().name();
            r.uploadedAt = doc.getUploadedAt();
            return r;
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatRequest {
        private String question;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatResponse {
        private String answer;
        private List<SourceRef> sources;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SourceRef {
        private String filename;
        private int chunkIndex;
        private String content;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorResponse {
        private String message;
    }
}
