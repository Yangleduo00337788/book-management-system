<template>
  <div class="ai-assistant">
    <!-- Floating Character Button -->
    <div class="ai-fab" :class="{ active: chatVisible }" @click="toggleChat">
      <span v-if="!chatVisible" class="fab-icon">
        <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
          <path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
          <circle cx="12" cy="7" r="4" stroke="currentColor" stroke-width="2"/>
        </svg>
      </span>
      <span v-else class="fab-icon">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
          <path d="M18 6L6 18M6 6l12 12" stroke="currentColor" stroke-width="2.5" stroke-linecap="round"/>
        </svg>
      </span>
    </div>

    <!-- Chat Panel - use v-show to keep DOM alive -->
    <div v-show="chatVisible" class="ai-panel">
      <div class="panel-header">
        <div class="header-info">
          <div class="header-dot" :class="{ online: connected }"></div>
          <span class="header-title">AI 智能客服</span>
        </div>
        <button class="header-btn" @click.stop="clearChat" title="清空">清空</button>
      </div>

      <div class="panel-body" ref="messagesRef">
        <div v-for="(msg, i) in messages" :key="i" :class="['msg', msg.role]">
          <div class="msg-bubble" v-html="fmt(msg.content)"></div>
          <div class="msg-time">{{ msg.time }}</div>
        </div>
        <div v-if="typing" class="msg assistant">
          <div class="msg-bubble typing-dots">
            <span></span><span></span><span></span>
          </div>
        </div>
      </div>

      <div class="panel-footer">
        <input
          ref="inputEl"
          class="msg-input"
          type="text"
          v-model="inputMsg"
          :placeholder="connected ? '输入你的问题...' : '连接中...'"
          :disabled="!connected"
          @keydown.enter.prevent="send"
        />
        <button
          class="msg-send"
          :disabled="!inputMsg.trim() || !connected || sending"
          @click="send"
        >
          {{ sending ? '...' : '发送' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { format } from 'date-fns'

const messagesRef = ref(null)
const inputEl = ref(null)
const inputMsg = ref('')
const messages = ref([])
const connected = ref(false)
const typing = ref(false)
const sending = ref(false)
const chatVisible = ref(false)
let ws = null
let sid = null

function toggleChat() {
  chatVisible.value = !chatVisible.value
  if (chatVisible.value) {
    nextTick(() => inputEl.value?.focus())
  }
}

function fmt(c) {
  if (!c) return ''
  return c.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
    .replace(/\n/g, '<br>').replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
}

function scroll() {
  nextTick(() => { if (messagesRef.value) messagesRef.value.scrollTop = messagesRef.value.scrollHeight })
}

function clearChat() {
  messages.value = [{ role: 'assistant', content: '已清空，有什么可以帮你的？', time: ts() }]
  sid = 's_' + Date.now()
}

function ts() { return format(new Date(), 'yyyy-MM-dd HH:mm:ss') }

function connect() {
  const token = localStorage.getItem('token')
  if (!token) return
  const url = `ws://${window.location.host}/api/ws/ai/chat?token=${token}`
  ws = new WebSocket(url)
  ws.onopen = () => { connected.value = true }
  ws.onmessage = (e) => {
    const d = JSON.parse(e.data)
    if (d.type === 'connected') connected.value = true
    else if (d.type === 'typing') { typing.value = true; scroll() }
    else if (d.type === 'chat') {
      typing.value = false; sending.value = false
      messages.value.push({ role: 'assistant', content: d.content, time: ts() })
      scroll()
    } else if (d.type === 'error') {
      typing.value = false; sending.value = false
      messages.value.push({ role: 'assistant', content: '错误: ' + d.message, time: ts() })
    }
  }
  ws.onclose = () => { connected.value = false; setTimeout(connect, 3000) }
  ws.onerror = () => { connected.value = false }
}

function send() {
  if (!inputMsg.value.trim() || !connected.value || sending.value) return
  const txt = inputMsg.value.trim()
  messages.value.push({ role: 'user', content: txt, time: ts() })
  ws.send(JSON.stringify({ type: 'chat', content: txt, sessionId: sid }))
  inputMsg.value = ''
  sending.value = true
  scroll()
}

onMounted(() => {
  sid = 's_' + Date.now()
  connect()
  messages.value.push({ role: 'assistant', content: '你好！我是AI智能客服，可以帮你推荐图书、查询借阅。请问有什么需要帮助的？', time: ts() })
})

onUnmounted(() => { if (ws) ws.close() })
</script>

<style scoped>
.ai-assistant {
  position: fixed;
  bottom: 24px;
  right: 24px;
  z-index: 9999;
}

/* FAB */
.ai-fab {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 20px rgba(99, 102, 241, 0.4);
  transition: all 0.3s;
  position: relative;
}

.ai-fab:hover { transform: scale(1.08); }

.ai-fab.active {
  background: #64748b;
  border-radius: 14px;
  width: 40px;
  height: 40px;
}

.fab-icon { display: flex; align-items: center; justify-content: center; }

/* Panel */
.ai-panel {
  position: absolute;
  bottom: 62px;
  right: 0;
  width: 360px;
  height: 500px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 8px 40px rgba(0,0,0,0.12);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid #e5e7eb;
}

/* Header */
.panel-header {
  padding: 12px 16px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-shrink: 0;
}

.header-info { display: flex; align-items: center; gap: 8px; }

.header-dot {
  width: 8px; height: 8px; border-radius: 50%;
  background: #f87171;
}
.header-dot.online {
  background: #4ade80;
  box-shadow: 0 0 6px rgba(74, 222, 128, 0.5);
}

.header-title { font-size: 14px; font-weight: 600; }

.header-btn {
  background: rgba(255,255,255,0.2);
  border: none; color: #fff; font-size: 12px;
  padding: 4px 10px; border-radius: 6px; cursor: pointer;
}
.header-btn:hover { background: rgba(255,255,255,0.3); }

/* Messages */
.panel-body {
  flex: 1; overflow-y: auto; padding: 12px;
  display: flex; flex-direction: column; gap: 10px;
  background: #f9fafb;
}

.msg { max-width: 80%; }
.msg.user { align-self: flex-end; text-align: right; }
.msg.assistant { align-self: flex-start; }

.msg-bubble {
  padding: 9px 12px; border-radius: 12px;
  font-size: 13.5px; line-height: 1.6; word-break: break-word;
}

.msg.user .msg-bubble {
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: #fff; border-bottom-right-radius: 4px;
}

.msg.assistant .msg-bubble {
  background: #fff; color: #1e293b;
  border: 1px solid #e5e7eb; border-bottom-left-radius: 4px;
}

.msg-time { font-size: 11px; color: #9ca3af; margin-top: 2px; }
.msg.user .msg-time { text-align: right; }

/* Typing */
.typing-dots { display: flex; gap: 4px; padding: 10px 16px !important; }
.typing-dots span {
  width: 6px; height: 6px; background: #9ca3af; border-radius: 50%;
  animation: bounce 1.4s ease-in-out infinite;
}
.typing-dots span:nth-child(2) { animation-delay: 0.15s; }
.typing-dots span:nth-child(3) { animation-delay: 0.3s; }

@keyframes bounce {
  0%, 60%, 100% { transform: translateY(0); }
  30% { transform: translateY(-5px); }
}

/* Footer */
.panel-footer {
  padding: 10px 12px; display: flex; gap: 8px;
  border-top: 1px solid #e5e7eb; background: #fff; flex-shrink: 0;
}

.msg-input {
  flex: 1; height: 36px; border: 1.5px solid #e5e7eb;
  border-radius: 8px; padding: 0 10px; font-size: 13px;
  font-family: inherit; outline: none; background: #f9fafb;
  transition: border-color 0.2s;
}
.msg-input:focus { border-color: #6366f1; background: #fff; }
.msg-input:disabled { opacity: 0.5; cursor: not-allowed; }

.msg-send {
  height: 36px; padding: 0 14px; border: none;
  border-radius: 8px; background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: #fff; font-size: 13px; cursor: pointer;
  transition: opacity 0.2s; flex-shrink: 0;
}
.msg-send:disabled { opacity: 0.4; cursor: not-allowed; }
.msg-send:hover:not(:disabled) { opacity: 0.9; }

/* Scrollbar */
.panel-body::-webkit-scrollbar { width: 4px; }
.panel-body::-webkit-scrollbar-track { background: transparent; }
.panel-body::-webkit-scrollbar-thumb { background: #d1d5db; border-radius: 4px; }
</style>
