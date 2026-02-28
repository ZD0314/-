<template>
  <div style="padding: 10px;">
    <!-- 顶部操作 -->
    <div style="margin: 10px 0">
      <el-input v-model="search" placeholder="输入姓名搜索" style="width: 200px" clearable />
      <el-button type="primary" style="margin-left: 5px" @click="load">查询</el-button>
      <el-button type="primary" icon="Plus" @click="handleAdd">新增员工</el-button>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" border stripe>
      <el-table-column prop="username" label="工号/账号" width="150" />
      <el-table-column prop="realName" label="姓名" width="150" />
      <el-table-column prop="phone" label="电话" />
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-switch v-model="scope.row.status" :active-value="1" :inactive-value="0" @change="changeStatus(scope.row)"/>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="入职时间" width="160">
        <template #default="scope">{{ scope.row.createTime?.substring(0,10) }}</template>
      </el-table-column>
      <el-table-column label="操作">
        <template #default="scope">
          <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row.userId)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 弹窗 -->
    <el-dialog v-model="dialogVisible" title="员工信息" width="30%">
      <el-form :model="form" label-width="80px">
        <el-form-item label="工号">
          <el-input v-model="form.username" :disabled="!!form.userId" placeholder="用于登录" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="密码" v-if="!form.userId">
          <el-input v-model="form.password" show-password placeholder="默认123456" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const tableData = ref([])
const search = ref('')
const dialogVisible = ref(false)
const form = reactive({})

const load = () => {
  request.get('/sys-user/staff/page', { params: { name: search.value } }).then(res => {
    tableData.value = res.data.records
  })
}

const handleAdd = () => {
  dialogVisible.value = true
  Object.keys(form).forEach(key => delete form[key])
  form.userType = 1 // 固定为工作人员
  form.password = '123456' // 默认密码
  form.status = 1
}

const handleEdit = (row) => {
  Object.assign(form, row)
  dialogVisible.value = true
}

const save = () => {
  const method = form.userId ? 'put' : 'post'
  request[method]('/sys-user', form).then(res => {
    if(res.code === 200) {
      ElMessage.success('操作成功')
      dialogVisible.value = false
      load()
    }
  })
}

const changeStatus = (row) => {
  request.put('/sys-user', row).then(res => {
    if(res.code === 200) ElMessage.success('状态已更新')
  })
}

const handleDelete = (id) => {
  request.delete('/sys-user/' + id).then(res => {
    if(res.code === 200) { ElMessage.success('删除成功'); load(); }
  })
}

onMounted(() => load())
</script>