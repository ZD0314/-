import { createApp } from 'vue'
import App from './App.vue'

// 1. 引入 Element Plus 和 样式
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
// 中文包（日期选择器等显示中文）
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
// 引入图标
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

// 2. 引入路由 (稍后创建)
import router from './router'

const app = createApp(App)

// 3. 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}

// 4. 使用插件
app.use(router)
app.use(ElementPlus, { locale: zhCn })
app.mount('#app')