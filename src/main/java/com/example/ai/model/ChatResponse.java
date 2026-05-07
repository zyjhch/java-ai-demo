package com.example.ai.model;

import lombok.Builder;
import lombok.Data;

/**
 * 聊天响应
 */
@Data
@Builder
public class ChatResponse {
    
    private String content;
    private String model;
    private Integer tokens;
    private String sessionId;
    private Long latencyMs;
    private Boolean success;
    private String error;
}
