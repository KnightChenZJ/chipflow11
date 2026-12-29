<template>
  <div class="ai-widget-root">
    <!-- 悬浮聊天窗口 -->
    <Transition name="ai-pop">
      <div v-if="isOpen" class="ai-chat-panel">
        <div class="ai-chat-header">
          <div class="ai-header-title">
            <span class="ai-dot"></span>
            <div>
              <div class="ai-title-text">ChipFlow AI 助手</div>
              <div class="ai-subtitle-text">基于 DeepSeek · 仅查询脱敏业务数据</div>
            </div>
          </div>
          <button class="ai-close-btn" type="button" @click="isOpen = false" title="收起">
            <el-icon><Close /></el-icon>
          </button>
        </div>

        <div ref="messagesRef" class="ai-chat-messages">
          <div
            v-for="(msg, idx) in messages"
            :key="idx"
            class="ai-msg-row"
            :class="msg.role"
          >
            <div class="ai-msg-bubble">
              {{ msg.content }}
            </div>
          </div>

          <div v-if="loading" class="ai-msg-row assistant">
            <div class="ai-msg-bubble ai-typing">
              正在查询数据并思考...
            </div>
          </div>
        </div>

        <div class="ai-quick-prompts">
          <button
            v-for="q in quickPrompts"
            :key="q"
            type="button"
            class="ai-quick-chip"
            @click="sendMessage(q)"
          >
            {{ q }}
          </button>
        </div>

        <div class="ai-chat-input-bar">
          <el-input
            v-model="inputText"
            placeholder="输入问题，如：当前有多少故障设备？"
            clearable
            :disabled="loading"
            @keyup.enter="handleSend"
          />
          <el-button
            type="primary"
            :loading="loading"
            :disabled="!inputText.trim()"
            @click="handleSend"
          >
            发送
          </el-button>
        </div>
      </div>
    </Transition>

    <!-- 右下角常驻悬浮按钮 -->
    <button
      class="ai-fab"
      type="button"
      @click="isOpen = !isOpen"
      :title="isOpen ? '收起 AI 助手' : '打开 AI 助手'"
    >
      <el-icon :size="22">
        <ChatDotRound v-if="!isOpen" />
        <Close v-else />
      </el-icon>
      <span class="ai-fab-label">AI 助手</span>
    </button>
  </div>
</template>

<script setup>
import { computed, nextTick, ref } from 'vue'
import { ChatDotRound, Close } from '@element-plus/icons-vue'
import { chatWithAiApi } from '../api/ai'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const isOpen = ref(false)
const loading = ref(false)
const inputText = ref('')
const messagesRef = ref(null)

const quickPrompts = computed(() => {
  const roles = userStore.roleCodes
  if (roles.includes('ADMIN')) {
    return ['当前生产概览数据', '有哪些故障或维护中的设备？', '查看最近的生产工单']
  }
  if (roles.includes('ENGINEER')) {
    return ['查看最近的生产工单', '有哪些待生产的工单？']
  }
  if (roles.includes('PRODUCTION')) {
    return ['查看最近的生产批次', '有哪些进行中的生产批次？']
  }
  if (roles.includes('QUALITY')) {
    return ['如何查询芯片不良工序？']
  }
  if (roles.includes('EQUIPMENT')) {
    return ['有哪些故障或维护中的设备？', '查看所有设备运行状态']
  }
  return []
})

const welcomeText = computed(() => {
  const roles = userStore.roleCodes
  if (roles.includes('ADMIN')) {
    return '你好！我是 ChipFlow AI 助手。你可以向我询问生产概览、工单进度、批次状态、设备运行或芯片追溯等问题。'
  }
  if (roles.includes('ENGINEER')) {
    return '你好！我是 ChipFlow AI 助手（工程师专属），可以为你查询生产工单相关数据。'
  }
  if (roles.includes('PRODUCTION')) {
    return '你好！我是 ChipFlow AI 助手（生产人员专属），可以为你查询生产批次与进度相关数据。'
  }
  if (roles.includes('QUALITY')) {
    return '你好！我是 ChipFlow AI 助手（质量人员专属），可以为你查询芯片编码追溯与不良工序数据。'
  }
  if (roles.includes('EQUIPMENT')) {
    return '你好！我是 ChipFlow AI 助手（设备人员专属），可以为你查询设备台账、运行与故障状态。'
  }
  return '你好！我是 ChipFlow AI 助手。'
})

const messages = ref([
  {
    role: 'assistant',
    content: welcomeText.value
  }
])

const scrollToBottom = async () => {
  await nextTick()
  if (messagesRef.value) {
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight
  }
}

const sendMessage = async (text) => {
  const content = (text || '').trim()
  if (!content || loading.value) return

  messages.value.push({ role: 'user', content })
  inputText.value = ''
  loading.value = true
  await scrollToBottom()

  try {
    const res = await chatWithAiApi(content)
    const reply = res?.data?.reply ?? res?.reply ?? '未获取到有效回复'
    messages.value.push({ role: 'assistant', content: reply })
  } catch (err) {
    messages.value.push({
      role: 'assistant',
      content: err?.message || '请求失败，请检查后端 DeepSeek 配置。'
    })
  } finally {
    loading.value = false
    await scrollToBottom()
  }
}

const handleSend = () => {
  sendMessage(inputText.value)
}
</script>

<style scoped>
.ai-widget-root {
  position: fixed;
  right: 24px;
  bottom: 24px;
  z-index: 2000;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 12px;
}

.ai-fab {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  height: 46px;
  padding: 0 18px;
  border: none;
  border-radius: 999px;
  background: linear-gradient(135deg, #2563eb, #3b82f6);
  color: #ffffff;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 10px 24px rgba(37, 99, 235, 0.35);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.ai-fab:hover {
  transform: translateY(-2px);
  box-shadow: 0 14px 28px rgba(37, 99, 235, 0.45);
}

.ai-chat-panel {
  width: 380px;
  max-width: calc(100vw - 32px);
  height: 520px;
  max-height: calc(100vh - 110px);
  display: flex;
  flex-direction: column;
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(16px);
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 18px;
  box-shadow: 0 20px 48px rgba(15, 23, 42, 0.16);
  overflow: hidden;
}

.ai-chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  background: linear-gradient(135deg, #1d4ed8, #2563eb);
  color: #ffffff;
}

.ai-header-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.ai-dot {
  width: 9px;
  height: 9px;
  border-radius: 50%;
  background: #34d399;
  box-shadow: 0 0 0 3px rgba(52, 211, 153, 0.25);
}

.ai-title-text {
  font-size: 14px;
  font-weight: 600;
}

.ai-subtitle-text {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.8);
}

.ai-close-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border: none;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.16);
  color: #ffffff;
  cursor: pointer;
}

.ai-close-btn:hover {
  background: rgba(255, 255, 255, 0.28);
}

.ai-chat-messages {
  flex: 1;
  padding: 14px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 10px;
  background: #f8fafc;
}

.ai-msg-row {
  display: flex;
}

.ai-msg-row.user {
  justify-content: flex-end;
}

.ai-msg-row.assistant {
  justify-content: flex-start;
}

.ai-msg-bubble {
  max-width: 82%;
  padding: 10px 13px;
  border-radius: 14px;
  font-size: 13px;
  line-height: 1.55;
  white-space: pre-wrap;
  word-break: break-word;
}

.ai-msg-row.user .ai-msg-bubble {
  background: #2563eb;
  color: #ffffff;
  border-bottom-right-radius: 4px;
}

.ai-msg-row.assistant .ai-msg-bubble {
  background: #ffffff;
  color: #1e293b;
  border: 1px solid #e2e8f0;
  border-bottom-left-radius: 4px;
}

.ai-typing {
  color: #64748b !important;
  font-style: italic;
}

.ai-quick-prompts {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  padding: 8px 12px;
  background: #ffffff;
  border-top: 1px solid #f1f5f9;
}

.ai-quick-chip {
  padding: 4px 10px;
  border-radius: 999px;
  border: 1px solid #dbeafe;
  background: #eff6ff;
  color: #2563eb;
  font-size: 11px;
  cursor: pointer;
  transition: background 0.15s ease;
}

.ai-quick-chip:hover {
  background: #dbeafe;
}

.ai-chat-input-bar {
  display: flex;
  gap: 8px;
  padding: 10px 12px;
  background: #ffffff;
  border-top: 1px solid #e2e8f0;
}

.ai-pop-enter-active,
.ai-pop-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.ai-pop-enter-from,
.ai-pop-leave-to {
  opacity: 0;
  transform: translateY(12px) scale(0.96);
}
</style>
