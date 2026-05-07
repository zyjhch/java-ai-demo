package com.example.ai.service.impl;

import com.example.ai.service.RagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RagServiceImpl implements RagService {

    private final List<KnowledgeEntry> knowledgeBase = new ArrayList<>();
    
    public RagServiceImpl() {
        initKnowledgeBase();
    }
    
    private void initKnowledgeBase() {
        knowledgeBase.add(new KnowledgeEntry(
            "Java Spring Boot 如何配置多数据源",
            """
            Spring Boot 配置多数据源步骤:
            1. 引入数据库驱动依赖
            2. 配置主从数据源 @Configuration
            3. 创建 DataSource Bean，@Primary 指定主数据源
            4. 配置 SqlSessionFactory
            5. 配置事务管理器
            """
        ));
        
        knowledgeBase.add(new KnowledgeEntry(
            "Spring AI 如何调用GPT",
            """
            Spring AI 调用 OpenAI/GPT 步骤:
            1. 添加依赖 spring-ai-openai-spring-boot-starter
            2. 配置 api-key 和 base-url
            3. 注入 ChatClient 或 ChatModel
            4. 调用 chatModel.call() 方法
            """
        ));
        
        knowledgeBase.add(new KnowledgeEntry(
            "Java 内存泄漏如何排查",
            """
            排查 Java 内存泄漏常用方法:
            1. 使用 jmap -heap 打印堆内存
            2. jmap -dump 导出堆转储文件
            3. 使用 MAT / JProfiler 分析
            4. 查看 GC 日志
            5. 常见泄漏点: 集合类未清理、静态集合持有对象、未关闭的资源
            """
        ));
        
        knowledgeBase.add(new KnowledgeEntry(
            "Spring Boot 如何实现异步任务",
            """
            Spring Boot 异步任务实现:
            1. @EnableAsync 开启异步支持
            2. @Async 标注方法为异步
            3. 自定义线程池配置
            示例:
            @Configuration
            @EnableAsync
            public class AsyncConfig {
                @Bean
                public Executor asyncExecutor() {
                    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
                    executor.setCorePoolSize(5);
                    executor.setMaxPoolSize(10);
                    executor.setQueueCapacity(100);
                    executor.initialize();
                    return executor;
                }
            }
            """
        ));
        
        knowledgeBase.add(new KnowledgeEntry(
            "Redis 常用场景和命令",
            """
            Redis 常用场景:
            1. 缓存 - String类型
            2. 分布式锁 - SETNX
            3. 限流 - 计数器
            4. Session共享
            5. 消息队列 - List/Stream
            
            常用命令:
            - GET/SET key value
            - HSET/HGET hash field
            - LPUSH/RPOP list
            - INCR counter
            - EXPIRE key seconds
            """
        ));
    }

    @Override
    public List<String> retrieve(String query) {
        List<String> results = new ArrayList<>();
        String lowerQuery = query.toLowerCase();
        
        for (KnowledgeEntry entry : knowledgeBase) {
            String[] keywords = lowerQuery.split("\\s+");
            int matchCount = 0;
            for (String keyword : keywords) {
                if (keyword.length() > 2 && 
                    (entry.question.toLowerCase().contains(keyword) || 
                     entry.answer.toLowerCase().contains(keyword))) {
                    matchCount++;
                }
            }
            
            if (matchCount > 0) {
                results.add(entry.question + "\n\n" + entry.answer);
            }
        }
        
        return results.stream().limit(3).collect(Collectors.toList());
    }

    @Override
    public void addDocument(String content, String metadata) {
        knowledgeBase.add(new KnowledgeEntry(metadata, content));
    }
    
    private static class KnowledgeEntry {
        String question;
        String answer;
        
        KnowledgeEntry(String question, String answer) {
            this.question = question;
            this.answer = answer;
        }
    }
}
