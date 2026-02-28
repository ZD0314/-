<template>
  <div class="header-container">
    <div class="l-content">
      <!-- 面包屑/标题 -->
      <span style="font-size: 14px; color: #666;">
        <el-icon style="margin-right: 5px; vertical-align: middle;"><Platform /></el-icon>
        欢迎使用养老院管理系统
      </span>
    </div>

    <div class="r-content">
      <el-dropdown trigger="click">
        <span class="el-dropdown-link" style="display: flex; align-items: center; cursor: pointer;">
          <!--
             【修改点】动态头像
             逻辑：如果有 user.avatar 就用用户的，否则用 defaultAvatar
          -->
          <el-avatar
              :size="30"
              :src="user.avatar ? user.avatar : defaultAvatar"
              style="margin-right: 8px;"
          />

          <span style="font-weight: 500;">
            {{ user.realName || user.username }}
          </span>
          <el-icon class="el-icon--right"><arrow-down /></el-icon>
        </span>

        <template #dropdown>
          <el-dropdown-menu>
            <!-- 【修改点】点击跳转个人中心 -->
            <el-dropdown-item @click="$router.push('/admin/profile')">
              <el-icon><User /></el-icon>个人中心
            </el-dropdown-item>

            <el-dropdown-item divided @click="logout">
              <el-icon><SwitchButton /></el-icon>退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

// 1. 获取本地缓存的用户信息
// 注意：如果用户在个人中心修改了头像，Profile.vue 里做了 location.reload()，
// 所以这里重新获取时能拿到最新的 localStorage 数据
const user = JSON.parse(localStorage.getItem('user') || '{}')

// 2. 定义默认头像 (Element UI 官方的灰色方块图，或者你可以换成项目里的 assets 图片)
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const logout = () => {
  localStorage.removeItem('user')
  router.push('/login')
}
</script>

<style scoped>
.header-container {
  height: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0,21,41,.08);
}
.el-dropdown-link {
  outline: none;
}
</style>