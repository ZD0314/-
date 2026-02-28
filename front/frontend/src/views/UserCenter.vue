<template>
  <div class="user-center-container">
    <!-- 1. 顶部复用 Portal 的头部 (简化版) -->
    <div class="uc-header">
      <div class="logo" @click="$router.push('/portal')" style="cursor: pointer;">
        <el-icon><Back /></el-icon>
        <span style="margin-left: 10px; font-weight: bold;">返回首页</span>
      </div>
      <div class="title">个人服务中心</div>
      <div class="user-info">{{ user.realName }}</div>
    </div>

    <!-- 2. 主体内容：左侧导航 + 右侧内容 -->
    <div class="uc-main">
      <el-tabs tab-position="left" style="height: 100%;" class="custom-tabs" v-model="activeTab">

        <!-- === 模块1: 我的老人 & 充值 === -->
        <el-tab-pane label="我的老人 & 充值" name="senior">

          <div class="pane-content">
            <el-alert title="温馨提示：请及时关注账户余额，以免影响扣费。" type="info" show-icon style="margin-bottom: 20px;"/>



            <div v-if="mySenior.seniorId">
              <el-descriptions title="老人基本档案" border :column="2">
                <el-descriptions-item label="姓名">{{ mySenior.name }}</el-descriptions-item>
                <el-descriptions-item label="当前状态">
                  <el-tag v-if="mySenior.status===1" type="success">在院</el-tag>
                  <el-tag v-else-if="mySenior.status===3" type="warning">外出</el-tag>
                  <el-tag v-else>其他</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="房间监控">
                  <div style="width: 400px; height: 300px; background: #000; border-radius: 8px; overflow: hidden;">

                    <!-- 【修改点】添加 v-if="monitorUrl" -->
                    <MonitorPlayer v-if="monitorUrl" :url="monitorUrl" />

                    <!-- 当没有地址时显示加载中或暂无信号 -->
                    <div v-else style="color: #fff; display: flex; align-items: center; justify-content: center; height: 100%;">
                      <span v-if="!mySenior.seniorId">未查询到老人信息</span>
                      <span v-else>正在连接监控信号...</span>
                    </div>

                  </div>
                </el-descriptions-item>
                <el-descriptions-item label="护理等级">{{ mySenior.careLevel }}</el-descriptions-item>
                <el-descriptions-item label="入住日期">{{ mySenior.checkinDate }}</el-descriptions-item>
                <el-descriptions-item label="账户余额">
                  <span style="color: #F56C6C; font-size: 20px; font-weight: bold;">¥ {{ mySenior.accountBalance }}</span>
                  <el-button type="primary" size="small" style="margin-left: 15px;" @click="rechargeDialog=true">立即充值</el-button>
                </el-descriptions-item>
              </el-descriptions>
            </div>
            <el-empty v-else description="您当前未绑定任何老人，请联系管理员关联档案" />
          </div>
        </el-tab-pane>

        <!-- === 模块2: 健康数据 (图表) === -->
        <el-tab-pane label="健康数据监控" name="health">
          <div class="pane-content">
            <h3>近期体征趋势</h3>
            <div id="healthChart" style="width: 100%; height: 400px;"></div>
            <div style="margin-top: 20px;">
              <el-table :data="healthList" border height="300">
                <el-table-column prop="measureTime" label="测量时间" width="180" />
                <el-table-column prop="temperature" label="体温" />
                <el-table-column prop="bloodPressure" label="血压" />
                <el-table-column prop="bloodSugar" label="血糖" />
              </el-table>
            </div>
          </div>
        </el-tab-pane>

        <!-- === 模块3: 缴费管理 === -->
        <el-tab-pane label="账单与缴费" name="bill">
          <div class="pane-content">
            <el-table :data="billList" border stripe>
              <el-table-column prop="billMonth" label="月份" width="100" />
              <el-table-column prop="totalAmount" label="金额">
                <template #default="scope">¥ {{ scope.row.totalAmount }}</template>
              </el-table-column>
              <el-table-column label="明细" show-overflow-tooltip>
                <template #default="scope">{{ scope.row.detailJson }}</template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag v-if="scope.row.status===1" type="success">已支付</el-tag>
                  <el-tag v-else type="danger">待支付</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="120">
                <template #default="scope">
                  <el-button v-if="scope.row.status===0" type="primary" size="small" @click="payBill(scope.row.billId)">去支付</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <!-- === 模块4: 请假申请 === -->
        <el-tab-pane label="外出请假" name="leave">
          <div class="pane-content">
            <div style="margin-bottom: 10px;">
              <el-button type="primary" @click="leaveDialog=true">提交新申请</el-button>
            </div>
            <el-table :data="leaveList" border>
              <el-table-column prop="createTime" label="申请时间" width="160" />
              <el-table-column prop="startTime" label="开始时间" width="160" />
              <el-table-column prop="endTime" label="预计返回" width="160" />
              <el-table-column prop="reason" label="原因" />
              <el-table-column prop="status" label="审批状态" width="100">
                <template #default="scope">
                  <el-tag v-if="scope.row.status===0" type="info">审核中</el-tag>
                  <el-tag v-else-if="scope.row.status===1" type="success">已通过</el-tag>
                  <el-tag v-else type="danger">已拒绝</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <!-- === 模块5: 留言反馈 === -->
        <el-tab-pane label="留言反馈" name="feedback">
          <div class="pane-content">
            <!-- 复用性考虑：这里其实可以把之前 admin/Feedback.vue 的逻辑搬过来，
                 但为了简单，这里建议直接跳到独立的反馈页，或者就在这里简单写个列表
                 这里演示：直接嵌入简单的留言列表 -->
            <el-button type="warning" @click="msgDialog=true">我要留言</el-button>
            <el-timeline style="margin-top: 20px;">
              <el-timeline-item v-for="msg in msgList" :key="msg.messageId" :timestamp="msg.createTime" placement="top">
                <el-card>
                  <h4>{{ msg.title }} <el-tag size="small">{{ msg.type===1?'建议':'投诉' }}</el-tag></h4>
                  <p>{{ msg.content }}</p>
                  <div v-if="msg.replyContent" style="background: #f0f9eb; padding: 10px; margin-top: 10px; border-radius: 4px;">
                    <span style="color: #67C23A; font-weight: bold;">回复：</span> {{ msg.replyContent }}
                    <br><small style="color: #999;">{{ msg.replyTime }}</small>
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </div>
        </el-tab-pane>

        <!-- === 模块6: 个人资料 (直接复用组件或者简单写写) === -->
        <el-tab-pane label="账号安全" name="profile">
          <div class="pane-content">
            <el-alert title="请前往管理员后台或联系工作人员修改重要信息" type="warning" :closable="false" />
            <div style="margin-top: 20px;">
              <p>账号：{{ user.username }}</p>
              <p>姓名：{{ user.realName }}</p>
              <p>电话：{{ user.phone }}</p>
              <el-button @click="$router.push('/login')">退出登录</el-button>
            </div>
          </div>
        </el-tab-pane>

      </el-tabs>
    </div>

    <!-- 弹窗：充值 -->
    <el-dialog v-model="rechargeDialog" title="账户充值" width="30%">
      <el-input v-model="rechargeAmount" type="number" placeholder="请输入金额">
        <template #append>元</template>
      </el-input>
      <template #footer>
        <el-button type="primary" @click="handleRecharge">确认支付</el-button>
      </template>
    </el-dialog>

    <!-- 弹窗：请假 -->
    <el-dialog v-model="leaveDialog" title="请假申请" width="40%">
      <el-form :model="leaveForm" label-width="80px">
        <el-form-item label="起止时间">
          <el-date-picker
              v-model="leaveTimeRange"
              type="datetimerange"
              range-separator="To"
              start-placeholder="开始时间"
              end-placeholder="返回时间"
              value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="请假原因">
          <el-input v-model="leaveForm.reason" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitLeave">提交申请</el-button>
      </template>
    </el-dialog>

    <!-- 弹窗：留言 -->
    <el-dialog v-model="msgDialog" title="新建留言" width="40%">
      <el-form :model="msgForm" label-width="80px">
        <el-form-item label="类型">
          <el-radio-group v-model="msgForm.type">
            <el-radio :label="1">建议</el-radio>
            <el-radio :label="2">投诉</el-radio>
            <el-radio :label="3">报修</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="msgForm.title" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="msgForm.content" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitMsg">提交</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, watch } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import MonitorPlayer from '../components/MonitorPlayer.vue'

const user = JSON.parse(localStorage.getItem('user') || '{}')
const activeTab = ref('senior')
const mySenior = ref({}) // 我的老人信息

// 列表数据
const healthList = ref([])
const billList = ref([])
const leaveList = ref([])
const msgList = ref([])
const monitorUrl = ref('')

// 弹窗控制
const rechargeDialog = ref(false)
const rechargeAmount = ref('')
const leaveDialog = ref(false)
const leaveTimeRange = ref([])
const leaveForm = reactive({})
const msgDialog = ref(false)
const msgForm = reactive({ type: 1 })

// 初始化
const init = async () => {
  // 1. 获取关联老人
  const res = await request.get('/senior/my?userId=' + user.userId)
  if(res.code === 200) {
    mySenior.value = res.data
    // 拿到老人ID后，并行加载其他数据
    loadMonitorUrl(mySenior.value.seniorId)
    loadHealth()
    loadBills()
    loadLeaves()
  } else {
    ElMessage.error(res.msg)
  }
  // 加载留言 (留言是跟userId走的，不需要老人ID)
  loadMsgs()
}

const loadMonitorUrl = (seniorId) => {
  request.get('/room/monitor?seniorId=' + seniorId).then(res => {
    if(res.code === 200) {
      // 【关键】必须使用 .value 赋值
      monitorUrl.value = res.data
      console.log("监控地址获取成功:", monitorUrl.value)
    }
  })
}


// === 业务逻辑 ===

// 1. 充值
const handleRecharge = () => {
  request.post('/senior/recharge', {
    seniorId: mySenior.value.seniorId,
    amount: rechargeAmount.value
  }).then(res => {
    if(res.code === 200) {
      ElMessage.success(res.data)
      rechargeDialog.value = false
      init() // 刷新余额
    }
  })
}

// 2. 加载健康数据并画图
const loadHealth = () => {
  request.get('/health/history?seniorId=' + mySenior.value.seniorId).then(res => {
    healthList.value = res.data
    if(activeTab.value === 'health') drawChart()
  })
}
// 监听 Tab 切换，只有切到 health 才画图，否则宽度可能不对
watch(activeTab, (val) => {
  if(val === 'health' && healthList.value.length > 0) {
    nextTick(() => drawChart())
  }
})
const drawChart = () => {
  const chartDom = document.getElementById('healthChart')
  // 避免重复初始化
  let myChart = echarts.getInstanceByDom(chartDom)
  if(!myChart) myChart = echarts.init(chartDom)

  const dates = healthList.value.map(item => item.measureTime.substring(5,10)) // 取 MM-dd
  const temps = healthList.value.map(item => item.temperature)

  myChart.setOption({
    title: { text: '体温变化曲线' },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: dates },
    yAxis: { type: 'value', min: 35, max: 42 },
    series: [{ data: temps, type: 'line', smooth: true, name: '体温' }]
  })
}

// 3. 账单
const loadBills = () => {
  request.get('/bill/page', {
    params: { seniorId: mySenior.value.seniorId, pageSize: 100 }
  }).then(res => billList.value = res.data.records)
}
const payBill = (id) => {
  request.put('/bill/pay/' + id).then(res => {
    if(res.code === 200) { ElMessage.success('支付成功'); loadBills(); }
  })
}

// 4. 请假
const loadLeaves = () => {
  request.get('/leave/my?seniorId=' + mySenior.value.seniorId).then(res => leaveList.value = res.data)
}
const submitLeave = () => {
  if(!leaveTimeRange.value || leaveTimeRange.value.length < 2) return ElMessage.warning('请选择时间')
  request.post('/leave', {
    seniorId: mySenior.value.seniorId,
    startTime: leaveTimeRange.value[0],
    endTime: leaveTimeRange.value[1],
    reason: leaveForm.reason
  }).then(res => {
    if(res.code === 200) { ElMessage.success('申请已提交'); leaveDialog.value = false; loadLeaves(); }
  })
}

// 5. 留言
const loadMsgs = () => {
  // 这里简单复用 page 接口，实际应该根据 userId 查 my
  request.get('/message/page', { params: { pageSize: 100 } }).then(res => {
    // 前端简单过滤一下只显示自己的 (如果后端没做隔离)
    msgList.value = res.data.records.filter(item => item.userId === user.userId)
  })
}
const submitMsg = () => {
  request.post('/message', { ...msgForm, userId: user.userId }).then(res => {
    if(res.code === 200) { ElMessage.success('留言成功'); msgDialog.value = false; loadMsgs(); }
  })
}

onMounted(() => {
  if(user.userId) init()
})
</script>

<style scoped>
.user-center-container {
  background-color: #f5f7fa;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
.uc-header {
  height: 60px;
  background: white;
  display: flex;
  align-items: center;
  padding: 0 40px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
  margin-bottom: 20px;
}
.title {
  font-size: 20px;
  font-weight: bold;
  margin-left: 20px;
  flex: 1;
}
.uc-main {
  width: 1200px;
  margin: 0 auto;
  background: white;
  min-height: 600px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}
.pane-content {
  padding: 30px;
}
</style>