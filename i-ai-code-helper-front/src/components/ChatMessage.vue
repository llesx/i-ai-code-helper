<template>
  <div class="message-row" :class="role">
    <div class="message-bubble">
      <div class="message-header">
        <span class="role-label">{{ roleLabel }}</span>
        <span v-if="streaming" class="typing-indicator">
          <span></span><span></span><span></span>
        </span>
      </div>
      <div class="message-content">{{ content }}<span v-if="streaming" class="cursor">|</span></div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  role: {
    type: String,
    required: true,
    validator: (v) => ['user', 'assistant'].includes(v)
  },
  content: {
    type: String,
    default: ''
  },
  nickname: {
    type: String,
    default: '学员'
  },
  streaming: {
    type: Boolean,
    default: false
  }
})

const roleLabel = computed(() => {
  return props.role === 'user' ? props.nickname : 'AI 助手'
})
</script>

<style scoped>
.message-row {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 16px;
}

.message-bubble {
  max-width: 75%;
  min-width: 120px;
  padding: 12px 16px;
  border-radius: var(--radius);
  box-shadow: 0 1px 3px var(--shadow);
}

.message-row.user .message-bubble {
  background: var(--user-bubble);
  border: 1px solid #b5cdb9;
}

.message-row.assistant .message-bubble {
  background: var(--ai-bubble);
  border: 1px solid var(--border);
}

.message-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.role-label {
  font-size: 12px;
  font-weight: 600;
  color: var(--text-secondary);
}

.message-content {
  font-size: 14px;
  line-height: 1.7;
  color: var(--text-primary);
  white-space: pre-wrap;
  word-break: break-word;
}

.cursor {
  display: inline-block;
  color: var(--accent);
  animation: blink 1s step-end infinite;
  margin-left: 1px;
}

@keyframes blink {
  50% {
    opacity: 0;
  }
}

.typing-indicator {
  display: inline-flex;
  gap: 3px;
  align-items: center;
}

.typing-indicator span {
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: var(--accent);
  animation: bounce 1.4s ease-in-out infinite;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes bounce {
  0%,
  80%,
  100% {
    transform: scale(0.6);
    opacity: 0.4;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}
</style>
