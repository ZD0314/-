<template>
  <div class="portal-container">
    <!-- 1. 顶部导航栏 -->
    <div class="header">
      <div class="logo">
        <el-icon><HomeFilled /></el-icon>
        <span style="margin-left: 10px; font-size: 20px; font-weight: bold;">夕阳红养老院门户</span>
      </div>

      <!-- 搜索框 -->
      <div class="search-box">
        <el-input
            v-model="keyword"
            placeholder="搜索公告/服务..."
            class="input-with-select"
            @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button icon="Search" @click="handleSearch" />
          </template>
        </el-input>
      </div>

      <!-- 用户操作 -->
      <div class="user-actions">
        <span v-if="user.userId" class="welcome">
          欢迎您，{{ user.realName }}
          <el-button link type="primary" @click="$router.push('/user-center')">进入个人中心</el-button>
          <el-button link type="danger" @click="logout">退出</el-button>
        </span>
        <span v-else>
          <el-button type="primary" @click="$router.push('/login')">登录 / 注册</el-button>
        </span>
      </div>
    </div>

    <!-- 2. 环境展示 (轮播图) -->
    <div class="banner">
      <el-carousel height="400px">
        <el-carousel-item v-for="(img, index) in banners" :key="index">
          <img :src="img" style="width: 100%; height: 100%; object-fit: cover;">
          <div class="banner-text">温馨舒适，如家一般的温暖</div>
        </el-carousel-item>
      </el-carousel>
    </div>

    <!-- 内容主体 -->
    <div class="main-content">

      <!-- 3. 服务与医疗设施 -->
      <div class="section">
        <h2 class="section-title">服务与设施</h2>
        <el-row :gutter="20">
          <el-col :span="6" v-for="item in services" :key="item.title">
            <el-card shadow="hover" class="service-card">
              <el-icon :size="40" :color="item.color"><component :is="item.icon" /></el-icon>
              <h3>{{ item.title }}</h3>
              <p>{{ item.desc }}</p>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 4. 房间/床位显示 (核心功能) -->
      <div class="section" id="rooms">
        <h2 class="section-title">房型展示与预订</h2>
        <el-tabs v-model="activeType" @tab-click="filterRooms" class="room-tabs">
          <el-tab-pane label="全部房型" name="all"></el-tab-pane>
          <el-tab-pane
              v-for="type in roomTypes"
              :key="type.typeId"
              :label="type.typeName"
              :name="type.typeId.toString()"
          ></el-tab-pane>
        </el-tabs>

        <el-row :gutter="20" v-loading="loading">
          <el-col :span="6" v-for="room in roomList" :key="room.roomId" style="margin-bottom: 20px;">
            <el-card :body-style="{ padding: '0px' }" shadow="hover">
              <!-- 房间图片 -->
              <div class="room-img-box">
                <!-- 这里使用房间类型关联的图片，如果没有则用默认图 -->
                <el-image
                    :src="getRoomImg(room.typeId)"
                    fit="cover"
                    style="width: 100%; height: 200px;"
                />
                <div class="room-tag">{{ getTypeName(room.typeId) }}</div>
              </div>
              <div style="padding: 14px;">
                <div class="room-info">
                  <span class="room-no">{{ room.roomNumber }}房</span>
                  <span class="room-price">¥{{ getRoomPrice(room.typeId) }}/月</span>
                </div>
                <div class="room-meta">
                  <span>楼层: {{ room.floor }}F</span>
                  <el-tag size="small" :type="room.status===1?'success':'warning'">
                    {{ room.status===1 ? '可入住' : '维修中' }}
                  </el-tag>
                </div>
                <div class="bottom">
                  <el-button type="primary" class="button" @click="openAppointment('入住申请', room.roomNumber)">
                    预约入住
                  </el-button>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 5. 公告通知 -->
      <div class="section">
        <h2 class="section-title">最新公告</h2>
        <el-card>
          <div v-for="notice in notices" :key="notice.noticeId" class="notice-item">
            <el-tag :type="notice.type===1?'danger':'success'" size="small" style="margin-right: 10px;">
              {{ notice.type===1?'通知':'养生' }}
            </el-tag>
            <span class="notice-title">{{ notice.title }}</span>
            <span class="notice-time">{{ notice.createTime?.substring(0,10) }}</span>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 底部 -->
    <div class="footer">
      <p>© 2025 夕阳红养老院管理系统 | 联系电话：010-88888888</p>
    </div>

    <!-- 6. 预约弹窗 -->
    <el-dialog v-model="dialogVisible" title="提交预约申请" width="30%">
      <el-form :model="appointForm" label-width="80px">
        <el-form-item label="预约类型">
          <el-radio-group v-model="appointForm.type">
            <el-radio :label="1">实地参观</el-radio>
            <el-radio :label="2">入住申请</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="appointForm.contactName" placeholder="请输入您的姓名" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="appointForm.contactPhone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="预约日期">
          <el-date-picker v-model="appointForm.appointDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注需求">
          <el-input v-model="appointForm.note" type="textarea" :rows="3" placeholder="例如：想看101房间，或者是为父亲咨询" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAppointment">提交申请</el-button>
      </template>
    </el-dialog>
    <AiChat />

  </div>

</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import AiChat from '../components/AiChat.vue'

const router = useRouter()
const user = JSON.parse(localStorage.getItem('user') || '{}')
const keyword = ref('')

// 轮播图数据 (暂时用网络图片)
const banners = [
  'https://images.unsplash.com/photo-1541123437800-1bb1317badc2?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80',
  'https://images.unsplash.com/photo-1516455590571-18256e5bb9ff?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80'
]

// 服务介绍静态数据
const services = [
  { title: '专业护理', desc: '24小时持证护工照料，提供分级护理服务', icon: 'FirstAidKit', color: '#F56C6C' },
  { title: '医疗配套', desc: '内设医务室，定期医生巡诊，绿色就医通道', icon: 'Reading', color: '#409EFF' },
  { title: '营养膳食', desc: '专业营养师定制食谱，一日三餐两点', icon: 'KnifeFork', color: '#E6A23C' },
  { title: '文娱活动', desc: '棋牌室、书画室、影音室，丰富老年生活', icon: 'VideoPlay', color: '#67C23A' }
]

// 房间相关数据
const activeType = ref('all')
const roomTypes = ref([])
const roomList = ref([])
const allRooms = ref([]) // 本地缓存所有房间，方便前端过滤
const loading = ref(false)

// 公告数据
const notices = ref([])

// 预约相关
const dialogVisible = ref(false)
const appointForm = reactive({ type: 1 })

// --- 方法定义 ---

const logout = () => {
  localStorage.removeItem('user')
  router.push('/portal')
  location.reload()
}

// 1. 加载基础数据
const initData = async () => {
  loading.value = true

  // 并行请求：房间类型、房间列表、公告
  Promise.all([
    request.get('/roomType/list'), // 需确保后端有此接口
    request.get('/room/list'),      // 需确保后端有此接口
    request.get('/notice/page?pageSize=5') // 需确保后端有此接口
  ]).then(([resType, resRoom, resNotice]) => {
    // 处理房间类型
    roomTypes.value = resType.data

    // 处理房间
    allRooms.value = resRoom.data
    roomList.value = resRoom.data // 默认显示全部

    // 处理公告
    notices.value = resNotice.data.records

    loading.value = false
  })
}

// 2. 筛选房间
const filterRooms = (tab) => {
  if (tab.props.name === 'all') {
    roomList.value = allRooms.value
  } else {
    // 前端过滤，根据 typeId
    const typeId = parseInt(tab.props.name)
    roomList.value = allRooms.value.filter(r => r.typeId === typeId)
  }
}

// 辅助方法：获取类型名称
const getTypeName = (typeId) => {
  const type = roomTypes.value.find(t => t.typeId === typeId)
  return type ? type.typeName : '未知'
}
// 辅助方法：获取价格
const getRoomPrice = (typeId) => {
  const type = roomTypes.value.find(t => t.typeId === typeId)
  return type ? type.price : 0
}
// 辅助方法：获取图片 (优先用类型封面，没有则用默认)
const getRoomImg = (typeId) => {
  const type = roomTypes.value.find(t => t.typeId === typeId)
  return type && type.coverImg ? type.coverImg : 'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg'
}

// 3. 搜索功能
const handleSearch = () => {
  if(!keyword.value) {
    ElMessage.info('请输入关键词')
    return
  }
  // 跳转到独立的搜索页，或者在这里简单过滤公告
  // 这里演示简单弹窗
  ElMessage.success(`正在搜索：${keyword.value} (完整搜索功能需后端支持)`)
}

// 4. 打开预约
const openAppointment = (title, roomNo) => {
  dialogVisible.value = true
  appointForm.note = roomNo ? `我对 ${roomNo} 房间感兴趣` : ''
  // 自动填入当前用户信息
  if (user.userId) {
    appointForm.userId = user.userId
    appointForm.contactName = user.realName
    appointForm.contactPhone = user.phone
  }
}

// 5. 提交预约
const submitAppointment = () => {
  if(!appointForm.contactName || !appointForm.contactPhone) {
    ElMessage.warning('请填写联系人和电话')
    return
  }
  request.post('/appointment', appointForm).then(res => {
    if(res.code === 200) {
      ElMessage.success(res.data)
      dialogVisible.value = false
    }
  })
}

onMounted(() => {
  initData()
})
</script>

<style scoped>
.portal-container {
  background-color: #f5f7fa;
  min-height: 100vh;
}
.header {
  height: 60px;
  background: white;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 50px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
  position: sticky;
  top: 0;
  z-index: 100;
}
.logo {
  display: flex;
  align-items: center;
  color: #409EFF;
}
.search-box {
  width: 400px;
}
.banner {
  position: relative;
}
.banner-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: white;
  font-size: 36px;
  font-weight: bold;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.5);
}
.main-content {
  width: 1200px;
  margin: 0 auto;
  padding: 20px 0;
}
.section {
  margin-bottom: 40px;
}
.section-title {
  text-align: center;
  font-size: 28px;
  margin-bottom: 30px;
  color: #333;
  font-weight: 500;
}
.service-card {
  text-align: center;
  padding: 20px;
  height: 100%;
  cursor: pointer;
  transition: all 0.3s;
}
.service-card:hover {
  transform: translateY(-5px);
}
.room-img-box {
  position: relative;
  overflow: hidden;
}
.room-tag {
  position: absolute;
  top: 10px;
  left: 10px;
  background: rgba(0,0,0,0.6);
  color: white;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}
.room-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}
.room-no {
  font-size: 18px;
  font-weight: bold;
}
.room-price {
  color: #F56C6C;
  font-size: 16px;
  font-weight: bold;
}
.room-meta {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #666;
  margin-bottom: 15px;
}
.bottom {
  display: flex;
  justify-content: center;
}
.notice-item {
  display: flex;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px dashed #eee;
  cursor: pointer;
}
.notice-item:hover {
  background-color: #fafafa;
}
.notice-title {
  flex: 1;
  font-size: 14px;
}
.notice-time {
  color: #999;
  font-size: 12px;
}
.footer {
  background: #333;
  color: #999;
  text-align: center;
  padding: 20px;
  margin-top: 40px;
}
</style>