<template>
  <div style="padding: 10px;">
    <!-- 1. 功能区 -->
    <div style="margin: 10px 0">
      <el-input v-model="search" placeholder="搜索床位号..." style="width: 200px; margin-right: 10px;" clearable @clear="load" @keyup.enter="load" />
      <el-button type="primary" icon="Search" @click="load">查询</el-button>
      <el-button type="primary" icon="Plus" @click="handleAdd">新增床位</el-button>
    </div>

    <!-- 2. 表格 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="bedId" label="ID" width="80" align="center" />

      <el-table-column prop="bedNumber" label="床位号" sortable width="150" align="center">
        <template #default="scope">
          <span style="font-weight: bold; font-size: 16px;">{{ scope.row.bedNumber }}</span>
        </template>
      </el-table-column>

      <!-- 【核心修复】显示所属房间号 -->
      <!-- 如果 map 里找不到，就显示原始 ID，方便排查 -->
      <el-table-column prop="roomId" label="所属房间" align="center">
        <template #default="scope">
          <el-tag effect="plain" type="info" size="large">
            {{ formatRoomName(scope.row.roomId) }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="status" label="状态" width="100" align="center">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 0" type="success">空闲</el-tag>
          <el-tag v-else-if="scope.row.status === 1" type="danger">占用</el-tag>
          <el-tag v-else type="info">维修</el-tag>
        </template>
      </el-table-column>

      <!-- 老人姓名显示 -->
      <el-table-column label="入住老人">
        <template #default="scope">
          <div v-if="scope.row.seniorId">
            <el-tag size="small">{{ seniorMap[scope.row.seniorId] || '未知老人' }}</el-tag>
          </div>
          <span v-else style="color: #ccc">--</span>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="180" align="center">
        <template #default="scope">
          <el-button size="small" type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="handleDelete(scope.row.bedId)">
            <template #reference>
              <el-button size="small" type="danger" link>删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div style="margin: 15px 0; display: flex; justify-content: flex-end;">
      <el-pagination
          v-model:currentPage="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="load"
          @current-change="load"
      />
    </div>

    <!-- 3. 弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.bedId ? '编辑床位' : '新增床位'" width="30%">
      <el-form :model="form" label-width="100px">

        <!-- 【核心修复】房间选择逻辑 -->
        <el-form-item label="所属房间" required>
          <el-select
              v-model="form.roomId"
              placeholder="请选择房间"
              filterable
              style="width: 100%"
              @change="onRoomChange">
            <el-option
                v-for="item in roomList"
                :key="item.roomId"
                :label="item.roomNumber"
                :value="item.roomId">
              <span style="float: left">{{ item.roomNumber }}</span>
              <span style="float: right; color: #8492a6; font-size: 13px">{{ item.floor }}楼</span>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="床位号" required>
          <el-input v-model="form.bedNumber" placeholder="例如：101-1" />
        </el-form-item>

        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">空闲</el-radio>
            <el-radio :label="1">占用</el-radio>
            <el-radio :label="2">维修</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="关联老人">
          <el-select
              v-model="form.seniorId"
              placeholder="选择老人 (可选)"
              filterable
              clearable
              style="width: 100%">
            <!-- 【修复】加了 idCard 非空判断，防止报错 -->
            <el-option
                v-for="item in seniorList"
                :key="item.seniorId"
                :label="item.name + (item.idCard ? ' (' + item.idCard.substring(14) + ')' : '')"
                :value="item.seniorId"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

// 变量
const search = ref('')
const tableData = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const form = reactive({})

// 字典数据
const roomList = ref([])
const roomMap = ref({})   // { roomId: roomNumber }
const seniorList = ref([])
const seniorMap = ref({}) // { seniorId: name }

// 1. 加载所有房间 (用于映射 ID -> 房间号)
const loadRooms = () => {
  request.get('/room/list').then(res => {
    if(res.code === 200) {
      roomList.value = res.data
      // 构建映射
      res.data.forEach(item => {
        roomMap.value[item.roomId] = item.roomNumber
      })
    }
  })
}

// 2. 加载所有老人
const loadSeniors = () => {
  request.get('/senior/list').then(res => {
    if (res.code === 200) {
      seniorList.value = res.data
      res.data.forEach(item => {
        seniorMap.value[item.seniorId] = item.name
      })
    }
  })
}

// 3. 加载表格
const load = () => {
  loading.value = true
  request.get('/bed/page', {
    params: {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      bedNumber: search.value // 传入搜索词
    }
  }).then(res => {
    tableData.value = res.data.records
    total.value = res.data.total
    loading.value = false
  })
}

// 辅助：格式化房间名显示
const formatRoomName = (roomId) => {
  if (!roomId) return '未知'
  // 尝试从 map 获取，如果没有，显示 'ID: x'
  return roomMap.value[roomId] ? roomMap.value[roomId] + '房' : `ID:${roomId}`
}

// 新增
const handleAdd = () => {
  dialogVisible.value = true
  Object.keys(form).forEach(key => delete form[key])
  form.status = 0 // 默认空闲
}

// 编辑
const handleEdit = (row) => {
  // 深拷贝
  Object.assign(form, JSON.parse(JSON.stringify(row)))
  dialogVisible.value = true
}

// 【修复逻辑】选择房间后，自动填充床位号前缀
const onRoomChange = (roomId) => {
  // 如果是新增状态，或者当前床位号为空
  if (!form.bedId && !form.bedNumber) {
    const roomNum = roomMap.value[roomId]
    if (roomNum) {
      form.bedNumber = roomNum + '-' // 自动填入 "205-"
    }
  }
}

// 保存
const save = () => {
  if(!form.roomId || !form.bedNumber) {
    return ElMessage.warning('房间和床位号必填')
  }

  // 简单联动：有老人则占用，无老人则空闲(如果是正常状态)
  if (form.seniorId) {
    form.status = 1
  }

  const method = form.bedId ? 'put' : 'post'
  request[method]('/bed', form).then(res => {
    if (res.code === 200) {
      ElMessage.success('操作成功')
      dialogVisible.value = false
      load() // 刷新列表
    }
  })
}

// 删除
const handleDelete = (id) => {
  request.delete('/bed/' + id).then(res => {
    if (res.code === 200) {
      ElMessage.success('删除成功')
      load()
    }
  })
}

onMounted(() => {
  loadRooms()
  loadSeniors()
  load()
})
</script>