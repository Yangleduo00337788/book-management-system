<template>
  <div class="ai-chat-container">
    <n-card title="AI智能助手" :bordered="false" style="height: calc(100vh - 120px)">
      <template #header-extra>
        <n-space>
          <n-button size="small" @click="clearChat">清空对话</n-button>
          <n-tag :type="connected ? 'success' : 'error'" size="small">
            {{ connected ? '已连接' : '未连接' }}
          </n-tag>
        </n-space>
      </template>

      <div class="chat-messages" ref="messagesRef">
        <div v-for="(msg, index) in messages" :key="index" :class="['message', msg.role]">
          <div class="message-avatar">
            <n-avatar v-if="msg.role === 'user'" :size="36" round>U</n-avatar>
            <n-avatar v-else :size="36" round :style="{ background: '#2080f0' }">AI</n-avatar>
          </div>
          <div class="message-content">
            <div class="message-text" v-html="formatMessage(msg.content)"></div>
            <div class="message-time">{{ msg.time }}</div>
          </div>
        </div>

        <div v-if="typing" class="message assistant">
          <div class="message-avatar">
            <n-avatar :size="36" round :style="{ background: '#2080f0' }">AI</n-avatar>
          </div>
          <div class="message-content">
            <div class="typing-indicator">
              <span></span><span></span><span></span>
            </div>
          </div>
        </div>
      </div>

      <div class="chat-input">
        <n-input
          v-model:value="inputMessage"
          type="textarea"
          placeholder="输入您的问题... (Enter发送，Shift+Enter换行)"
          :rows="3"
          @keydown="handleKeydown"
          :disabled="!connected"
        />
        <n-button type="primary" :loading="sending" :disabled="!connected || !inputMessage.trim()" @click="sendMessage" style="margin-top: 8px">
          发送
        </n-button>
      </div>
    </n-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useMessage } from 'naive-ui'
import { format } from 'date-fns'

const message = useMessage()
const messagesRef = ref(null)
const inputMessage = ref('')
const messages = ref([])
const connected = ref(false)
const typing = ref(false)
const sending = ref(false)
let ws = null
let sessionId = null

function formatMessage(content) {
  if (!content) return ''
  return content.replace(/\n/g, '<br>').replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
}

function scrollToBottom() {
  nextTick(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTop = messagesRef.value.scrollHeight
    }
  })
}

function connectWebSocket() {
  const token = localStorage.getItem('token')
  if (!token) return

  const wsUrl = `ws://${window.location.host}/api/ws/ai/chat?token=${token}`
  ws = new WebSocket(wsUrl)

  ws.onopen = () => {
    connected.value = true
    console.log('WebSocket连接成功')
  }

  ws.onmessage = (event) => {
    const data = JSON.parse(event.data)

    switch (data.type) {
      case 'connected':
        console.log('AI助手已就绪')
        break
      case 'typing':
        typing.value = true
        scrollToBottom()
        break
      case 'chat':
        typing.value = false
        messages.value.push({
          role: 'assistant',
          content: data.content,
          time: format(new Date(), 'yyyy-MM-dd HH:mm:ss')
        })
        scrollToBottom()
        break
      case 'error':
        typing.value = false
        message.error(data.message)
        break
    }
  }

  ws.onclose = () => {
    connected.value = false
    setTimeout(connectWebSocket, 3000)
  }

  ws.onerror = (error) => {
    console.error('WebSocket错误:', error)
    connected.value = false
  }
}

function sendMessage() {
  if (!inputMessage.value.trim() || !connected.value) return

  const userMessage = inputMessage.value.trim()
  messages.value.push({
    role: 'user',
    content: userMessage,
    time: format(new Date(), 'yyyy-MM-dd HH:mm:ss')
  })

  ws.send(JSON.stringify({
    type: 'chat',
    content: userMessage,
    sessionId: sessionId
  }))

  inputMessage.value = ''
  sending.value = true
  scrollToBottom()

  setTimeout(() => {
    sending.value = false
  }, 1000)
}

function handleKeydown(e) {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    sendMessage()
  }
}

function clearChat() {
  messages.value = []
  sessionId = null
}

onMounted(() => {
  sessionId = 'session_' + Date.now()
  connectWebSocket()

  messages.value.push({
    role: 'assistant',
    content: '你好！我是图书管理系统的AI助手，可以帮你推荐图书、回答问题。请问有什么可以帮助你的吗？',
    time: format(new Date(), 'yyyy-MM-dd HH:mm:ss')
  })
})

onUnmounted(() => {
  if (ws) {
    ws.close()
  }
})
</script>

<style scoped lang="scss">
.ai-chat-container {
  height: calc(100vh - 100px);
}

.chat-messages {
  height: calc(100vh - 320px);
  overflow-y: auto;
  padding: 16px;
  background: #f5f5f5;
  border-radius: 8px;
  margin-bottom: 16px;
}

.message {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;

  &.user {
    flex-direction: row-reverse;

    .message-content {
      align-items: flex-end;
    }

    .message-text {
      background: #2080f0;
      color: #fff;
    }
  }

  &.assistant {
    .message-text {
      background: #fff;
      color: #333;
    }
  }
}

.message-content {
  display: flex;
  flex-direction: column;
  max-width: 70%;
}

.message-text {
  padding: 12px 16px;
  border-radius: 12px;
  line-height: 1.6;
  word-break: break-word;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}

.message-time {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 12px 16px;
  background: #fff;
  border-radius: 12px;

  span {
    width: 8px;
    height: 8px;
    background: #999;
    border-radius: 50%;
    animation: typing 1.4s infinite ease-in-out;

    &:nth-child(2) {
      animation-delay: 0.2s;
    }

    &:nth-child(3) {
      animation-delay: 0.4s;
    }
  }
}

@keyframes typing {
  0%, 80%, 100% {
    transform: scale(0.6);
    opacity: 0.6;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}
</style>
