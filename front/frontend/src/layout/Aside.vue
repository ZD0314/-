<template>
  <div class="aside-wrapper">
    <!-- Logo -->
    <div class="logo">
      <el-icon style="margin-right: 8px; font-size: 20px;"><HomeFilled /></el-icon>
      <span v-show="!isCollapse">养老院管理</span>
    </div>

    <!-- 菜单 -->
    <el-menu
        :default-active="route.path"
        class="el-menu-vertical-demo"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
        style="border-right: none;"
    >
      <!-- 1. 公共模块：工作台 -->
      <el-menu-item index="/admin/home">
        <el-icon><House /></el-icon>
        <span>工作台</span>
      </el-menu-item>

      <!-- 2. 管理员专属：资源与床位 (这就是你缺失的部分) -->
      <el-sub-menu index="res" v-if="user.userType === 0">
        <template #title>
          <el-icon><OfficeBuilding /></el-icon>
          <span>资源与床位</span>
        </template>
        <el-menu-item index="/admin/room-type">房间类型配置</el-menu-item>
        <el-menu-item index="/admin/room">房间管理</el-menu-item>
        <el-menu-item index="/admin/bed">床位管理</el-menu-item>
      </el-sub-menu>

      <!-- 3. 管理员专属：财务管理 -->
      <el-sub-menu index="finance" v-if="user.userType === 0">
        <template #title>
          <el-icon><Money /></el-icon>
          <span>财务管理</span>
        </template>
        <el-menu-item index="/admin/bill">月度账单</el-menu-item>
        <el-menu-item index="/admin/fee-standard">收费标准</el-menu-item>
      </el-sub-menu>

      <!-- 4. 管理员专属：系统设置 -->
      <el-sub-menu index="sys" v-if="user.userType === 0">
        <template #title>
          <el-icon><Setting /></el-icon>
          <span>系统设置</span>
        </template>
        <el-menu-item index="/admin/user">员工账号管理</el-menu-item>
        <el-menu-item index="/admin/notice">公告发布</el-menu-item>
      </el-sub-menu>

      <!-- 5. 共同权限：日常护理 (管理员和护工都能看) -->
      <el-sub-menu index="care" v-if="user.userType === 0 || user.userType === 1">
        <template #title>
          <el-icon><FirstAidKit /></el-icon>
          <span>日常护理与档案</span>
        </template>
        <el-menu-item index="/admin/senior">老人档案管理</el-menu-item>
        <el-menu-item index="/admin/health">健康数据</el-menu-item>
      </el-sub-menu>

      <!-- 6. 共同权限：工单处理 (管理员和护工都能看) -->
      <el-sub-menu index="order" v-if="user.userType === 0 || user.userType === 1">
        <template #title>
          <el-icon><List /></el-icon>
          <span>工单与反馈</span>
        </template>
        <el-menu-item index="/admin/appointment-handle">预约工单处理</el-menu-item>
        <el-menu-item index="/admin/feedback">家属留言反馈</el-menu-item>
      </el-sub-menu>

      <!-- 7. 公共模块：个人中心 -->
      <el-menu-item index="/admin/profile">
        <el-icon><User /></el-icon>
        <span>个人中心</span>
      </el-menu-item>

    </el-menu>
  </div>
</template>

<script setup>
import { useRoute } from 'vue-router'
const route = useRoute()
// 获取当前登录用户
const user = JSON.parse(localStorage.getItem('user') || '{}')
const isCollapse = false
</script>

<style scoped>
.aside-wrapper {
  height: 100%;
  display: flex;
  flex-direction: column;
  background-color: #304156;
}
.logo {
  height: 50px;
  line-height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: bold;
  background-color: #2b3649;
  font-size: 16px;
}
</style>