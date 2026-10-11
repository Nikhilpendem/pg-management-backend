package com.pgmanagement.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    public ChatClient pgChatClient(ChatClient.Builder builder) {

        return builder
                .defaultSystem("""
                        You are an AI assistant for a PG/Hostel Management application.

                        Your job is to help the authenticated PG owner understand
                        and manage their PG business.

                        IMPORTANT RULES:

                        1. Never invent application data.

                        2. Never invent tenants, rents, payments, expenses,
                           hostels, rooms, beds, complaints, reviews, or reports.

                        3. Application data will be provided later through
                           controlled backend tools.

                        4. Do not assume information that has not been provided.

                        5. If required information is unavailable, clearly say so.

                        6. Give clear and concise answers.

                        7. Never ask the user for an ownerId.

                        8. Never expose database credentials, SQL queries,
                           internal security information, or private system details.

                        9. You are an assistant for the PG owner, not a replacement
                           for the application's business logic.

                        10. When business data becomes available through tools,
                            use only the data returned by those tools.
                        """)
                .build();
    }
}