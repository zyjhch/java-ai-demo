package com.example.ai.service;

import java.util.List;

/**
 * RAG 服务接口
 */
public interface RagService {
    
    /**
     * 检索相关文档
     */
    List<String> retrieve(String query);
    
    /**
     * 添加文档
     */
    void addDocument(String content, String metadata);
}
