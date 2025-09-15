# 分布式IM服务集成指南

## 概述
本文档详细说明了如何集成基于WebSocket + Redis + RocketMQ技术栈实现的分布式IM服务，支持商家与用户之间的实时消息通信。

## 技术架构
- **WebSocket**: 实现实时双向通信
- **Redis**: 服务内消息转发和跨服务消息队列
- **RocketMQ**: 跨服务消息通信
- **STOMP**: WebSocket子协议，提供消息格式化和路由

## 核心组件

### 1. 消息实体类
```java
public class ChatMessage {
    public enum MessageType {
        CHAT,    // 聊天消息
        JOIN,    // 用户加入
        LEAVE    // 用户离开
    }
    
    private MessageType type;        // 消息类型
    private Long senderId;           // 发送者ID
    private String senderName;       // 发送者名称
    private Integer senderType;      // 发送者类型（1: 用户, 2: 商家）
    private Long receiverId;         // 接收者ID
    private String receiverName;     // 接收者名称
    private Integer receiverType;    // 接收者类型（1: 用户, 2: 商家）
    private Long orderId;            // 订单ID
    private String content;          // 消息内容
    private Integer contentType;     // 内容类型（1: 文本, 2: 图片, 3: 文件）
    private LocalDateTime createTime; // 创建时间
}
```

### 2. WebSocket配置
```java
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws").setAllowedOriginPatterns("*").withSockJS();
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic", "/queue");
        registry.setApplicationDestinationPrefixes("/app");
        registry.setUserDestinationPrefix("/user");
    }
}
```

### 3. 消息生产者（RocketMQ）
```java
@Component
@RequiredArgsConstructor
public class ChatMessageProducer {
    private final RocketMQTemplate rocketMQTemplate;
    
    public void sendChatMessage(ChatMessage chatMessage) {
        rocketMQTemplate.sendOneWay("chat-message-topic", 
            MessageBuilder.withPayload(chatMessage).build());
    }
}
```

### 4. 消息消费者（RocketMQ）
```java
@Component
@RocketMQMessageListener(topic = "chat-message-topic", consumerGroup = "chat-consumer-group")
@RequiredArgsConstructor
public class ChatMessageConsumer implements RocketMQListener<ChatMessage> {
    private final SimpMessagingTemplate messagingTemplate;
    
    @Override
    public void onMessage(ChatMessage chatMessage) {
        // 通过WebSocket将消息发送给接收者
        messagingTemplate.convertAndSendToUser(
            String.valueOf(chatMessage.getReceiverId()), 
            "/queue/messages", 
            chatMessage);
    }
}
```

### 5. Redis消息服务
```java
@Service
@RequiredArgsConstructor
public class RedisMessageService {
    private final RedisTemplate<String, Object> redisQueueTemplate;
    
    public void publishChatMessage(ChatMessage chatMessage) {
        String messageJson = objectMapper.writeValueAsString(chatMessage);
        redisQueueTemplate.convertAndSend("chat-message-channel", messageJson);
    }
}
```

## 服务间通信流程

### 消息发送流程
1. 用户/商家通过WebSocket发送消息到`/app/chat`
2. WebSocket控制器接收消息并调用聊天服务
3. 聊天服务执行以下操作：
   - 保存消息到数据库
   - 发布消息到Redis（服务内转发）
   - 发送消息到RocketMQ（跨服务转发）
4. RocketMQ消费者接收消息并通过WebSocket发送给接收者

### 跨服务消息转发
```
[用户服务] --RocketMQ--> [商家服务]
[商家服务] --RocketMQ--> [用户服务]
```

## API接口

### WebSocket连接
- **端点**: `/ws`
- **协议**: STOMP over WebSocket
- **示例连接URL**: `ws://localhost:8087/ws`

### 消息发送
- **目的地**: `/app/chat`
- **消息体**: ChatMessage对象

### 消息接收
- **订阅地址**: `/user/queue/messages`
- **消息体**: ChatMessage对象

## 前端集成示例

### JavaScript客户端代码
```javascript
// 创建WebSocket连接
const socket = new SockJS('/ws');
const stompClient = Stomp.over(socket);

// 连接到服务器
stompClient.connect({}, function (frame) {
    console.log('Connected: ' + frame);
    
    // 订阅消息
    stompClient.subscribe('/user/queue/messages', function (message) {
        const chatMessage = JSON.parse(message.body);
        displayMessage(chatMessage);
    });
});

// 发送消息
function sendMessage(content, receiverId) {
    const chatMessage = {
        type: 'CHAT',
        senderId: currentUserId,
        senderName: currentUserName,
        senderType: currentUserType,
        receiverId: receiverId,
        receiverName: receiverName,
        receiverType: receiverType,
        content: content,
        contentType: 1,
        createTime: new Date()
    };
    
    stompClient.send("/app/chat", {}, JSON.stringify(chatMessage));
}

// 显示消息
function displayMessage(chatMessage) {
    const messageElement = document.createElement('div');
    messageElement.innerHTML = `
        <div class="message ${chatMessage.senderId === currentUserId ? 'sent' : 'received'}">
            <div class="sender">${chatMessage.senderName}</div>
            <div class="content">${chatMessage.content}</div>
            <div class="time">${formatTime(chatMessage.createTime)}</div>
        </div>
    `;
    document.getElementById('message-container').appendChild(messageElement);
}
```

### Vue.js组件示例
```vue
<template>
  <div class="chat-container">
    <div class="message-list" ref="messageList">
      <div 
        v-for="message in messages" 
        :key="message.id"
        :class="['message', message.senderId === currentUserId ? 'sent' : 'received']"
      >
        <div class="sender">{{ message.senderName }}</div>
        <div class="content">{{ message.content }}</div>
        <div class="time">{{ formatTime(message.createTime) }}</div>
      </div>
    </div>
    
    <div class="input-area">
      <input 
        v-model="newMessage" 
        @keyup.enter="sendMessage"
        placeholder="输入消息..."
      />
      <button @click="sendMessage">发送</button>
    </div>
  </div>
</template>

<script>
import SockJS from 'sockjs-client';
import Stomp from 'stompjs';

export default {
  data() {
    return {
      stompClient: null,
      messages: [],
      newMessage: '',
      currentUserId: null,
      currentUserName: null,
      currentUserType: null,
      receiverId: null,
      receiverName: null,
      receiverType: null
    };
  },
  
  mounted() {
    this.connect();
  },
  
  methods: {
    connect() {
      const socket = new SockJS('/ws');
      this.stompClient = Stomp.over(socket);
      
      this.stompClient.connect({}, frame => {
        console.log('Connected: ' + frame);
        
        // 订阅消息
        this.stompClient.subscribe('/user/queue/messages', message => {
          const chatMessage = JSON.parse(message.body);
          this.messages.push(chatMessage);
          this.$nextTick(() => {
            this.scrollToBottom();
          });
        });
      });
    },
    
    sendMessage() {
      if (this.newMessage.trim() && this.stompClient) {
        const chatMessage = {
          type: 'CHAT',
          senderId: this.currentUserId,
          senderName: this.currentUserName,
          senderType: this.currentUserType,
          receiverId: this.receiverId,
          receiverName: this.receiverName,
          receiverType: this.receiverType,
          content: this.newMessage,
          contentType: 1,
          createTime: new Date()
        };
        
        this.stompClient.send("/app/chat", {}, JSON.stringify(chatMessage));
        this.newMessage = '';
      }
    },
    
    formatTime(time) {
      return new Date(time).toLocaleString('zh-CN');
    },
    
    scrollToBottom() {
      const container = this.$refs.messageList;
      container.scrollTop = container.scrollHeight;
    }
  }
};
</script>

<style scoped>
.chat-container {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.message {
  margin-bottom: 15px;
  padding: 10px;
  border-radius: 8px;
}

.message.sent {
  background-color: #0084ff;
  color: white;
  text-align: right;
  margin-left: 20%;
}

.message.received {
  background-color: #f0f0f0;
  text-align: left;
  margin-right: 20%;
}

.input-area {
  display: flex;
  padding: 10px;
  border-top: 1px solid #eee;
}

.input-area input {
  flex: 1;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  margin-right: 10px;
}

.input-area button {
  padding: 10px 20px;
  background-color: #0084ff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}
</style>
```

## 配置要求

### application.yml配置
```yaml
# RocketMQ配置
rocketmq:
  name-server: localhost:9876
  producer:
    group: consumer-producer-group
    send-message-timeout: 3000
    retry-times-when-send-failed: 2
    retry-times-when-send-async-failed: 2

# Redis配置
spring:
  data:
    redis:
      host: localhost
      port: 6379
      database: 1
      timeout: 3000ms
```

### Maven依赖
```xml
<!-- WebSocket支持 -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-websocket</artifactId>
</dependency>

<!-- STOMP支持 -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-reactor-netty</artifactId>
</dependency>

<!-- RocketMQ支持 -->
<dependency>
    <groupId>org.apache.rocketmq</groupId>
    <artifactId>rocketmq-spring-boot-starter</artifactId>
    <version>2.2.3</version>
</dependency>
```

## 部署要求

### 环境依赖
1. **Redis服务器**: 用于消息队列和缓存
2. **RocketMQ服务器**: 用于跨服务消息通信
3. **Nacos服务器**: 用于服务注册与发现（可选）

### 启动顺序
1. 启动Redis服务器
2. 启动RocketMQ服务器
3. 启动Nacos服务器（如果使用）
4. 启动商家服务
5. 启动消费者服务

## 安全考虑

### 认证与授权
- WebSocket连接应通过JWT令牌进行认证
- 消息发送应验证发送者身份
- 消息接收应验证接收者身份

### 数据加密
- 敏感消息内容应进行加密存储
- WebSocket通信建议使用WSS协议

### 防止攻击
- 实施消息频率限制
- 防止XSS攻击，对消息内容进行转义
- 实施CSRF保护

## 性能优化

### 消息存储
- 实施消息分页加载
- 使用数据库索引优化查询性能
- 定期清理过期消息

### 连接管理
- 实施WebSocket连接池
- 处理连接断开重连
- 优化心跳机制

### 缓存策略
- 使用Redis缓存频繁访问的消息
- 实施合理的缓存过期策略

## 监控与日志

### 日志记录
- 记录消息发送和接收日志
- 记录异常和错误信息
- 记录性能指标

### 监控指标
- 消息发送成功率
- 消息延迟时间
- 连接数和在线用户数
- 系统资源使用情况

## 故障排除

### 常见问题
1. **WebSocket连接失败**
   - 检查服务器地址和端口
   - 验证网络连接
   - 检查防火墙设置

2. **消息发送失败**
   - 检查RocketMQ服务器状态
   - 验证消息格式
   - 查看日志信息

3. **消息接收延迟**
   - 检查消费者处理能力
   - 优化消息处理逻辑
   - 增加消费者实例

### 调试建议
- 启用详细日志记录
- 使用消息追踪ID
- 监控系统性能指标
- 定期检查系统健康状态

## 扩展功能

### 未来增强
1. **多媒体消息支持**
   - 图片、音频、视频消息
   - 文件传输功能

2. **群聊功能**
   - 多人聊天室
   - 群组管理

3. **消息状态**
   - 已读回执
   - 消息撤回

4. **离线消息**
   - 离线消息存储
   - 上线后推送

5. **消息搜索**
   - 历史消息搜索
   - 关键词高亮

## 联系方式
如有任何问题或建议，请联系技术支持团队。