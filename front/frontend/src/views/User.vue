<template>
  <div style="padding: 10px;">
    <!-- 1. 顶部功能区 -->
    <div style="margin: 10px 0">
      <el-input v-model="search" placeholder="请输入用户名" style="width: 200px" clearable />
      <el-button type="primary" style="margin-left: 5px" @click="load">查询</el-button>
      <el-button type="primary" @click="handleAdd">新增用户</el-button>
    </div>

    <!-- 2. 表格区域 -->
    <el-table :data="tableData" border stripe style="width: 100%">
      <el-table-column prop="userId" label="ID" width="80" sortable />
      <el-table-column prop="username" label="用户名" width="180" />
      <el-table-column prop="realName" label="真实姓名" width="180" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="userType" label="角色">
        <template #default="scope">
          <el-tag v-if="scope.row.userType === 0" type="danger">管理员</el-tag>
          <el-tag v-else-if="scope.row.userType === 1" type="primary">工作人员</el-tag>
          <el-tag v-else type="success">家属/老人</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="scope">
          <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-popconfirm title="确定删除吗？" @confirm="handleDelete(scope.row.userId)">
            <template #reference>
              <el-button size="small" type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 3. 分页区域 -->
    <div style="margin: 10px 0">
      <el-pagination
          v-model:currentPage="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[5, 10, 20]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="load"
          @current-change="load"
      />
    </div>

    <!-- 4. 弹窗区域 (新增/编辑) -->
    <el-dialog v-model="dialogVisible" title="用户信息" width="30%">
      <el-form :model="form" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="form.username" :disabled="!!form.userId" />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="角色">
          <el-radio-group v-model="form.userType">
            <el-radio :label="0">管理员</el-radio>
            <el-radio :label="1">工作人员</el-radio>
            <el-radio :label="2">家属</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="save">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

// 数据定义
const search = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const tableData = ref([])
const dialogVisible = ref(false)
const form = reactive({})

// 加载数据的方法
const load = () => {
  request.get('/user/page', {
    params: {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      username: search.value
    }
  }).then(res => {
    tableData.value = res.data.records
    total.value = res.data.total
  })
}

// 新增按钮点击
const handleAdd = () => {
  dialogVisible.value = true
  // 清空表单对象
  Object.keys(form).forEach(key => delete form[key])
  form.userType = 1 // 默认选中工作人员
}

// 编辑按钮点击
const handleEdit = (row) => {
  // 深拷贝数据到 form，避免直接修改表格
  Object.assign(form, JSON.parse(JSON.stringify(row)))
  dialogVisible.value = true
}

// 保存提交
const save = () => {
  if (form.userId) {
    // 有ID，是修改
    request.put('/user', form).then(res => {
      if(res.code === 200) {
        ElMessage.success('更新成功')
        load() // 刷新表格
        dialogVisible.value = false
      }
    })
  } else {
    // 无ID，是新增
    request.post('/user', form).then(res => {
      if(res.code === 200) {
        ElMessage.success('添加成功')
        load() // 刷新表格
        dialogVisible.value = false
      }
    })
  }
}

// 删除
const handleDelete = (id) => {
  request.delete('/user/' + id).then(res => {
    if(res.code === 200) {
      ElMessage.success('删除成功')
      load()
    }
  })
}

// 页面挂载后加载数据
onMounted(() => {
  load()
})
</script>