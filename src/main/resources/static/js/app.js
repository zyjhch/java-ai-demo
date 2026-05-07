/**
 * Spring AI 智能问答 - 前端JS
 */

// 配置
const API_BASE = '/api/ai';

// 状态
let enableRag = false;
let enableStream = true;
let sessionId = generateSessionId();

// DOM元素
const chatBox = document.getElementById('chatBox');
const messageInput = document.getElementById('messageInput');
const sendBtn = document.getElementById('sendBtn');
const statusEl = document.getElementById('status');

/**
 * 生成会话ID
 */
function generateSessionId() {
    return 'session_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9);
}

/**
 * 切换RAG模式
 */
function toggleRag() {
    enableRag = !enableRag;
    const btn = document.getElementById('ragToggle');
    btn.classList.toggle('active', enableRag);
}

/**
 * 切换流式输出
 */
function toggleStream() {
    enableStream = !enableStream;
    const btn = document.getElementById('streamToggle');
    btn.classList.toggle('active', enableStream);
}

/**
 * 处理回车发送
 */
function handleKeyPress(event) {
    if (event.key === 'Enter' && !event.shiftKey) {
        event.preventDefault();
        sendMessage();
    }
}

/**
 * 添加消息到聊天框
 */
function addMessage(role, content, time) {
    const messageDiv = document.createElement('div');
    messageDiv.className = `message ${role}`;
    
    const contentDiv = document.createElement('div');
    contentDiv.className = 'message-content';
    contentDiv.textContent = content;
    
    const timeDiv = document.createElement('div');
    timeDiv.className = 'time';
    timeDiv.textContent = time || formatTime(new Date());
    
    messageDiv.appendChild(contentDiv);
    messageDiv.appendChild(timeDiv);
    chatBox.appendChild(messageDiv);
    
    scrollToBottom();
    return contentDiv;
}

/**
 * 显示加载动画
 */
function showTypingIndicator() {
    const messageDiv = document.createElement('div');
    messageDiv.className = 'message ai';
    messageDiv.id = 'typingIndicator';
    
    const indicator = document.createElement('div');
    indicator.className = 'typing-indicator';
    indicator.innerHTML = '<span></span><span></span><span></span>';
    
    messageDiv.appendChild(indicator);
    chatBox.appendChild(messageDiv);
    scrollToBottom();
}

/**
 * 移除加载动画
 */
function removeTypingIndicator() {
    const indicator = document.getElementById('typingIndicator');
    if (indicator) {
        indicator.remove();
    }
}

/**
 * 滚动到底部
 */
function scrollToBottom() {
    chatBox.scrollTop = chatBox.scrollHeight;
}

/**
 * 格式化时间
 */
function formatTime(date) {
    const hours = date.getHours().toString().padStart(2, '0');
    const minutes = date.getMinutes().toString().padStart(2, '0');
    return `${hours}:${minutes}`;
}

/**
 * 显示状态
 */
function setStatus(text, isLoading = false) {
    statusEl.textContent = text;
    statusEl.className = 'status' + (isLoading ? ' loading' : '');
}

/**
 * 发送消息
 */
async function sendMessage() {
    const message = messageInput.value.trim();
    if (!message) return;
    
    // 禁用输入
    messageInput.value = '';
    sendBtn.disabled = true;
    setStatus('正在思考...', true);
    
    // 添加用户消息
    addMessage('user', message);
    
    if (enableStream) {
        await sendStreamMessage(message);
    } else {
        await sendSyncMessage(message);
    }
    
    // 恢复输入
    sendBtn.disabled = false;
    messageInput.focus();
    setStatus('');
}

/**
 * 同步发送消息
 */
async function sendSyncMessage(message) {
    try {
        const response = await fetch(`${API_BASE}/chat`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                message: message,
                sessionId: sessionId,
                enableRag: enableRag,
                model: 'openai'
            })
        });
        
        const data = await response.json();
        
        if (data.success) {
            addMessage('ai', data.content);
        } else {
            addMessage('ai error', '抱歉: ' + data.error);
        }
    } catch (error) {
        addMessage('ai error', '网络错误，请检查服务是否启动');
    }
}

/**
 * 流式发送消息
 */
async function sendStreamMessage(message) {
    showTypingIndicator();
    
    try {
        const response = await fetch(`${API_BASE}/chat/stream`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                message: message,
                sessionId: sessionId,
                enableRag: enableRag,
                model: 'openai'
            })
        });
        
        removeTypingIndicator();
        
        if (!response.ok) {
            addMessage('ai error', '服务错误，请检查API配置');
            return;
        }
        
        // 创建AI消息元素
        const aiMessage = addMessage('ai', '');
        
        // 获取Reader
        const reader = response.body.getReader();
        const decoder = new TextDecoder();
        let result = '';
        
        // 读取流
        while (true) {
            const { done, value } = await reader.read();
            if (done) break;
            
            const chunk = decoder.decode(value, { stream: true });
            result += chunk;
            aiMessage.textContent = result;
            scrollToBottom();
        }
        
    } catch (error) {
        removeTypingIndicator();
        addMessage('ai error', '网络错误，请检查服务是否启动');
    }
}

/**
 * 页面加载完成后聚焦输入框
 */
document.addEventListener('DOMContentLoaded', function() {
    messageInput.focus();
});
