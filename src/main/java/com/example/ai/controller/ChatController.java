package com.example.ai.controller;

import com.example.ai.model.ChatRequest;
import com.example.ai.model.ChatResponse;
import com.example.ai.service.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/ai")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * 同步聊天接口
     */
    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        log.info("收到聊天请求: {}", request.getMessage());
        
        ChatResponse response;
        if (Boolean.TRUE.equals(request.getEnableRag())) {
            response = chatService.ragChat(request);
        } else {
            response = chatService.chat(request);
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * 流式聊天接口
     */
    @PostMapping(value = "/chat/stream", 
                 produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestBody ChatRequest request) {
        log.info("收到流式聊天请求: {}", request.getMessage());
        return chatService.chatStream(request);
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "UP");
        result.put("timestamp", System.currentTimeMillis());
        result.put("service", "Spring AI Demo");
        return ResponseEntity.ok(result);
    }
}
