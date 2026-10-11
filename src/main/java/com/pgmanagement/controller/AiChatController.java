package com.pgmanagement.controller;

import com.pgmanagement.dto.AiChatRequest;
import com.pgmanagement.dto.AiChatResponse;
import com.pgmanagement.service.AiChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final AiChatService aiChatService;

    @PostMapping("/chat")
    public ResponseEntity<AiChatResponse> chat(
            @Valid @RequestBody AiChatRequest request) {

        return ResponseEntity.ok(
                aiChatService.chat(request.message()));
    }
}