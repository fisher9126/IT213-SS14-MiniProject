package com.rikkei.smarthub.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cấu hình ChatClient dùng chung. Mỗi phân hệ (RAG / Agent / Analytics)
 * sẽ tự bổ sung system prompt và advisor/tools riêng khi build request.
 */
@Configuration
public class ChatClientConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }
}
