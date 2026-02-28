<template>
  <div style="padding: 10px;">
    <div style="margin-bottom: 10px; font-weight: bold; font-size: 16px; border-left: 4px solid #E6A23C; padding-left: 10px;">
      家属留言反馈
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="type" label="类型" width="80" align="center">
        <template #default="scope">
          <el-tag v-if="scope.row.type===1" type="primary">建议</el-tag>
          <el-tag v-else-if="scope.row.type===2" type="danger">投诉</el-tag>
          <el-tag v-else type="warning">报修</el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="title" label="标题" width="180" show-overflow-tooltip />
      <el-table-column prop="content" label="内容" show-overflow-tooltip />
      <el-table-column prop="createTime" label="留言时间" width="160" sortable />

      <!-- 回复内容显示 -->
      <el-table-column label="回复情况">
        <template #default="scope">
          <div v-if="scope.row.replyContent">
            <div style="color: #67C23A; font-size: 13px;">[已回复] {{ scope.row.replyTime }}</div>
            <div style="color: #666;">{{ scope.row.replyContent }}</div>
          </div>
          <div v-else style="color: #F56C6C;">待回复</div>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="100" align="center">
        <template #default="scope">
          <el-button
              v-if="!scope.row.replyContent"
              size="small"
              type="primary"
              @click="openReply(scope.row)">
            回复
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 回复弹窗 -->
    <el-dialog v-model="dialogVisible" title="回复留言" width="30%">
      <div style="margin-bottom: 10px; color: #666;">
        <strong>家属留言：</strong> {{ currentMsg.content }}
      </div>
      <el-input
          v-model="replyContent"
          :rows="4"
          type="textarea"
          placeholder="请输入回复内容..."
      />
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReply">确定回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const tableData = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const currentMsg = ref({})
const replyContent = ref('')

const load = () => {
  loading.value = true
  request.get('/message/page').then(res => {
    tableData.value = res.data.records
    loading.value = false
  })
}

const openReply = (row) => {
  currentMsg.value = row
  replyContent.value = '' // 清空
  dialogVisible.value = true
}

const submitReply = () => {
  if (!replyContent.value) return ElMessage.warning('请输入回复内容')

  request.put('/message/reply', {
    messageId: currentMsg.value.messageId,
    replyContent: replyContent.value
  }).then(res => {
    if(res.code === 200) {
      ElMessage.success('回复成功')
      dialogVisible.value = false
      load()
    }
  })
}

onMounted(() => load())
</script>