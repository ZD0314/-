<template>
  <div style="padding: 10px;">
    <!-- 标题 -->
    <div style="margin-bottom: 10px; font-weight: bold; font-size: 16px; border-left: 4px solid #409EFF; padding-left: 10px;">
      预约申请处理
    </div>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="type" label="申请类型" width="100" align="center">
        <template #default="scope">
          <el-tag v-if="scope.row.type===1" effect="plain">参观预约</el-tag>
          <el-tag v-else type="warning" effect="plain">入住申请</el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="contactName" label="联系人" width="120" />
      <el-table-column prop="contactPhone" label="联系电话" width="130" />
      <el-table-column prop="appointDate" label="预约日期" width="120" sortable />

      <el-table-column prop="note" label="备注需求" show-overflow-tooltip />

      <el-table-column prop="status" label="状态" width="100" align="center">
        <template #default="scope">
          <el-tag v-if="scope.row.status===0" type="primary">待处理</el-tag>
          <el-tag v-else-if="scope.row.status===1" type="success">已同意</el-tag>
          <el-tag v-else type="danger">已拒绝</el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="createTime" label="提交时间" width="160" />

      <el-table-column label="操作" width="180" align="center" fixed="right">
        <template #default="scope">
          <div v-if="scope.row.status === 0">
            <el-popconfirm title="同意该申请？" @confirm="audit(scope.row, 1)">
              <template #reference>
                <el-button size="small" type="success">同意</el-button>
              </template>
            </el-popconfirm>

            <el-popconfirm title="拒绝该申请？" @confirm="audit(scope.row, 2)">
              <template #reference>
                <el-button size="small" type="danger" style="margin-left: 5px;">拒绝</el-button>
              </template>
            </el-popconfirm>
          </div>
          <span v-else style="color: #999; font-size: 12px">
            {{ scope.row.handleTime }} 已处理
          </span>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const tableData = ref([])
const loading = ref(false)

const load = () => {
  loading.value = true
  request.get('/appointment/page').then(res => {
    tableData.value = res.data.records
    loading.value = false
  })
}

const audit = (row, status) => {
  const form = { appointId: row.appointId, status: status }
  request.put('/appointment/audit', form).then(res => {
    if(res.code === 200) {
      ElMessage.success('操作成功')
      load()
    }
  })
}

onMounted(() => load())
</script>