import { createRouter, createWebHistory } from 'vue-router'
// 引入布局组件
import Layout from '../layout/index.vue'

const routes = [
    {
        path: '/',
        redirect: '/portal' // 默认跳到门户页
    },
    {
        path: '/portal',
        name: 'Portal',
        component: () => import('../views/Portal.vue') // 门户首页
    },
    {
        path: '/login',
        name: 'Login',
        component: () => import('../views/Login.vue')
    },
    {
        path: '/admin',
        component: Layout, // 父路由使用 Layout
        children: [
            // 子路由：这里的组件会显示在 Layout 的 <router-view /> 中
            {
                path: 'home', // 访问 /home
                name: 'Home',
                component: () => import('../views/Home.vue') // 之前的首页
            },
            {
                path: 'user', // 访问 /user
                name: 'User',
                component: () => import('../views/User.vue') // 刚才建的测试页
            },
            {
                path: 'room-type',
                name: 'RoomType',
                component: () => import('../views/RoomType.vue')
            },
            {
                path: 'room',
                name: 'Room',
                component: () => import('../views/Room.vue')
            },
            {
                path: 'bed',
                name: 'Bed',
                component: () => import('../views/Bed.vue')
            },
            {
                path: 'bill',
                name: 'Bill',
                component: () => import('../views/Bill.vue')
            },
            {
                path: 'health',
                component: () => import('../views/Health.vue')
            },
            {
                path: 'appointment-handle',
                component: () => import('../views/AppointmentHandle.vue')
            },
            {
                path: 'senior',
                component: () => import('../views/Senior.vue')
            },
            {
                path: 'feedback',
                component: () => import('../views/Feedback.vue')
            },
            {
                path: 'profile',
                component: () => import('../views/Profile.vue')
            },
            {
                path: 'user', // 对应 /admin/user
                component: () => import('../views/Staff.vue') // 复用Staff组件作为用户管理
            },
            {
                path: 'fee-standard',
                component: () => import('../views/FeeStandard.vue') // 需自行创建，参考Notice.vue
            },
            {
                path: 'notice',
                component: () => import('../views/Notice.vue')
            },
            {
                path: 'room', // 对应 URL: /admin/room
                component: () => import('../views/Room.vue')
            }

        ]
    },
    {
        path: '/user-center',
        component: () => import('../views/UserCenter.vue')
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

export default router