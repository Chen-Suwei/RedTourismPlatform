<template>
  <div class="ai-chat-container">
    <!-- 悬浮按钮 -->
    <div class="chat-toggle-btn" :class="{ 'active': isOpen }" @click="toggleChat">
      <el-badge :hidden="!hasUnread || isOpen" :value="unreadCount" :max="99">
        <el-avatar :size="48" :src="aiAvatar">AI</el-avatar>
      </el-badge>
    </div>

    <!-- 对话窗口 -->
    <transition name="slide-fade">
      <div v-if="isOpen" class="chat-window">
        <!-- 窗口头部 -->
        <div class="chat-header">
          <span class="title">🤖 AI 智能助手</span>
          <div class="header-actions">
            <el-button :icon="Plus" size="small" text @click="newConversation" title="新对话" />
            <el-button :icon="Delete" size="small" text @click="clearHistory" title="清空当前对话" />
            <el-button :icon="Close" size="small" text @click="toggleChat" />
          </div>
        </div>

        <div class="chat-body">
          <!-- 左侧对话列表（常驻） -->
          <div class="chat-sidebar">
            <div class="sidebar-header">
              <span>对话历史</span>
              <el-button :icon="Plus" size="small" circle @click="newConversation" />
            </div>
            <div class="sidebar-list">
              <div
                  v-for="conv in conversations"
                  :key="conv.id"
                  class="sidebar-item"
                  :class="{ active: conv.id === currentConversationId }"
                  @click="switchConversation(conv)"
              >
                <div class="sidebar-item-title">{{ conv.title || '新对话' }}</div>
                <div class="sidebar-item-time">{{ formatTime(conv.updatedAt) }}</div>
                <el-button
                    :icon="Delete"
                    size="small"
                    text
                    class="sidebar-del"
                    @click.stop="deleteConversation(conv.id)"
                />
              </div>
              <div v-if="conversations.length === 0" class="sidebar-empty">暂无对话记录<br>点击上方 + 开始新对话</div>
            </div>
          </div>

          <!-- 右侧对话区域 -->
          <div class="chat-main">
            <div class="chat-messages" ref="messageListRef">
              <div v-if="messages.length === 0" class="empty-state">
                <el-empty description="有什么我可以帮你的吗？" />
              </div>

              <div v-for="(msg, index) in messages" :key="index" class="message-item" :class="msg.role">
                <el-avatar :size="36" :src="msg.avatar" class="message-avatar">
                  {{ msg.sender?.charAt(0) }}
                </el-avatar>
                <div class="message-content-wrapper">
                  <div class="message-sender">{{ msg.sender }}</div>
                  <div class="message-content" v-html="renderMessage(msg.content)"></div>
                </div>
              </div>

              <div v-if="isLoading" class="message-item assistant">
                <el-avatar :size="36" :src="aiAvatar" />
                <div class="message-content-wrapper">
                  <div class="message-sender">AI助手</div>
                  <div class="message-content typing">
                    <span class="dot">.</span><span class="dot">.</span><span class="dot">.</span>
                  </div>
                </div>
              </div>
            </div>

            <div class="chat-input">
              <el-input
                  v-model="inputMessage"
                  type="textarea"
                  :rows="2"
                  :disabled="isLoading"
                  placeholder="输入你的问题..."
                  @keydown.enter.prevent="sendMessage"
              />
              <div class="input-actions">
                <span class="input-tip">Enter 发送</span>
                <el-button type="primary" :loading="isLoading" :disabled="!inputMessage.trim()" @click="sendMessage">
                  发送
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, nextTick, computed, onMounted, watch, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Close, Plus, ArrowLeft } from '@element-plus/icons-vue'
import request from "@/utils/request";

const isOpen = ref(false)
const inputMessage = ref('')
const messages = ref([])
const isLoading = ref(false)
const hasUnread = ref(false)
const unreadCount = ref(0)
const messageListRef = ref(null)
const eventSource = ref(null)
const conversations = ref([])
const currentConversationId = ref(null)

// 当前用户信息
const userInfo = ref(JSON.parse(localStorage.getItem('system-user') || '{}'))
const isAdmin = computed(() => !!userInfo.value.id && userInfo.value.role === '管理员')
const currentUserId = computed(() => userInfo.value.id || 0)
const currentRole = computed(() => isAdmin.value ? 'admin' : 'user')

// 刷新用户信息（重新登录后调用）
const refreshUserInfo = () => {
  const stored = localStorage.getItem('system-user')
  if (stored) {
    const parsed = JSON.parse(stored)
    if (parsed.id !== userInfo.value.id) {
      userInfo.value = parsed
      // 用户变了，重新加载对话
      messages.value = []
      currentConversationId.value = null
      loadConversations()
    }
  }
}

const userAvatar = computed(() => userInfo.value.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png')
const aiAvatar = ref('https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png')
const userName = computed(() => userInfo.value.name || '我')

// ========== 对话列表管理 ==========

const loadConversations = async () => {
  if (!currentUserId.value) return
  try {
    const res = await request.get('/api/chat/conversations', {
      params: { userId: currentUserId.value, role: currentRole.value }
    })
    conversations.value = res.data || []
  } catch (e) {
    console.error('加载对话列表失败', e)
  }
}

const loadMessages = async (convId) => {
  if (!convId) return
  try {
    const res = await request.get(`/api/chat/conversation/${convId}/messages`)
    const data = res.data || []
    messages.value = data.map(msg => ({
      role: msg.role,
      content: msg.content,
      sender: msg.role === 'user' ? userName.value : 'AI助手',
      avatar: msg.role === 'user' ? userAvatar.value : aiAvatar.value,
      timestamp: msg.createdAt
    }))
    await nextTick()
    scrollToBottom()
  } catch (e) {
    console.error('加载消息失败', e)
  }
}

const switchConversation = async (conv) => {
  currentConversationId.value = conv.id
  await loadMessages(conv.id)
}

const newConversation = async () => {
  if (isLoading.value) return
  messages.value = []
  currentConversationId.value = null
  // 添加欢迎消息
  messages.value.push({
    role: 'assistant',
    content: '你好！我是星火之旅AI助手，有什么可以帮你的吗？',
    sender: 'AI助手',
    avatar: aiAvatar.value,
    timestamp: new Date()
  })
  await loadConversations()
}

const deleteConversation = async (id) => {
  try {
    await request.delete(`/api/chat/conversation/${id}`)
    if (currentConversationId.value === id) {
      messages.value = []
      currentConversationId.value = null
    }
    await loadConversations()
    ElMessage.success('已删除对话')
  } catch (e) {
    ElMessage.error('删除失败')
  }
}

// ========== 聊天功能 ==========

const toggleChat = () => {
  isOpen.value = !isOpen.value
  if (isOpen.value) {
    refreshUserInfo()              // 打开时刷新用户信息
    hasUnread.value = false
    unreadCount.value = 0
    loadConversations().then(() => {
      // 如果有历史对话，自动加载最近一条
      if (conversations.value.length > 0 && !currentConversationId.value) {
        switchConversation(conversations.value[0])
      }
    })
    scrollToBottom()
  }
}

const closeEventSource = () => {
  if (eventSource.value) {
    eventSource.value.close()
    eventSource.value = null
  }
}

const sendMessage = async () => {
  if (!inputMessage.value.trim() || isLoading.value) return
  const userMessage = inputMessage.value.trim()

  // 添加用户消息
  messages.value.push({
    role: 'user', content: userMessage, sender: userName.value,
    avatar: userAvatar.value, timestamp: new Date()
  })
  inputMessage.value = ''
  isLoading.value = true
  scrollToBottom()

  // 空的AI消息占位
  const aiMsgIndex = messages.value.length
  messages.value.push({
    role: 'assistant', content: '', sender: 'AI助手',
    avatar: aiAvatar.value, timestamp: new Date()
  })

  closeEventSource()
  try {
    const params = new URLSearchParams()
    params.append('message', userMessage)
    params.append('conversationId', currentConversationId.value || '0')
    params.append('userId', currentUserId.value)
    params.append('role', currentRole.value)

    const url = `/api/chat/stream?${params.toString()}`
    eventSource.value = new EventSource(url)

    let hasReceivedContent = false
    let completeTimer = setTimeout(() => {
      if (isLoading.value && !hasReceivedContent) handleError('服务器响应超时，请重试。')
    }, 5000)

    eventSource.value.addEventListener('conversationCreated', (e) => {
      currentConversationId.value = parseInt(e.data)
      loadConversations()
    })

    eventSource.value.onmessage = (event) => {
      hasReceivedContent = true
      if (completeTimer) { clearTimeout(completeTimer); completeTimer = null }
      if (aiMsgIndex !== -1 && messages.value[aiMsgIndex]) {
        messages.value[aiMsgIndex].content += event.data
        scrollToBottom()
      }
    }

    eventSource.value.onerror = () => {
      if (hasReceivedContent) {
        completeAiResponse(aiMsgIndex)
      } else {
        handleError('网络连接异常，请稍后重试。')
      }
      if (completeTimer) { clearTimeout(completeTimer); completeTimer = null }
    }
  } catch (error) {
    console.error('创建EventSource失败:', error)
    handleError('创建连接失败，请刷新页面重试。')
  }
}

const completeAiResponse = (aiMsgIndex) => {
  if (isLoading.value) {
    isLoading.value = false
    closeEventSource()
    scrollToBottom()
    // 刷新对话列表（更新标题）
    if (currentConversationId.value) loadConversations()
  }
}

const handleError = (message) => {
  if (messages.value.length > 0) {
    const lastMsg = messages.value[messages.value.length - 1]
    if (lastMsg.role === 'assistant' && !lastMsg.content) {
      lastMsg.content = message
    }
  }
  completeAiResponse()
}

const renderMessage = (content) => {
  if (!content) return ''
  // 1. 转义 HTML 特殊字符防止 XSS
  let html = content
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
  // 2. 高亮数字列表（只在行首或前面有空格时，避免破坏 URL）
  html = html.replace(/(^|\s)(\d+\.)/gm, '$1<span class="list-number">$2</span>')
  // 3. 转换 markdown 粗体/斜体/代码
  html = html.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
      .replace(/\*(.*?)\*/g, '<em>$1</em>')
      .replace(/`(.*?)`/g, '<code>$1</code>')
  // 4. 转换 [text](url) 为可点击链接
  html = html.replace(/\[([^\]]+)\]\(([^)]+)\)/g, '<a href="$2" target="_blank" class="chat-link">$1</a>')
  // 5. 转换卡片标记 [SCENIC: id, name, rating, desc, cover]（最后执行，避免后续处理破坏生成的HTML）
  html = html.replace(/\[SCENIC:\s*(\d+),\s*([^,]+),\s*([^,]+),\s*([^,]*)(?:,\s*([^\]]*))?\]/g,
      (_, id, name, rating, desc, cover) => {
        const nameTrim = name.trim()
        const ratingNum = parseFloat(rating.trim())
        const descText = desc ? desc.trim() : ''
        const coverUrl = cover ? cover.trim() : ''
        const stars = Math.round(ratingNum || 5)
        const starDisplay = '⭐'.repeat(Math.min(stars, 5))
        return `<div class="scenic-card" onclick="window.location.href='/front/scenicDetail?id=${id}'">
          ${coverUrl ? `<div class="scenic-card-img"><img src="${coverUrl}" alt="${nameTrim}" loading="lazy"></div>` : ''}
          <div class="scenic-card-body">
            <div class="scenic-card-name">${nameTrim}</div>
            <div class="scenic-card-rating">${starDisplay} <span class="rating-num">${ratingNum.toFixed(1)}</span></div>
            ${descText ? `<div class="scenic-card-desc">${descText}</div>` : ''}
            <div class="scenic-card-link">查看详情 →</div>
          </div>
        </div>`
      })
  // 6. 换行
  html = html.replace(/\n/g, '<br>')
  return html
}

const scrollToBottom = async () => {
  await nextTick()
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  }
}

const clearHistory = () => {
  ElMessageBox.confirm('确定清空当前对话吗？', '提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    if (currentConversationId.value) {
      deleteConversation(currentConversationId.value)
    }
    newConversation()
    ElMessage.success('已清空对话')
  }).catch(() => {})
}

const formatTime = (t) => {
  if (!t) return ''
  const d = new Date(t)
  return `${d.getMonth() + 1}/${d.getDate()} ${d.getHours().toString().padStart(2, '0')}:${d.getMinutes().toString().padStart(2, '0')}`
}

watch(messages, (newMessages) => {
  if (!isOpen.value && newMessages.length > 0) {
    const last = newMessages[newMessages.length - 1]
    if (last.role === 'assistant' && last.content && !isLoading.value) {
      hasUnread.value = true
      unreadCount.value++
    }
  }
}, { deep: true })

watch(isOpen, (val) => {
  if (val) { hasUnread.value = false; unreadCount.value = 0 }
})

onUnmounted(() => { closeEventSource() })

onMounted(() => {
  refreshUserInfo()
  // 如果有已登录用户，预加载对话列表
  if (currentUserId.value) {
    loadConversations()
  }
  setTimeout(() => {
    messages.value.push({
      role: 'assistant',
      content: '你好！我是星火之旅AI助手，有什么可以帮你的吗？',
      sender: 'AI助手',
      avatar: aiAvatar.value,
      timestamp: new Date()
    })
  }, 500)
})
</script>

<style scoped>
/* 样式保持不变 */
.ai-chat-container {
  position: fixed;
  bottom: 30px;
  right: 30px;
  z-index: 1000;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
}

.chat-toggle-btn {
  cursor: pointer;
  transition: transform 0.3s;
  filter: drop-shadow(0 4px 12px rgba(0, 0, 0, 0.15));
}

.chat-toggle-btn:hover {
  transform: scale(1.05);
}

.chat-toggle-btn.active {
  transform: scale(0.95);
}

.chat-window {
  position: absolute;
  bottom: 70px;
  right: 0;
  width: 700px;
  height: 600px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.2);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  animation: slideIn 0.3s ease;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.chat-header {
  padding: 16px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chat-header .title {
  font-size: 18px;
  font-weight: 600;
}

.header-actions {
  display: flex;
  gap: 4px;
}

.chat-body {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.chat-sidebar {
  width: 210px;
  border-right: 1px solid #e8e8e8;
  background: #fafafa;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: 12px;
  font-size: 14px;
  font-weight: 600;
  color: #333;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #e8e8e8;
}

.sidebar-list {
  flex: 1;
  overflow-y: auto;
  padding: 4px 0;
}

.sidebar-item {
  padding: 10px 12px;
  cursor: pointer;
  position: relative;
  border-bottom: 1px solid #f0f0f0;
  transition: background 0.2s;
}

.sidebar-item:hover { background: #f0f0f5; }
.sidebar-item.active { background: #e8e8f0; }

.sidebar-item-title {
  font-size: 13px;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  padding-right: 24px;
}

.sidebar-item-time {
  font-size: 11px;
  color: #999;
  margin-top: 2px;
}

.sidebar-del {
  position: absolute;
  right: 4px;
  top: 50%;
  transform: translateY(-50%);
  opacity: 0;
  transition: opacity 0.2s;
}

.sidebar-item:hover .sidebar-del { opacity: 1; }

.sidebar-empty {
  padding: 30px 12px;
  text-align: center;
  color: #999;
  font-size: 13px;
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.back-btn {
  color: #fff;
  margin-right: 4px;
  padding: 4px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f5f7fa;
}

.empty-state {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.message-item {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  animation: fadeIn 0.3s;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message-item.user {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
}

.message-content-wrapper {
  max-width: 70%;
}

.message-sender {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.message-item.user .message-sender {
  text-align: right;
}

.message-content {
  padding: 12px 16px;
  border-radius: 18px;
  font-size: 14px;
  line-height: 1.5;
  word-wrap: break-word;
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.message-item.user .message-content {
  background: #667eea;
  color: white;
}

.message-content :deep(.list-number) {
  font-weight: 600;
  color: #667eea;
}

.message-item.user .message-content :deep(.list-number) {
  color: #ffd700;
}

.message-content :deep(code) {
  background: #f0f0f0;
  padding: 2px 4px;
  border-radius: 4px;
  font-family: monospace;
}

.message-item.user .message-content :deep(code) {
  background: rgba(255, 255, 255, 0.2);
}

.typing {
  display: flex;
  gap: 4px;
  padding: 12px 16px;
}

.typing .dot {
  animation: typing 1.4s infinite;
  font-size: 20px;
  line-height: 1;
}

.typing .dot:nth-child(2) {
  animation-delay: 0.2s;
}

.typing .dot:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    opacity: 0.3;
    transform: translateY(0);
  }
  30% {
    opacity: 1;
    transform: translateY(-4px);
  }
}

.chat-input {
  padding: 16px;
  background: white;
  border-top: 1px solid #ebeef5;
}

.input-actions {
  margin-top: 8px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.input-tip {
  font-size: 12px;
  color: #909399;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .ai-chat-container {
    bottom: 72px;
    right: 12px;
  }

  .chat-window {
    width: calc(100vw - 24px);
    max-width: 456px;
    height: 65vh;
    max-height: 500px;
    bottom: 70px;
    right: 0;
    border-radius: 16px;
  }

  .chat-toggle-btn .el-avatar {
    width: 44px !important;
    height: 44px !important;
  }

  .chat-messages {
    padding: 14px;
  }

  .message-content-wrapper {
    max-width: 80%;
  }

  .message-content {
    padding: 10px 14px;
    font-size: 13px;
  }

  .chat-input {
    padding: 12px;
  }

  .chat-header {
    padding: 12px 16px;
  }

  .chat-header .title {
    font-size: 16px;
  }
}

/* 滚动条样式 */
.chat-messages::-webkit-scrollbar {
  width: 4px;
}

.chat-messages::-webkit-scrollbar-track {
  background: #f1f1f1;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 4px;
}

.chat-messages::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style>

<!-- 非 scoped 样式：用于 v-html 渲染的卡片和链接，避免 scoped 属性不匹配 -->
<style>
/* 景点推荐卡片样式 — 非 scoped 以支持 v-html 渲染 */
.scenic-card {
  display: flex;
  gap: 10px;
  background: #fff;
  border: 1px solid #f0d0d0;
  border-radius: 8px;
  padding: 0;
  margin: 6px 0;
  cursor: pointer;
  transition: all 0.2s ease;
  overflow: hidden;
}
.scenic-card:hover {
  border-color: #C62F2F;
  box-shadow: 0 1px 8px rgba(198, 47, 47, 0.12);
}
.scenic-card-img {
  width: 100px;
  min-width: 100px;
  min-height: 80px;
  overflow: hidden;
  background: #f5f5f5;
}
.scenic-card-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}
.scenic-card-body {
  flex: 1;
  padding: 8px 10px 8px 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  min-width: 0;
}
.scenic-card-name {
  font-size: 13px;
  font-weight: 600;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.4;
}
.scenic-card-rating {
  font-size: 12px;
  color: #e6a23c;
  line-height: 1.5;
  margin-top: 1px;
}
.rating-num {
  font-size: 11px;
  color: #999;
  margin-left: 2px;
}
.scenic-card-desc {
  font-size: 11px;
  color: #999;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.4;
  margin-top: 1px;
}
.scenic-card-link {
  font-size: 11px;
  color: #C62F2F;
  font-weight: 500;
  margin-top: 2px;
  line-height: 1.3;
}
/* 消息中的链接样式 */
.chat-link {
  color: #409eff;
  text-decoration: none;
  font-weight: 500;
}
.chat-link:hover {
  text-decoration: underline;
  color: #C62F2F;
}
</style>