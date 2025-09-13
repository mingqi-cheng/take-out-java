# 前端通讯窗口组件实现指南

## 1. 通讯窗口功能说明

通讯窗口允许买家和卖家在订单上下文中进行实时消息交流。

## 2. API接口列表

### 消费者端接口（买家）
- 发送消息: `POST /api/messages`
- 查询消息列表: `GET /api/messages`
- 查询未读消息数量: `GET /api/messages/unread-count`
- 标记消息为已读: `PUT /api/messages/{messageId}/read`
- 批量标记消息为已读: `PUT /api/messages/batch-read?senderId={senderId}`

### 商家端接口（卖家）
- 发送消息: `POST /api/messages`
- 查询消息列表: `GET /api/messages`
- 查询未读消息数量: `GET /api/messages/unread-count`
- 标记消息为已读: `PUT /api/messages/{messageId}/read`
- 批量标记消息为已读: `PUT /api/messages/batch-read?senderId={senderId}`

## 3. 前端组件实现示例

### Vue.js 通讯窗口组件示例

```vue
<template>
  <div class="message-window">
    <div class="message-header">
      <h3>与 {{ otherPartyName }} 的对话</h3>
      <button @click="closeWindow">关闭</button>
    </div>
    
    <div class="message-list" ref="messageList">
      <div 
        v-for="message in messages" 
        :key="message.id" 
        :class="['message-item', message.senderId === currentUserId ? 'sent' : 'received']"
      >
        <div class="message-content">
          {{ message.content }}
        </div>
        <div class="message-time">
          {{ formatTime(message.createTime) }}
        </div>
      </div>
    </div>
    
    <div class="message-input">
      <textarea 
        v-model="newMessage" 
        placeholder="输入消息内容..."
        @keydown.enter="sendMessage"
      ></textarea>
      <button @click="sendMessage" :disabled="!newMessage.trim()">发送</button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'MessageWindow',
  props: {
    orderId: {
      type: Number,
      required: true
    },
    otherPartyId: {
      type: Number,
      required: true
    },
    otherPartyName: {
      type: String,
      required: true
    },
    userType: {
      type: String, // 'consumer' 或 'merchant'
      required: true
    }
  },
  data() {
    return {
      messages: [],
      newMessage: '',
      currentUserId: null,
      pollingTimer: null
    }
  },
  mounted() {
    this.getCurrentUserId();
    this.loadMessages();
    // 每5秒轮询一次新消息
    this.pollingTimer = setInterval(this.loadMessages, 5000);
  },
  beforeUnmount() {
    if (this.pollingTimer) {
      clearInterval(this.pollingTimer);
    }
  },
  methods: {
    getCurrentUserId() {
      // 根据用户类型获取当前用户ID
      if (this.userType === 'consumer') {
        this.currentUserId = localStorage.getItem('userId');
      } else {
        this.currentUserId = localStorage.getItem('merchantId');
      }
    },
    async loadMessages() {
      try {
        const response = await fetch(`/api/messages?orderId=${this.orderId}&senderId=${this.otherPartyId}`, {
          headers: {
            'Authorization': `Bearer ${localStorage.getItem('token')}`,
            'X-User-Id': this.currentUserId
          }
        });
        
        if (response.ok) {
          const result = await response.json();
          this.messages = result.data.records || result.data;
          
          // 标记消息为已读
          if (this.messages.length > 0) {
            this.markMessagesAsRead();
          }
          
          // 滚动到最新消息
          this.$nextTick(() => {
            const messageList = this.$refs.messageList;
            messageList.scrollTop = messageList.scrollHeight;
          });
        }
      } catch (error) {
        console.error('加载消息失败:', error);
      }
    },
    async sendMessage() {
      if (!this.newMessage.trim()) return;
      
      try {
        const messageData = {
          receiverId: this.otherPartyId,
          orderId: this.orderId,
          content: this.newMessage.trim(),
          type: 1 // 文本消息
        };
        
        const response = await fetch('/api/messages', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${localStorage.getItem('token')}`,
            'X-User-Id': this.currentUserId
          },
          body: JSON.stringify(messageData)
        });
        
        if (response.ok) {
          this.newMessage = '';
          // 重新加载消息
          await this.loadMessages();
        } else {
          console.error('发送消息失败');
        }
      } catch (error) {
        console.error('发送消息失败:', error);
      }
    },
    async markMessagesAsRead() {
      try {
        await fetch(`/api/messages/batch-read?senderId=${this.otherPartyId}`, {
          method: 'PUT',
          headers: {
            'Authorization': `Bearer ${localStorage.getItem('token')}`,
            'X-User-Id': this.currentUserId
          }
        });
      } catch (error) {
        console.error('标记消息为已读失败:', error);
      }
    },
    formatTime(time) {
      const date = new Date(time);
      return `${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`;
    },
    closeWindow() {
      this.$emit('close');
    }
  }
}
</script>

<style scoped>
.message-window {
  position: fixed;
  bottom: 20px;
  right: 20px;
  width: 400px;
  height: 500px;
  background: white;
  border: 1px solid #ddd;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
  z-index: 1000;
}

.message-header {
  padding: 15px;
  border-bottom: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.message-header h3 {
  margin: 0;
  font-size: 16px;
}

.message-list {
  flex: 1;
  padding: 15px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}

.message-item {
  max-width: 80%;
  margin-bottom: 15px;
  padding: 10px;
  border-radius: 12px;
}

.message-item.sent {
  align-self: flex-end;
  background-color: #007bff;
  color: white;
}

.message-item.received {
  align-self: flex-start;
  background-color: #f1f1f1;
  color: #333;
}

.message-content {
  word-wrap: break-word;
  margin-bottom: 5px;
}

.message-time {
  font-size: 12px;
  opacity: 0.7;
}

.message-input {
  padding: 15px;
  border-top: 1px solid #eee;
  display: flex;
}

.message-input textarea {
  flex: 1;
  resize: none;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  height: 60px;
}

.message-input button {
  margin-left: 10px;
  padding: 10px 20px;
  background-color: #007bff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.message-input button:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}
</style>
```

## 4. 使用示例

在订单详情页面中使用通讯窗口组件：

```vue
<template>
  <div class="order-detail">
    <!-- 订单详情内容 -->
    
    <!-- 通讯按钮 -->
    <button @click="openMessageWindow" v-if="showMessageButton">
      联系{{ otherPartyName }}
    </button>
    
    <!-- 通讯窗口 -->
    <MessageWindow
      v-if="showMessageWindow"
      :order-id="orderId"
      :other-party-id="otherPartyId"
      :other-party-name="otherPartyName"
      :user-type="userType"
      @close="closeMessageWindow"
    />
  </div>
</template>

<script>
import MessageWindow from './MessageWindow.vue';

export default {
  components: {
    MessageWindow
  },
  data() {
    return {
      orderId: 12345,
      otherPartyId: 67890,
      otherPartyName: '商家名称',
      userType: 'consumer', // 或 'merchant'
      showMessageWindow: false,
      showMessageButton: true
    }
  },
  methods: {
    openMessageWindow() {
      this.showMessageWindow = true;
    },
    closeMessageWindow() {
      this.showMessageWindow = false;
    }
  }
}
</script>
```

## 5. 注意事项

1. **安全性**: 确保只有订单相关的买家和卖家才能互相发送消息
2. **实时性**: 可以考虑使用WebSocket实现实时消息推送，提高用户体验
3. **消息类型**: 当前实现支持文本消息，可以扩展支持图片、文件等类型
4. **性能优化**: 对于大量消息的情况，需要考虑分页加载和缓存机制
5. **错误处理**: 需要完善错误处理机制，提供友好的用户提示

## 6. 扩展功能建议

1. **消息撤回**: 允许用户在一定时间内撤回已发送的消息
2. **消息表情**: 支持表情符号输入
3. **图片发送**: 支持图片上传和显示
4. **未读消息提醒**: 在页面顶部显示未读消息数量
5. **消息搜索**: 支持按关键字搜索历史消息