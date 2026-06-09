<template>
  <aside class="sidebar">
    <div class="sidebar-header">
      <div class="logo">
        <span class="logo-icon">🌿</span>
        <span class="logo-text">AI 编程小助手</span>
      </div>
    </div>

    <div class="user-card">
      <div class="avatar">{{ avatarText }}</div>
      <div class="user-info">
        <input
          v-model="localNickname"
          class="nickname-input"
          placeholder="输入昵称"
          maxlength="20"
          @blur="emitUpdate"
          @keyup.enter="emitUpdate"
        />
        <span class="user-status">在线学习中</span>
      </div>
    </div>

    <div class="session-info">
      <span class="session-label">当前会话</span>
      <span class="session-id">#{{ memoryId }}</span>
    </div>

    <button class="new-chat-btn" :disabled="loading" @click="$emit('new-chat')">
      <span class="btn-icon">+</span>
      新建会话
    </button>

    <div class="sidebar-footer">
      <p>专注编程学习，随时为你解答</p>
    </div>
  </aside>
</template>

<script setup>
import { ref, computed, watch } from 'vue'

const props = defineProps({
  nickname: {
    type: String,
    default: '学员'
  },
  memoryId: {
    type: Number,
    required: true
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:nickname', 'new-chat'])

const localNickname = ref(props.nickname)

watch(() => props.nickname, (val) => {
  localNickname.value = val
})

const avatarText = computed(() => {
  const name = localNickname.value || '学员'
  return name.charAt(0).toUpperCase()
})

function emitUpdate() {
  const name = localNickname.value.trim() || '学员'
  localNickname.value = name
  emit('update:nickname', name)
}
</script>

<style scoped>
.sidebar {
  width: 240px;
  min-width: 240px;
  height: 100%;
  background: var(--bg-sidebar);
  border-right: 1px solid var(--border);
  display: flex;
  flex-direction: column;
  padding: 20px 16px;
}

.sidebar-header {
  margin-bottom: 24px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
}

.logo-icon {
  font-size: 22px;
}

.logo-text {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.3;
}

.user-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  background: var(--bg-input);
  border-radius: var(--radius);
  border: 1px solid var(--border);
  margin-bottom: 16px;
}

.avatar {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  background: var(--accent);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 600;
  flex-shrink: 0;
}

.user-info {
  flex: 1;
  min-width: 0;
}

.nickname-input {
  width: 100%;
  border: none;
  background: transparent;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
  outline: none;
  padding: 2px 0;
}

.nickname-input::placeholder {
  color: var(--text-muted);
}

.user-status {
  font-size: 12px;
  color: var(--text-muted);
}

.session-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  background: rgba(255, 255, 255, 0.5);
  border-radius: var(--radius-sm);
  margin-bottom: 16px;
  font-size: 12px;
}

.session-label {
  color: var(--text-secondary);
}

.session-id {
  color: var(--accent);
  font-weight: 500;
  font-family: monospace;
}

.new-chat-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  width: 100%;
  padding: 10px;
  background: var(--accent);
  color: #fff;
  border-radius: var(--radius-sm);
  font-size: 14px;
  font-weight: 500;
  transition: background 0.2s;
}

.new-chat-btn:hover:not(:disabled) {
  background: var(--accent-hover);
}

.new-chat-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-icon {
  font-size: 18px;
  line-height: 1;
}

.sidebar-footer {
  margin-top: auto;
  padding-top: 16px;
}

.sidebar-footer p {
  font-size: 12px;
  color: var(--text-muted);
  text-align: center;
  line-height: 1.5;
}
</style>
