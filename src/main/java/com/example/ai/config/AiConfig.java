package com.example.ai.config;

import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * AI 配置类
 * 
 * 注意：Spring AI 自动配置会创建 ChatModel Bean
 * 这里只需要创建 ChatClient
 */
@Configuration
public class AiConfig {

    /**
     * OpenAI Chat 客户端
     * ChatModel 由 spring-ai-openai-spring-boot-starter 自动配置
     */
    @Bean
    public ChatClient chatClient(OpenAiChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }
}
