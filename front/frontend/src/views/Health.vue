<template>
  <div style="padding: 10px;">
    <!-- 顶部操作 -->
    <div style="margin: 10px 0">
      <el-button type="primary" icon="Plus" @click="handleAdd">录入今日体征</el-button>
      <!-- 【新增】导出按钮 -->
      <el-button type="success" icon="Download" @click="handleExport">导出Excel</el-button>
    </div>
    <div style="margin: 10px 0">
      <el-button type="primary" icon="Plus" @click="handleAdd">录入今日体征</el-button>
    </div>

    <!-- 数据表格 -->
    <el-table :data="tableData" border stripe>
      <el-table-column prop="measureTime" label="测量时间" width="180" sortable />

      <el-table-column label="老人姓名" width="120">
        <template #default="scope">
          {{ seniorMap[scope.row.seniorId] || scope.row.seniorId }}
        </template>
      </el-table-column>

      <el-table-column prop="temperature" label="体温(℃)" width="100">
        <template #default="scope">
          <span :style="scope.row.temperature > 37.3 ? 'color:red;font-weight:bold' : ''">
            {{ scope.row.temperature }}
          </span>
        </template>
      </el-table-column>

      <el-table-column prop="bloodPressure" label="血压(mmHg)" width="120" />
      <el-table-column prop="heartRate" label="心率(次/分)" width="100" />
      <el-table-column prop="bloodSugar" label="血糖(mmol/L)" width="120" />

      <el-table-column label="操作">
        <template #default="scope">
          <el-button size="small" type="danger" @click="handleDelete(scope.row.dataId)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
        style="margin-top: 10px"
        v-model:currentPage="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="load"
    />

    <!-- 录入弹窗 -->
    <el-dialog v-model="dialogVisible" title="健康数据录入" width="30%">
      <el-form :model="form" label-width="100px">
        <el-form-item label="选择老人">
          <el-select v-model="form.seniorId" filterable placeholder="请选择老人" style="width: 100%">
            <el-option
                v-for="item in seniorList"
                :key="item.seniorId"
                :label="item.name"
                :value="item.seniorId" />
          </el-select>
        </el-form-item>
        <el-form-item label="体温">
          <el-input v-model="form.temperature" type="number" step="0.1"><template #append>℃</template></el-input>
        </el-form-item>
        <el-form-item label="血压">
          <el-input v-model="form.bloodPressure" placeholder="如 120/80"><template #append>mmHg</template></el-input>
        </el-form-item>
        <el-form-item label="心率">
          <el-input v-model="form.heartRate" type="number"><template #append>次/分</template></el-input>
        </el-form-item>
        <el-form-item label="血糖">
          <el-input v-model="form.bloodSugar" type="number" step="0.1"><template #append>mmol/L</template></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const tableData = ref([])
const seniorList = ref([])
const seniorMap = ref({})
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const form = reactive({})

// 加载基础数据
const initData = async () => {
  // 1. 获取所有老人，用于下拉框和名字显示
  request.get('/senior/list').then(res => {
    seniorList.value = res.data
    res.data.forEach(item => seniorMap.value[item.seniorId] = item.name)
  })
  // 2. 加载表格
  load()
}

const load = () => {
  request.get('/health/page', {
    params: { pageNum: currentPage.value, pageSize: pageSize.value }
  }).then(res => {
    tableData.value = res.data.records
    total.value = res.data.total
  })
}

const handleExport = () => {
  // 直接访问后端导出接口，浏览器会自动下载
  window.open('http://localhost:8080/api/health/export')
}

const handleAdd = () => {
  dialogVisible.value = true
  Object.keys(form).forEach(key => delete form[key])
}

const save = () => {
  if(!form.seniorId) return ElMessage.warning('请选择老人')
  request.post('/health', form).then(res => {
    if(res.code === 200) {
      ElMessage.success('录入成功')
      dialogVisible.value = false
      load()
    }
  })
}

const handleDelete = (id) => {
  request.delete('/health/' + id).then(res => {
    if(res.code === 200) { ElMessage.success('删除成功'); load(); }
  })
}

onMounted(() => initData())
</script>