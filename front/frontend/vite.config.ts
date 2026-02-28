import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173, // 前端端口
    open: true, // 启动自动打开浏览器
    proxy: {
      // 匹配 /api 开头的请求
      '/api': {
        target: 'http://localhost:8080', // 后端地址
        changeOrigin: true, // 允许跨域
        // 如果你的后端 context-path 已经是 /api 了，这里就不需要 rewrite
        // 也就是说：前端发 /api/login -> 代理转发到 http://localhost:8080/api/login
      }
    }
  }
})