package com.corp.kb.controller;

import com.corp.kb.dto.Dtos;
import com.corp.kb.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/query")
    public ResponseEntity<Dtos.ChatResponse> query(@RequestBody @Valid Dtos.ChatRequest request) {
        if (request.getQuestion() == null || request.getQuestion().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        Dtos.ChatResponse response = chatService.query(request.getQuestion());
        return ResponseEntity.ok(response);
    }
}
