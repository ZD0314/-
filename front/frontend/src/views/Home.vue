<template>
  <div style="padding: 20px;">
    <!-- 数据卡片区域 -->
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" style="background: #409EFF; color: white;">
          <div class="stat-item">
            <div>在院老人</div>
            <div class="stat-num">{{ stats.totalSeniors }} 人</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" style="background: #67C23A; color: white;">
          <div class="stat-item">
            <div>入住率</div>
            <div class="stat-num">{{ stats.occupancyRate }} %</div>
            <div style="font-size: 12px">床位: {{ stats.activeBeds }}/{{ stats.totalBeds }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" style="background: #E6A23C; color: white;">
          <div class="stat-item">
            <div>总营收</div>
            <div class="stat-num">¥ {{ stats.totalIncome }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" style="background: #F56C6C; color: white;">
          <div class="stat-item">
            <div>空闲床位</div>
            <div class="stat-num">{{ stats.totalBeds - stats.activeBeds }} 张</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 (占位) -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card title="快捷入口">
          <el-button type="primary" @click="$router.push('/admin/Check-in')">办理入住</el-button>
          <el-button type="success" @click="$router.push('/admin/Bill')">账单管理</el-button>
          <el-button type="warning" @click="$router.push('/admin/Senior')">老人档案</el-button>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../utils/request'

const stats = ref({
  totalSeniors: 0,
  occupancyRate: 0,
  activeBeds: 0,
  totalBeds: 0,
  totalIncome: 0
})

const loadStats = () => {
  request.get('/statistics/dashboard').then(res => {
    if(res.code === 200) {
      stats.value = res.data
    }
  })
}

onMounted(() => {
  loadStats()
})
</script>

<style scoped>
.stat-item {
  text-align: center;
}
.stat-num {
  font-size: 24px;
  font-weight: bold;
  margin-top: 10px;
}
</style>