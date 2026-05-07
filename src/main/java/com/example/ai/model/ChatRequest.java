package com.example.ai.model;

import lombok.Data;
import java.util.List;

/**
 * 聊天请求
 */
@Data
public class ChatRequest {
    
    /**
     * 用户消息
     */
    private String message;
    
    /**
     * 会话ID
     */
    private String sessionId;
    
    /**
     * 是否启用RAG
     */
    private Boolean enableRag = false;
    
    /**
     * AI模型
     */
    private String model = "openai";
    
    /**
     * 对话历史
     */
    private List<ChatMessage> history;
    
    @Data
    public static class ChatMessage {
        private String role;
        private String content;
    }
}
