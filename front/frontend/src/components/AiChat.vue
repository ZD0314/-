<template>
  <div>
    <!-- 悬浮球 -->
    <div class="ai-ball" @click="visible = true" v-if="!visible">
      <el-icon size="30" color="white"><Service /></el-icon>
      <div style="font-size: 12px; color: white;">智能助手</div>
    </div>

    <!-- 聊天窗口 (Drawer 或 Dialog) -->
    <el-dialog
        v-model="visible"
        title="养老院智能助手"
        width="400px"
        :modal="false"
        class="ai-dialog"
        :close-on-click-modal="false"
    >
      <div class="chat-box" ref="chatBoxRef">
        <div v-for="(item, index) in msgList" :key="index" :class="['msg-row', item.role === 'user' ? 'msg-right' : 'msg-left']">
          <div v-if="item.role === 'ai'" class="avatar ai-avatar">AI</div>
          <div class="msg-content">
            <!-- 简单的换行处理 -->
            <div style="white-space: pre-wrap;">{{ item.content }}</div>
          </div>
          <div v-if="item.role === 'user'" class="avatar user-avatar">我</div>
        </div>
        <div v-if="loading" class="msg-row msg-left">
          <div class="avatar ai-avatar">AI</div>
          <div class="msg-content">正在思考中...</div>
        </div>
      </div>

      <div class="input-area">
        <el-input
            v-model="inputMsg"
            placeholder="请输入您的问题，例如：老人高血压要注意什么？"
            @keyup.enter="send"
        />
        <el-button type="primary" @click="send" :disabled="loading" style="margin-left: 10px;">发送</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, nextTick, onMounted } from 'vue'
import request from '../utils/request'
import { Service } from '@element-plus/icons-vue'

const visible = ref(false)
const inputMsg = ref('')
const loading = ref(false)
const chatBoxRef = ref(null)

const msgList = reactive([
  { role: 'ai', content: '您好！我是养老院智能助手，有什么可以帮您的吗？' }
])

const scrollToBottom = () => {
  nextTick(() => {
    if (chatBoxRef.value) {
      chatBoxRef.value.scrollTop = chatBoxRef.value.scrollHeight
    }
  })
}

const send = () => {
  if (!inputMsg.value.trim()) return

  // 1. 添加用户消息
  const text = inputMsg.value
  msgList.push({ role: 'user', content: text })
  inputMsg.value = ''
  scrollToBottom()
  loading.value = true

  // 2. 调用后端
  request.post('/ai/chat', { message: text }).then(res => {
    loading.value = false
    if (res.code === 200) {
      msgList.push({ role: 'ai', content: res.data })
      scrollToBottom()
    } else {
      msgList.push({ role: 'ai', content: '抱歉，我遇到了一点问题。' })
    }
  }).catch(() => {
    loading.value = false
    msgList.push({ role: 'ai', content: '网络连接失败。' })
  })
}
</script>

<style scoped>
/* 悬浮球样式 */
.ai-ball {
  position: fixed;
  bottom: 50px;
  right: 50px;
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #409EFF, #a0cfff);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(0,0,0,0.2);
  cursor: pointer;
  z-index: 9999;
  transition: transform 0.3s;
}
.ai-ball:hover {
  transform: scale(1.1);
}

/* 聊天框样式 */
.chat-box {
  height: 400px;
  overflow-y: auto;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 10px;
}
.msg-row {
  display: flex;
  margin-bottom: 15px;
  align-items: flex-start;
}
.msg-left {
  justify-content: flex-start;
}
.msg-right {
  justify-content: flex-end;
}
.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  text-align: center;
  line-height: 36px;
  font-size: 12px;
  color: white;
  flex-shrink: 0;
}
.ai-avatar {
  background-color: #67C23A;
  margin-right: 10px;
}
.user-avatar {
  background-color: #409EFF;
  margin-left: 10px;
}
.msg-content {
  background: white;
  padding: 10px;
  border-radius: 8px;
  max-width: 70%;
  font-size: 14px;
  line-height: 1.5;
  box-shadow: 0 1px 2px rgba(0,0,0,0.1);
}
.msg-right .msg-content {
  background: #ecf5ff;
}
.input-area {
  display: flex;
}
</style>