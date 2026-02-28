<template>
  <div style="padding: 10px;">
    <div style="margin: 10px 0">
      <el-button type="primary" icon="Plus" @click="handleAdd">发布新公告</el-button>
    </div>

    <el-table :data="tableData" border stripe>
      <el-table-column prop="title" label="公告标题" />
      <el-table-column prop="type" label="类型" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.type===1">通知</el-tag>
          <el-tag v-else-if="scope.row.type===2" type="warning">政策</el-tag>
          <el-tag v-else type="success">养生</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="内容摘要" show-overflow-tooltip />
      <el-table-column prop="createTime" label="发布时间" width="180" />
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="handleDelete(scope.row.noticeId)">
            <template #reference>
              <el-button size="small" type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="公告编辑" width="50%">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type">
            <el-option label="院内通知" :value="1" />
            <el-option label="政策文件" :value="2" />
            <el-option label="养生知识" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="6" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const tableData = ref([])
const dialogVisible = ref(false)
const form = reactive({})

const load = () => {
  request.get('/notice/page').then(res => tableData.value = res.data.records)
}

const handleAdd = () => {
  dialogVisible.value = true
  Object.keys(form).forEach(key => delete form[key])
  form.type = 1
}

const handleEdit = (row) => {
  Object.assign(form, row)
  dialogVisible.value = true
}

const save = () => {
  const method = form.noticeId ? 'put' : 'post'
  request[method]('/notice', form).then(res => {
    if(res.code === 200) {
      ElMessage.success('发布成功')
      dialogVisible.value = false
      load()
    }
  })
}

const handleDelete = (id) => {
  request.delete('/notice/' + id).then(res => {
    if(res.code === 200) { ElMessage.success('删除成功'); load(); }
  })
}

onMounted(() => load())
</script>