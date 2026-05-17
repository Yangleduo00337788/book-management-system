<template>
  <div class="ai-chat-container">
    <div class="chat-layout">
      <!-- 侧边栏 -->
      <div class="chat-sidebar">
        <div class="sidebar-header">
          <div class="ai-logo">
            <div class="ai-logo-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <path d="M12 2a7 7 0 0 1 7 7c0 2.38-1.19 4.47-3 5.74V17a2 2 0 0 1-2 2h-4a2 2 0 0 1-2-2v-2.26C6.19 13.47 5 11.38 5 9a7 7 0 0 1 7-7z"/>
                <path d="M9 22h6"/>
                <circle cx="10" cy="9" r="1" fill="currentColor"/>
                <circle cx="14" cy="9" r="1" fill="currentColor"/>
                <path d="M10 12.5c.5.5 1.5.5 2 0s1.5 0 2 0" stroke-linecap="round"/>
              </svg>
            </div>
            <div class="ai-logo-text">
              <h3>AI 助手</h3>
              <span class="ai-status" :class="{ online: connected }">
                {{ connected ? '在线' : '离线' }}
              </span>
            </div>
          </div>
        </div>

        <div class="sidebar-actions">
          <button class="new-chat-btn" @click="clearChat">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
              <line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/>
            </svg>
            新对话
          </button>
        </div>

        <div class="sidebar-hints">
          <div class="hint-title">我可以帮你</div>
          <div class="hint-list">
            <button v-for="hint in hints" :key="hint" class="hint-item" @click="useHint(hint)">
              {{ hint }}
            </button>
          </div>
        </div>

        <div class="sidebar-footer">
          <div class="footer-text">基于 AI 大模型驱动</div>
        </div>
      </div>

      <!-- 聊天主区域 -->
      <div class="chat-main">
        <div class="chat-messages" ref="messagesRef">
          <div v-for="(msg, index) in messages" :key="index" :class="['message', msg.role]">
            <div class="message-avatar" v-if="msg.role === 'assistant'">
              <div class="avatar-ai">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <path d="M12 2a7 7 0 0 1 7 7c0 2.38-1.19 4.47-3 5.74V17a2 2 0 0 1-2 2h-4a2 2 0 0 1-2-2v-2.26C6.19 13.47 5 11.38 5 9a7 7 0 0 1 7-7z"/>
                  <circle cx="10" cy="9" r="1" fill="currentColor"/><circle cx="14" cy="9" r="1" fill="currentColor"/>
                </svg>
              </div>
            </div>
            <div class="message-body">
              <div class="message-name" v-if="msg.role === 'assistant'">AI 助手</div>
              <div class="message-name user-name" v-else>你</div>
              <div class="message-bubble" :class="msg.role">
                <div class="message-text" v-html="formatMessage(msg.content)"></div>
              </div>
              <div class="message-time">{{ msg.time }}</div>
            </div>
            <div class="message-avatar" v-if="msg.role === 'user'">
              <div class="avatar-user">U</div>
            </div>
          </div>

          <div v-if="typing" class="message assistant">
            <div class="message-avatar">
              <div class="avatar-ai">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <path d="M12 2a7 7 0 0 1 7 7c0 2.38-1.19 4.47-3 5.74V17a2 2 0 0 1-2 2h-4a2 2 0 0 1-2-2v-2.26C6.19 13.47 5 11.38 5 9a7 7 0 0 1 7-7z"/>
                  <circle cx="10" cy="9" r="1" fill="currentColor"/><circle cx="14" cy="9" r="1" fill="currentColor"/>
                </svg>
              </div>
            </div>
            <div class="message-body">
              <div class="message-name">AI 助手</div>
              <div class="message-bubble assistant">
                <div class="typing-indicator">
                  <span></span><span></span><span></span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="chat-input-area">
          <div class="input-wrapper">
            <textarea
              v-model="inputMessage"
              placeholder="输入你的问题..."
              rows="1"
              @keydown="handleKeydown"
              :disabled="!connected"
              @input="autoResize"
              ref="textareaRef"
            ></textarea>
            <button
              class="send-btn"
              :class="{ active: inputMessage.trim() && connected }"
              :disabled="!connected || !inputMessage.trim()"
              @click="sendMessage"
            >
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="22" y1="2" x2="11" y2="13"/><polygon points="22 2 15 22 11 13 2 9 22 2"/>
              </svg>
            </button>
          </div>
          <div class="input-hint">Enter 发送 / Shift+Enter 换行</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useMessage } from 'naive-ui'
import { format } from 'date-fns'

const message = useMessage()
const messagesRef = ref(null)
const textareaRef = ref(null)
const inputMessage = ref('')
const messages = ref([])
const connected = ref(false)
const typing = ref(false)
let ws = null
let sessionId = null

const hints = [
  '推荐一本好书',
  '如何借阅图书？',
  '查询借阅规则',
  '图书分类有哪些？'
]

function formatMessage(content) {
  if (!content) return ''
  return content
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/\n/g, '<br>')
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
    .replace(/`(.*?)`/g, '<code>$1</code>')
}

function scrollToBottom() {
  nextTick(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTop = messagesRef.value.scrollHeight
    }
  })
}

function autoResize() {
  const el = textareaRef.value
  if (el) {
    el.style.height = 'auto'
    el.style.height = Math.min(el.scrollHeight, 120) + 'px'
  }
}

function useHint(hint) {
  inputMessage.value = hint
  sendMessage()
}

function connectWebSocket() {
  const token = localStorage.getItem('token')
  if (!token) return

  const wsUrl = `ws://${window.location.host}/api/ws/ai/chat?token=${token}`
  ws = new WebSocket(wsUrl)

  ws.onopen = () => { connected.value = true }
  ws.onmessage = (event) => {
    const data = JSON.parse(event.data)
    switch (data.type) {
      case 'connected': break
      case 'typing': typing.value = true; scrollToBottom(); break
      case 'chat':
        typing.value = false
        messages.value.push({ role: 'assistant', content: data.content, time: format(new Date(), 'HH:mm') })
        scrollToBottom()
        break
      case 'error': typing.value = false; message.error(data.message); break
    }
  }
  ws.onclose = () => { connected.value = false; setTimeout(connectWebSocket, 3000) }
  ws.onerror = () => { connected.value = false }
}

function sendMessage() {
  if (!inputMessage.value.trim() || !connected.value) return
  const userMessage = inputMessage.value.trim()
  messages.value.push({ role: 'user', content: userMessage, time: format(new Date(), 'HH:mm') })
  ws.send(JSON.stringify({ type: 'chat', content: userMessage, sessionId }))
  inputMessage.value = ''
  nextTick(() => { if (textareaRef.value) textareaRef.value.style.height = 'auto' })
  scrollToBottom()
}

function handleKeydown(e) {
  if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); sendMessage() }
}

function clearChat() {
  messages.value = []
  sessionId = 'session_' + Date.now()
  messages.value.push({
    role: 'assistant',
    content: '你好！我是图书管理系统的AI助手，可以帮你推荐图书、回答问题。请问有什么可以帮助你的吗？',
    time: format(new Date(), 'HH:mm')
  })
}

onMounted(() => {
  sessionId = 'session_' + Date.now()
  connectWebSocket()
  messages.value.push({
    role: 'assistant',
    content: '你好！我是图书管理系统的AI助手，可以帮你推荐图书、回答问题。请问有什么可以帮助你的吗？',
    time: format(new Date(), 'HH:mm')
  })
})

onUnmounted(() => { if (ws) ws.close() })
</script>

<style scoped lang="scss">
.ai-chat-container {
  height: calc(100vh - 100px);
  background: #f0f2f5;
  border-radius: 12px;
  overflow: hidden;
}

.chat-layout {
  display: flex;
  height: 100%;
}

// 侧边栏
.chat-sidebar {
  width: 260px;
  background: linear-gradient(180deg, #1a1a2e 0%, #16213e 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.sidebar-header {
  padding: 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.ai-logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.ai-logo-icon {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;

  svg { width: 22px; height: 22px; color: #fff; }
}

.ai-logo-text {
  h3 { margin: 0; font-size: 16px; font-weight: 600; }
}

.ai-status {
  font-size: 12px;
  color: #ef4444;

  &.online { color: #22c55e; }
}

.sidebar-actions {
  padding: 16px 20px;
}

.new-chat-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 10px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 10px;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;

  &:hover { background: rgba(255, 255, 255, 0.15); }
}

.sidebar-hints {
  flex: 1;
  padding: 0 20px;
  overflow-y: auto;
}

.hint-title {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
  margin-bottom: 10px;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.hint-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.hint-item {
  display: block;
  width: 100%;
  text-align: left;
  padding: 10px 12px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    background: rgba(255, 255, 255, 0.1);
    color: #fff;
    border-color: rgba(255, 255, 255, 0.15);
  }
}

.sidebar-footer {
  padding: 16px 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.footer-text {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.3);
  text-align: center;
}

// 聊天主区域
.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.message {
  display: flex;
  gap: 12px;
  max-width: 85%;
  animation: msgIn 0.3s ease;

  &.user { margin-left: auto; flex-direction: row; }
  &.assistant { margin-right: auto; }
}

@keyframes msgIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.message-avatar {
  flex-shrink: 0;
}

.avatar-ai {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;

  svg { width: 20px; height: 20px; color: #fff; }
}

.avatar-user {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 14px;
  font-weight: 600;
}

.message-body {
  min-width: 0;
}

.message-name {
  font-size: 12px;
  color: #94a3b8;
  margin-bottom: 4px;
  font-weight: 500;

  &.user-name { text-align: right; }
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 12px;
  line-height: 1.7;
  font-size: 14px;
  word-break: break-word;

  &.assistant {
    background: #fff;
    color: #1e293b;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
    border-top-left-radius: 4px;
  }

  &.user {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
    border-top-right-radius: 4px;
  }

  :deep(code) {
    background: rgba(0, 0, 0, 0.06);
    padding: 2px 6px;
    border-radius: 4px;
    font-size: 13px;
  }

  &.user :deep(code) {
    background: rgba(255, 255, 255, 0.2);
  }
}

.message-time {
  font-size: 11px;
  color: #94a3b8;
  margin-top: 4px;

  .user & { text-align: right; }
}

// 打字指示器
.typing-indicator {
  display: flex;
  gap: 5px;
  padding: 4px 0;

  span {
    width: 8px;
    height: 8px;
    background: #a78bfa;
    border-radius: 50%;
    animation: typing 1.4s infinite ease-in-out;

    &:nth-child(2) { animation-delay: 0.2s; }
    &:nth-child(3) { animation-delay: 0.4s; }
  }
}

@keyframes typing {
  0%, 80%, 100% { transform: scale(0.6); opacity: 0.4; }
  40% { transform: scale(1); opacity: 1; }
}

// 输入区域
.chat-input-area {
  padding: 16px 24px 20px;
  background: #fff;
  border-top: 1px solid #e5e7eb;
}

.input-wrapper {
  display: flex;
  align-items: flex-end;
  gap: 10px;
  background: #f8fafc;
  border: 2px solid #e2e8f0;
  border-radius: 14px;
  padding: 8px 8px 8px 16px;
  transition: all 0.2s;

  &:focus-within {
    border-color: #a78bfa;
    box-shadow: 0 0 0 3px rgba(167, 139, 250, 0.1);
  }

  textarea {
    flex: 1;
    border: none;
    background: transparent;
    resize: none;
    font-size: 14px;
    line-height: 1.5;
    color: #1e293b;
    outline: none;
    max-height: 120px;
    padding: 6px 0;

    &::placeholder { color: #94a3b8; }
  }
}

.send-btn {
  width: 38px;
  height: 38px;
  border-radius: 10px;
  border: none;
  background: #e2e8f0;
  color: #94a3b8;
  cursor: not-allowed;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: all 0.2s;

  &.active {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
    cursor: pointer;

    &:hover { transform: scale(1.05); }
    &:active { transform: scale(0.95); }
  }

  svg { width: 18px; height: 18px; }
}

.input-hint {
  font-size: 11px;
  color: #94a3b8;
  margin-top: 6px;
  text-align: center;
}

// 滚动条
.chat-messages::-webkit-scrollbar { width: 6px; }
.chat-messages::-webkit-scrollbar-track { background: transparent; }
.chat-messages::-webkit-scrollbar-thumb { background: #d1d5db; border-radius: 3px; }
.chat-messages::-webkit-scrollbar-thumb:hover { background: #9ca3af; }
</style>
