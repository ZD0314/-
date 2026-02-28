<template>
  <div style="padding: 10px;">
    <!-- 1. 功能操作区 -->
    <div style="margin: 10px 0">
      <el-input v-model="search" placeholder="输入房间号搜索" style="width: 200px" clearable />
      <el-button type="primary" style="margin-left: 5px" icon="Search" @click="load">查询</el-button>
      <el-button type="primary" icon="Plus" @click="handleAdd">新增房间</el-button>
    </div>

    <!-- 2. 表格区域 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="roomId" label="ID" width="80" align="center" sortable />

      <el-table-column prop="roomNumber" label="房间号" width="120" align="center">
        <template #default="scope">
          <span style="font-weight: bold; font-size: 16px;">{{ scope.row.roomNumber }}</span>
        </template>
      </el-table-column>

      <!-- 【重点】显示房间类型名称，而不是 ID -->
      <el-table-column prop="typeId" label="房间类型">
        <template #default="scope">
          <el-tag effect="plain">{{ typeMap[scope.row.typeId] || '未知类型' }}</el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="floor" label="楼层" width="100" align="center">
        <template #default="scope">{{ scope.row.floor }}层</template>
      </el-table-column>

      <el-table-column prop="status" label="状态" width="100" align="center">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 1" type="success">正常</el-tag>
          <el-tag v-else type="warning">维修中</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="180" align="center">
        <template #default="scope">
          <el-button size="small" type="primary" icon="Edit" @click="handleEdit(scope.row)">编辑</el-button>
          <el-popconfirm title="确定删除该房间？" @confirm="handleDelete(scope.row.roomId)">
            <template #reference>
              <el-button size="small" type="danger" icon="Delete">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div style="margin: 10px 0; text-align: right;">
      <el-pagination
          v-model:currentPage="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="load"
      />
    </div>

    <!-- 3. 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.roomId ? '编辑房间' : '新增房间'" width="30%">
      <el-form :model="form" label-width="100px">
        <el-form-item label="房间号" required>
          <el-input v-model="form.roomNumber" placeholder="例如：101" />
        </el-form-item>

        <!-- 【重点】房间类型下拉框 -->
        <el-form-item label="房间类型" required>
          <el-select v-model="form.typeId" placeholder="请选择类型" style="width: 100%">
            <el-option
                v-for="item in typeList"
                :key="item.typeId"
                :label="item.typeName + ' (¥' + item.price + ')'"
                :value="item.typeId" />
          </el-select>
        </el-form-item>

        <el-form-item label="所在楼层">
          <el-input v-model="form.floor" type="number" />
        </el-form-item>

        <el-form-item label="房间状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">维修中</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">确定保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

// 变量定义
const search = ref('')
const tableData = ref([])
const typeList = ref([]) // 存储所有的房间类型
const typeMap = ref({})  // 存储 ID -> Name 的映射
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const form = reactive({})

// 1. 加载基础数据 (类型 + 房间)
const initData = async () => {
  loading.value = true

  // 先加载类型，为了显示名称
  await request.get('/roomType/list').then(res => {
    typeList.value = res.data
    // 构建映射字典 {1: '单人间', 2: '双人间'}
    if (res.data) {
      res.data.forEach(item => {
        typeMap.value[item.typeId] = item.typeName
      })
    }
  })

  // 再加载房间列表
  load()
}

const load = () => {
  request.get('/room/page', {
    params: {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      roomNumber: search.value
    }
  }).then(res => {
    tableData.value = res.data.records
    total.value = res.data.total
    loading.value = false
  })
}

// 新增
const handleAdd = () => {
  dialogVisible.value = true
  Object.keys(form).forEach(key => delete form[key])
  form.status = 1 // 默认正常
}

// 编辑
const handleEdit = (row) => {
  Object.assign(form, row)
  dialogVisible.value = true
}

// 保存
const save = () => {
  if (!form.roomNumber || !form.typeId) {
    return ElMessage.warning('请填写房间号和类型')
  }

  const method = form.roomId ? 'put' : 'post'
  request[method]('/room', form).then(res => {
    if (res.code === 200) {
      ElMessage.success('保存成功')
      dialogVisible.value = false
      load()
    }
  })
}

// 删除
const handleDelete = (id) => {
  request.delete('/room/' + id).then(res => {
    if (res.code === 200) {
      ElMessage.success('删除成功')
      load()
    }
  })
}

onMounted(() => initData())
</script>