package com.pgmanagement.service;

import com.pgmanagement.dto.AiChatResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AiChatService {

    private final ChatClient pgChatClient;

    public AiChatResponse chat(String message) {

        String response = pgChatClient
                .prompt()
                .user(message)
                .call()
                .content();

        return new AiChatResponse(response);
    }
}