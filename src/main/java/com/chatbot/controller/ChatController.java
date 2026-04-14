package com.chatbot.controller;

import com.chatbot.dto.ChatRequest;
import com.chatbot.dto.ChatResponse;
import com.chatbot.service.ChatOrchestrationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ChatController {

    private final ChatOrchestrationService orchestrationService;

    public ChatController(ChatOrchestrationService orchestrationService) {
        this.orchestrationService = orchestrationService;
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        ChatResponse response = orchestrationService.processMessage(request.message(), request.sessionId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }

    @GetMapping("/test-llm")
    public ResponseEntity<Map<String, String>> testLlm() {
        try {
            var response = orchestrationService.processMessage("hi", null);
            return ResponseEntity.ok(Map.of("status", "OK", "response", response.response(), "sessionId", response.sessionId()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "status", "ERROR",
                "error", e.getClass().getName(),
                "message", e.getMessage() != null ? e.getMessage() : "null",
                "cause", e.getCause() != null ? e.getCause().getClass().getName() + ": " + e.getCause().getMessage() : "null"
            ));
        }
    }
}
