# Spring AI 智能问答系统

基于 Spring Boot + Spring AI 的智能问答系统，支持普通对话和 RAG 知识库问答。

## 功能特性

- ✅ 普通 AI 对话（GPT/通义千问）
- ✅ 流式输出（打字机效果）
- ✅ RAG 知识库问答
- ✅ 预置 Java 技术知识库
- ✅ 简洁美观的 Web 界面

## 项目结构

```
spring-ai-demo/
├── pom.xml
├── src/main/
│   ├── java/com/example/ai/
│   │   ├── SpringAiDemoApplication.java    # 主启动类
│   │   ├── config/
│   │   │   ├── AiConfig.java               # AI配置
│   │   │   └── WebConfig.java              # Web配置
│   │   ├── controller/
│   │   │   ├── ChatController.java         # API接口
│   │   │   └── PageController.java         # 页面路由
│   │   ├── service/
│   │   │   ├── ChatService.java            # 聊天服务接口
│   │   │   ├── RagService.java             # RAG服务接口
│   │   │   └── impl/
│   │   │       ├── ChatServiceImpl.java    # 聊天服务实现
│   │   │       └── RagServiceImpl.java     # RAG服务实现
│   │   └── model/
│   │       ├── ChatRequest.java            # 请求模型
│   │       └── ChatResponse.java           # 响应模型
│   └── resources/
│       ├── application.yml                 # 配置文件
│       ├── static/js/app.js                # 前端JS
│       └── templates/index.html            # 首页HTML
└── README.md
```

## 快速开始

### 1. 配置 API Key

编辑 `src/main/resources/application.yml`，填入你的 API Key：

```yaml
spring:
  ai:
    openai:
      api-key: sk-your-api-key-here  # 替换这里
```

**获取 API Key：**
- OpenAI: https://platform.openai.com/api-keys
- 阿里云通义千问: https://dashscope.console.aliyun.com/

### 2. 编译运行

```bash
# 编译
mvn clean package -DskipTests

# 运行
java -jar target/spring-ai-demo-1.0.0.jar

# 或者直接运行
mvn spring-boot:run
```

### 3. 访问

打开浏览器访问：http://localhost:8080

## 使用说明

### 普通对话
- 直接输入问题，AI 会回答

### RAG 知识库模式
- 点击 "📚 RAG知识库" 按钮开启
- 内置 Java 技术知识：
  - Spring Boot 多数据源配置
  - Spring AI 调用方法
  - Java 内存泄漏排查
  - 异步任务实现
  - Redis 常用场景

### 流式输出
- 点击 "🌊 流式输出" 开关
- 开启后会有打字机效果

## API 接口

### 同步聊天
```bash
POST /api/ai/chat
Content-Type: application/json

{
    "message": "Java如何处理并发？",
    "enableRag": false
}
```

### 流式聊天
```bash
POST /api/ai/chat/stream
Content-Type: application/json

{
    "message": "介绍一下Spring Boot",
    "enableRag": true
}
```

### 健康检查
```bash
GET /api/ai/health
```

## 扩展知识库

编辑 `RagServiceImpl.java` 的 `initKnowledgeBase()` 方法，添加更多知识：

```java
knowledgeBase.add(new KnowledgeEntry(
    "问题标题",
    """
    答案内容...
    """
));
```

## 技术栈

- Spring Boot 3.3.0
- Spring AI 1.0.0-M6
- JDK 17+
- Maven

## License

MIT
