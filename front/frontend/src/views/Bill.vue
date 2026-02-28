<template>
  <div style="padding: 10px;">
    <!-- 1. 功能操作区 -->
    <el-card>
      <div style="display: flex; gap: 15px; align-items: center;">
        <span style="font-weight: bold; color: #666;">账单月份：</span>
        <el-date-picker
            v-model="queryMonth"
            type="month"
            placeholder="选择月份查询/生成"
            value-format="YYYY-MM"
            @change="load"
        />

        <el-button type="primary" icon="Money" @click="handleGenerate">
          一键生成本月账单
        </el-button>

        <el-button icon="Refresh" circle @click="load"></el-button>
      </div>
    </el-card>

    <!-- 2. 数据表格 -->
    <el-table :data="tableData" border stripe style="margin-top: 10px" v-loading="loading">
      <el-table-column prop="billId" label="单号" width="80" align="center" />

      <el-table-column prop="billMonth" label="所属月份" width="120" sortable align="center">
        <template #default="scope">
          <el-tag effect="plain">{{ scope.row.billMonth }}</el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="seniorId" label="老人ID" width="100" align="center" />

      <!-- 显示明细 -->
      <el-table-column label="费用明细(元)" min-width="200">
        <template #default="scope">
          <!-- 解析 JSON 显示 -->
          <div v-for="(val, key) in JSON.parse(scope.row.detailJson || '{}')" :key="key" style="font-size: 12px; color: #666;">
            {{ key }}: <span style="color: #333; font-weight: bold;">{{ val }}</span>
          </div>
        </template>
      </el-table-column>

      <el-table-column prop="totalAmount" label="总金额" width="120" align="center">
        <template #default="scope">
          <span style="color: #f56c6c; font-weight: bold;">¥ {{ scope.row.totalAmount }}</span>
        </template>
      </el-table-column>

      <el-table-column prop="status" label="状态" width="100" align="center">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 1" type="success" effect="dark">已支付</el-tag>
          <el-tag v-else type="danger" effect="dark">未支付</el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="createTime" label="生成时间" width="160" show-overflow-tooltip />

      <el-table-column label="操作" width="180" align="center" fixed="right">
        <template #default="scope">
          <!-- 只有未支付的才能支付 -->
          <el-button
              v-if="scope.row.status === 0"
              size="small"
              type="success"
              @click="handlePay(scope.row.billId)">
            模拟支付
          </el-button>

          <!-- 已支付的不可删除 -->
          <el-popconfirm title="确定删除此错误账单？" @confirm="handleDelete(scope.row.billId)">
            <template #reference>
              <el-button
                  v-if="scope.row.status === 0"
                  size="small"
                  type="danger"
                  icon="Delete"
                  circle
              />
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 3. 分页 -->
    <div style="margin: 15px 0; display: flex; justify-content: flex-end;">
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus'
// 变量定义
const queryMonth = ref('')
const tableData = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

// 1. 加载表格数据
const load = () => {
  loading.value = true
  request.get('/bill/page', {
    params: {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      billMonth: queryMonth.value // 传入选择的月份
    }
  }).then(res => {
    tableData.value = res.data.records
    total.value = res.data.total
    loading.value = false
  })
}

// 2. 生成账单
// 2. 生成账单
const handleGenerate = () => {
  if (!queryMonth.value) {
    return ElMessage.warning('请先在左侧选择要生成的月份！')
  }

  ElMessageBox.confirm(
      `系统将自动扫描所有在院老人，计算床位费、护理费及餐费，生成【${queryMonth.value}】月的账单。确定继续吗？`,
      '系统提示',
      { confirmButtonText: '确定生成', cancelButtonText: '取消', type: 'warning' }
  ).then(() => {

    // 【修改点】使用 ElLoading 服务，效果是全屏遮罩 loading
    const loadingInstance = ElLoading.service({
      lock: true, // 锁定屏幕，防止误触
      text: '正在玩命计算费用中...',
      background: 'rgba(0, 0, 0, 0.7)',
    })

    request.post(`/bill/generate?month=${queryMonth.value}`).then(res => {
      loadingInstance.close() // 请求结束，关闭遮罩
      if (res.code === 200) {
        ElMessage.success('账单生成完毕！')
        load() // 刷新表格
      }
    }).catch(() => {
      loadingInstance.close() // 报错也要关闭遮罩
    })
  })
}

// 3. 支付
const handlePay = (id) => {
  ElMessageBox.confirm('确定将此账单标记为“已支付”吗？', '确认支付', {
    type: 'info'
  }).then(() => {
    request.put('/bill/pay/' + id).then(res => {
      if (res.code === 200) {
        ElMessage.success('支付成功')
        load()
      }
    })
  })
}

// 4. 删除
const handleDelete = (id) => {
  request.delete('/bill/' + id).then(res => {
    if (res.code === 200) {
      ElMessage.success('已删除')
      load()
    }
  })
}

onMounted(() => {
  // 默认选中当前月份
  const date = new Date()
  const month = date.getMonth() + 1
  queryMonth.value = date.getFullYear() + '-' + (month < 10 ? '0' + month : month)
  load()
})
</script>