package com.example.ai.service.impl;

import com.example.ai.model.ChatRequest;
import com.example.ai.model.ChatResponse;
import com.example.ai.service.ChatService;
import com.example.ai.service.RagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class ChatServiceImpl implements ChatService {

    private final ChatClient chatClient;
    private final RagService ragService;

    public ChatServiceImpl(ChatClient chatClient, RagService ragService) {
        this.chatClient = chatClient;
        this.ragService = ragService;
    }

    @Override
    public com.example.ai.model.ChatResponse chat(ChatRequest request) {
        long startTime = System.currentTimeMillis();
        
        try {
            String response = chatClient.prompt()
                    .user(request.getMessage())
                    .call()
                    .content();
            
            long latency = System.currentTimeMillis() - startTime;
            
            return com.example.ai.model.ChatResponse.builder()
                    .content(response)
                    .model(request.getModel())
                    .tokens(0)
                    .sessionId(request.getSessionId() != null ? 
                        request.getSessionId() : UUID.randomUUID().toString())
                    .latencyMs(latency)
                    .success(true)
                    .build();
                    
        } catch (Exception e) {
            log.error("AI调用失败", e);
            return com.example.ai.model.ChatResponse.builder()
                    .content("抱歉，AI服务暂时不可用: " + e.getMessage())
                    .success(false)
                    .error(e.getMessage())
                    .build();
        }
    }

    @Override
    public Flux<String> chatStream(ChatRequest request) {
        String systemPrompt = """
            你是一个专业的Java技术顾问，擅长回答技术问题。
            请用简洁、专业的方式回答问题。
            """;
        
        return chatClient.prompt()
                .system(systemPrompt)
                .user(request.getMessage())
                .stream()
                .content();
    }

    @Override
    public com.example.ai.model.ChatResponse ragChat(ChatRequest request) {
        long startTime = System.currentTimeMillis();
        
        try {
            // 1. 检索相关知识
            List<String> relevantDocs = ragService.retrieve(request.getMessage());
            
            // 2. 构建带上下文的提示词
            String context = relevantDocs.isEmpty() ? "" : 
                "\n\n相关知识:\n" + String.join("\n---\n", relevantDocs);
            
            String prompt = """
                你是一个专业的技术顾问。请根据以下知识回答问题。
                
                %s
                
                用户问题: %s
                
                请基于以上知识，准确回答。
                """.formatted(context, request.getMessage());
            
            String response = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
            
            long latency = System.currentTimeMillis() - startTime;
            
            return com.example.ai.model.ChatResponse.builder()
                    .content(response)
                    .model(request.getModel())
                    .sessionId(request.getSessionId())
                    .latencyMs(latency)
                    .success(true)
                    .build();
                    
        } catch (Exception e) {
            log.error("RAG调用失败", e);
            return com.example.ai.model.ChatResponse.builder()
                    .content("RAG服务暂时不可用: " + e.getMessage())
                    .success(false)
                    .error(e.getMessage())
                    .build();
        }
    }
}
