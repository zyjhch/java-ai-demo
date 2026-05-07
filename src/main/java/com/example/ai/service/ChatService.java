package com.example.ai.service;

import com.example.ai.model.ChatRequest;
import com.example.ai.model.ChatResponse;
import reactor.core.publisher.Flux;

/**
 * 聊天服务接口
 */
public interface ChatService {
    
    /**
     * 同步聊天
     */
    ChatResponse chat(ChatRequest request);
    
    /**
     * 流式聊天
     */
    Flux<String> chatStream(ChatRequest request);
    
    /**
     * RAG知识库问答
     */
    ChatResponse ragChat(ChatRequest request);
}
