# 分布式IM服务实现说明

## 项目概述
本项目基于WebSocket + Redis + RocketMQ技术栈实现了一个分布式即时通讯(IM)服务，支持商家与用户之间的实时消息通信。该服务已集成到外卖服务系统中，为商家和消费者提供实时沟通功能。

## 技术架构

### 核心技术栈
- **WebSocket**: 提供实时双向通信能力
- **STOMP**: WebSocket子协议，用于消息格式化和路由
- **Redis**: 
  - 服务内消息转发
  - 跨服务消息队列
  - 会话存储和缓存
- **RocketMQ**: 跨服务消息通信中间件
- **Spring Boot**: 微服务框架
- **MyBatis-Plus**: 数据持久化框架

### 系统架构图
```mermaid
graph TB
    subgraph "消费者服务"
        A[WebSocket客户端]
        B[WebSocket控制器]
        C[聊天服务]
        D[Redis消息服务]
        E[RocketMQ生产者]
        F[数据库]
    end
    
    subgraph "商家服务"
        G[WebSocket客户端]
        H[WebSocket控制器]
        I[聊天服务]
        J[Redis消息服务]
        K[RocketMQ生产者]
        L[RocketMQ消费者]
    end
    
    subgraph "基础设施"
        M[Redis服务器]
        N[RocketMQ服务器]
    end
    
    A <--WebSocket--> B
    B --> C
    C --> D
    C --> E
    C --> F
    
    G <--WebSocket--> H
    H --> I
    I --> J
    I --> K
    L --> H
    
    D <--Redis消息队列--> M
    E <--RocketMQ--> N
    K <--RocketMQ--> N
    N <--RocketMQ--> L
    
    style M fill:#f9f,stroke:#333
    style N fill:#bbf,stroke:#333
```

## 功能特性

### 1. 实时消息通信
- 支持用户与商家之间的实时文本消息传输
- 支持多种消息类型：文本、图片、文件
- 支持消息已读状态管理

### 2. 分布式架构
- 跨服务消息通信（消费者服务 ↔ 商家服务）
- 消息持久化存储
- 高可用性和可扩展性

### 3. 消息管理
- 消息历史记录查询
- 未读消息统计
- 消息批量标记已读

### 4. 安全性
- 用户身份验证
- 消息发送权限控制
- 数据加密存储

## 核心组件

### 1. 消息实体类
- `ChatMessage`: 聊天消息实体
- `Message`: 数据库消息实体
- `MessageVO`: 消息视图对象

### 2. WebSocket组件
- `WebSocketConfig`: WebSocket配置类
- `WebSocketController`: WebSocket消息控制器

### 3. 消息队列组件
- `ChatMessageProducer`: RocketMQ消息生产者
- `ChatMessageConsumer`: RocketMQ消息消费者
- `RedisMessageService`: Redis消息服务
- `RedisMessageListener`: Redis消息监听器

### 4. 业务服务组件
- `ChatService`: 聊天服务（整合各组件）
- `MessageService`: 消息服务（数据库操作）
- `RedisMessageService`: Redis消息服务

## 服务间通信流程

### 消息发送流程
1. 用户/商家通过WebSocket客户端发送消息
2. WebSocket控制器接收消息并转发给聊天服务
3. 聊天服务执行以下操作：
   - 保存消息到数据库（消费者服务）
   - 发布消息到Redis（服务内转发）
   - 发送消息到RocketMQ（跨服务转发）
4. RocketMQ消费者接收消息并通过WebSocket发送给接收者

### 跨服务消息转发
```
[用户服务] --(保存消息)--> [数据库]
[用户服务] --(Redis发布)--> [Redis服务器]
[用户服务] --(RocketMQ发送)--> [RocketMQ服务器] --> [商家服务]
[商家服务] --(RocketMQ接收)--> [RocketMQ消费者] --(WebSocket推送)--> [商家客户端]
```

## 部署配置

### 环境要求
- JDK 17+
- Redis服务器
- RocketMQ服务器
- MySQL数据库

### 配置文件
#### consumer/src/main/resources/application.yml
```yaml
# RocketMQ配置
rocketmq:
  name-server: localhost:9876
  producer:
    group: consumer-producer-group

# Redis配置
spring:
  data:
    redis:
      host: localhost
      port: 6379
      database: 1
```

#### merchant/src/main/resources/application.yml
```yaml
# RocketMQ配置
rocketmq:
  name-server: localhost:9876
  producer:
    group: merchant-producer-group

# Redis配置
spring:
  data:
    redis:
      host: localhost
      port: 6379
      database: 2
```

### Maven依赖
```xml
<!-- WebSocket支持 -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-websocket</artifactId>
</dependency>

<!-- RocketMQ支持 -->
<dependency>
    <groupId>org.apache.rocketmq</groupId>
    <artifactId>rocketmq-spring-boot-starter</artifactId>
    <version>2.2.3</version>
</dependency>
```

## API接口

### WebSocket端点
- **连接地址**: `/ws`
- **消息发送**: `/app/chat`
- **消息订阅**: `/user/queue/messages`

### RESTful API
- **发送消息**: `POST /api/messages`
- **查询消息列表**: `GET /api/messages`
- **查询未读消息数**: `GET /api/messages/unread-count`
- **标记消息已读**: `PUT /api/messages/{messageId}/read`
- **批量标记已读**: `PUT /api/messages/batch-read`
- **获取聊天记录**: `GET /api/messages/chat`

## 前端集成

### 连接示例
```javascript
const socket = new SockJS('/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function (frame) {
    // 订阅消息
    stompClient.subscribe('/user/queue/messages', function (message) {
        const chatMessage = JSON.parse(message.body);
        // 处理接收到的消息
    });
    
    // 发送消息
    const chatMessage = {
        senderId: 1,
        receiverId: 2,
        content: "Hello!",
        contentType: 1
    };
    stompClient.send("/app/chat", {}, JSON.stringify(chatMessage));
});
```

## 测试验证

### 单元测试
- `ChatServiceTest`: 聊天服务测试
- `MessageServiceTest`: 消息服务测试
- `RedisMessageServiceTest`: Redis消息服务测试

### 集成测试
- WebSocket连接测试
- 消息发送与接收测试
- 跨服务消息通信测试

## 性能优化

### 连接管理
- 使用连接池管理WebSocket连接
- 实现连接心跳机制
- 处理连接断开重连

### 消息处理
- 消息批量处理
- 异步消息处理
- 消息缓存优化

### 数据库优化
- 消息表索引优化
- 分页查询优化
- 定期清理过期消息

## 安全措施

### 认证授权
- JWT令牌验证
- 用户身份校验
- 消息发送权限控制

### 数据安全
- 敏感信息加密
- SQL注入防护
- XSS攻击防护

### 系统安全
- 消息频率限制
- 连接数限制
- 异常访问监控

## 监控运维

### 日志记录
- 消息发送日志
- 消息接收日志
- 异常错误日志

### 性能监控
- 消息延迟监控
- 系统资源监控
- 连接状态监控

### 告警机制
- 消息积压告警
- 系统异常告警
- 性能阈值告警

## 扩展功能

### 即将实现
1. **多媒体消息支持**
   - 图片消息
   - 语音消息
   - 视频消息

2. **群聊功能**
   - 多人聊天室
   - 群组管理
   - @功能

3. **消息增强**
   - 消息撤回
   - 已读回执
   - 消息搜索

4. **通知系统**
   - 系统通知
   - 订单状态通知
   - 促销活动通知

## 常见问题

### 1. WebSocket连接失败
**问题描述**: 客户端无法连接到WebSocket服务器
**解决方案**: 
- 检查服务器地址和端口配置
- 验证网络连接状态
- 确认防火墙设置

### 2. 消息发送失败
**问题描述**: 消息无法成功发送
**解决方案**:
- 检查RocketMQ服务器状态
- 验证消息格式是否正确
- 查看相关日志信息

### 3. 消息接收延迟
**问题描述**: 消息接收存在明显延迟
**解决方案**:
- 检查消费者处理能力
- 优化消息处理逻辑
- 增加消费者实例数量

## 贡献指南

### 开发环境搭建
1. 克隆项目代码
2. 安装依赖环境（Redis、RocketMQ、MySQL）
3. 配置application.yml文件
4. 启动各服务模块

### 代码规范
- 遵循Java编码规范
- 使用Lombok简化代码
- 编写单元测试
- 添加必要的注释

### 提交规范
- 使用有意义的提交信息
- 遵循Git工作流
- 代码审查后合并

## 许可证
本项目采用MIT许可证，详情请查看LICENSE文件。

## 联系方式
如有任何问题或建议，请联系项目维护团队。