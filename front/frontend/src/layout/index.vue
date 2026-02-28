<template>
  <el-container class="layout-container">
    <!-- 左侧菜单区 -->
    <el-aside width="200px">
      <Aside />
    </el-aside>

    <!-- 右侧主体区 -->
    <el-container>
      <!-- 头部 -->
      <el-header style="padding: 0; height: 50px;">
        <Header />
      </el-header>

      <!-- 内容展示区 (路由出口) -->
      <el-main>
        <!-- 这里的 router-view 是嵌套路由的出口 -->
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import Aside from './Aside.vue'
import Header from './Header.vue'
</script>

<style scoped>
.layout-container {
  height: 100vh;
}
.el-aside {
  background-color: #304156;
  color: #333;
}
.el-main {
  background-color: #f0f2f5;
  padding: 20px;
}
</style>