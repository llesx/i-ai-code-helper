<template>
  <div class="app-layout">
    <ChatSidebar
      :nickname="nickname"
      :memory-id="memoryId"
      :loading="loading"
      @update:nickname="nickname = $event"
      @new-chat="startNewChat"
    />

    <main class="chat-main">
      <div ref="messagesRef" class="messages-container">
        <div v-if="messages.length === 0" class="welcome">
          <div class="welcome-icon">💡</div>
          <h2>你好，{{ nickname }}！</h2>
          <p>我是你的 AI 编程小助手，有任何编程问题都可以问我。</p>
          <div class="suggestions">
            <button
              v-for="item in suggestions"
              :key="item"
              class="suggestion-btn"
              :disabled="loading"
              @click="sendMessage(item)"
            >
              {{ item }}
            </button>
          </div>
        </div>

        <ChatMessage
          v-for="(msg, index) in messages"
          :key="index"
          :role="msg.role"
          :content="msg.content"
          :nickname="nickname"
          :streaming="msg.streaming"
        />
      </div>

      <ChatInput :disabled="loading" @send="sendMessage" />
    </main>
  </div>
</template>

<script setup>
import { ref, nextTick, onUnmounted, watch } from 'vue'
import ChatSidebar from './components/ChatSidebar.vue'
import ChatMessage from './components/ChatMessage.vue'
import ChatInput from './components/ChatInput.vue'
import { createMemoryId, chatWithStream } from './api/chat.js'

const nickname = ref(localStorage.getItem('iai_nickname') || '学员')
const memoryId = ref(createMemoryId())
const messages = ref([])
const loading = ref(false)
const messagesRef = ref(null)

let cancelStream = null

const suggestions = [
  'Java 中 ArrayList 和 LinkedList 有什么区别？',
  '什么是 RESTful API？',
  '解释一下 JavaScript 的闭包',
  'Spring Boot 如何实现依赖注入？'
]

function scrollToBottom() {
  nextTick(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTop = messagesRef.value.scrollHeight
    }
  })
}

function startNewChat() {
  if (cancelStream) {
    cancelStream()
    cancelStream = null
  }
  memoryId.value = createMemoryId()
  messages.value = []
  loading.value = false
}

function sendMessage(question) {
  const text = question.trim()
  if (!text || loading.value) return

  messages.value.push({ role: 'user', content: text })
  const assistantIndex = messages.value.length
  messages.value.push({ role: 'assistant', content: '', streaming: true })
  loading.value = true
  scrollToBottom()

  cancelStream = chatWithStream(memoryId.value, text, {
    onMessage(chunk) {
      messages.value[assistantIndex].content += chunk
      scrollToBottom()
    },
    onComplete() {
      messages.value[assistantIndex].streaming = false
      loading.value = false
      cancelStream = null
      scrollToBottom()
    },
    onError(err) {
      messages.value[assistantIndex].content =
        messages.value[assistantIndex].content || '抱歉，请求出错了，请稍后重试。'
      messages.value[assistantIndex].streaming = false
      loading.value = false
      cancelStream = null
      console.error('SSE error:', err)
    }
  })
}

onUnmounted(() => {
  if (cancelStream) {
    cancelStream()
  }
})

watch(nickname, (val) => {
  localStorage.setItem('iai_nickname', val)
})
</script>

<style scoped>
.app-layout {
  display: flex;
  height: 100%;
  overflow: hidden;
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  background: var(--bg-chat);
}

.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
}

.welcome {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  text-align: right;
  padding: 40px 0;
  max-width: 480px;
  margin-left: auto;
}

.welcome-icon {
  font-size: 40px;
  margin-bottom: 12px;
}

.welcome h2 {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.welcome p {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.6;
  margin-bottom: 20px;
}

.suggestions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  align-items: flex-end;
  width: 100%;
}

.suggestion-btn {
  padding: 10px 14px;
  background: var(--bg-input);
  border: 1px solid var(--border);
  border-radius: var(--radius-sm);
  font-size: 13px;
  color: var(--text-secondary);
  text-align: right;
  transition: all 0.2s;
  max-width: 100%;
}

.suggestion-btn:hover:not(:disabled) {
  border-color: var(--accent);
  color: var(--accent);
  background: #fff;
}

.suggestion-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
