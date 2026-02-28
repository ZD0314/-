<template>
  <div class="login-container">
    <div class="login-box">
      <!-- 标题 -->
      <div class="header">
        <img src="https://element-plus.org/images/element-plus-logo.svg" alt="" style="width: 40px; margin-right: 10px;">
        <h2 class="title">夕阳红养老院管理系统</h2>
      </div>

      <!-- 登录表单 -->
      <el-form v-if="isLogin" :model="loginForm" :rules="loginRules" ref="loginFormRef" size="large">
        <div style="text-align: center; margin-bottom: 20px; color: #666; font-size: 18px;">用户登录</div>

        <!-- 【新增】身份选择下拉框 -->
        <el-form-item prop="userType">
          <el-select v-model="loginForm.userType" placeholder="请选择登录身份" style="width: 100%">
            <!-- 这里的 value 对应数据库 sys_user 表的 user_type 字段 -->
            <el-option label="系统管理员" :value="0">
              <span style="float: left">系统管理员</span>
              <span style="float: right; color: #8492a6; font-size: 13px">Admin</span>
            </el-option>
            <el-option label="工作人员 (医护/后勤)" :value="1">
              <span style="float: left">工作人员</span>
              <span style="float: right; color: #8492a6; font-size: 13px">Staff</span>
            </el-option>
            <el-option label="家属 / 老人" :value="2">
              <span style="float: left">家属 / 老人</span>
              <span style="float: right; color: #8492a6; font-size: 13px">User</span>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入账号" prefix-icon="User" />
        </el-form-item>

        <el-form-item prop="password">
          <el-input v-model="loginForm.password" placeholder="请输入密码" prefix-icon="Lock" show-password @keyup.enter="handleLogin"/>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" class="w-100" @click="handleLogin" :loading="loading">登 录</el-button>
        </el-form-item>

        <div class="footer-links">
          <el-button link type="primary" @click="$router.push('/portal')">返回首页</el-button>
          <span>还没有账号？<el-button link type="primary" @click="isLogin = false">去注册</el-button></span>
        </div>
      </el-form>

      <!-- 注册表单 -->
      <el-form v-else :model="regForm" :rules="regRules" ref="regFormRef" size="large">
        <div style="text-align: center; margin-bottom: 20px; color: #666; font-size: 18px;">家属/老人注册</div>

        <el-form-item prop="username">
          <el-input v-model="regForm.username" placeholder="设置账号" prefix-icon="User" />
        </el-form-item>

        <el-form-item prop="password">
          <el-input v-model="regForm.password" placeholder="设置密码" prefix-icon="Lock" show-password />
        </el-form-item>

        <el-form-item prop="confirmPass">
          <el-input v-model="regForm.confirmPass" placeholder="确认密码" prefix-icon="Lock" show-password />
        </el-form-item>

        <el-form-item prop="realName">
          <el-input v-model="regForm.realName" placeholder="真实姓名" prefix-icon="Postcard" />
        </el-form-item>

        <el-form-item prop="phone">
          <el-input v-model="regForm.phone" placeholder="手机号码" prefix-icon="Iphone" />
        </el-form-item>

        <el-form-item>
          <el-button type="success" class="w-100" @click="handleRegister" :loading="loading">注 册</el-button>
        </el-form-item>

        <div class="footer-links">
          <span>已有账号？<el-button link type="primary" @click="isLogin = true">去登录</el-button></span>
        </div>
      </el-form>

    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()
const isLogin = ref(true) // 控制显示登录还是注册
const loading = ref(false)

// --- 登录逻辑 ---
const loginFormRef = ref(null)
// 【修改】初始化时增加 userType，默认可以为空或者给一个默认值(比如2)
const loginForm = reactive({
  userType: null,
  username: '',
  password: ''
})

const loginRules = {
  // 【新增】校验规则
  userType: [{ required: true, message: '请选择登录身份', trigger: 'change' }],
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

// src/views/Login.vue 的 handleLogin 部分
const handleLogin = () => {
  loginFormRef.value.validate((valid) => {
    if (valid) {
      loading.value = true
      request.post('/user/login', loginForm).then(res => {
        loading.value = false
        if (res.code === 200) {
          ElMessage.success('登录成功')
          const user = res.data
          localStorage.setItem('user', JSON.stringify(user))

          // 0:管理员, 1:工作人员 -> 都去后台
          if (user.userType === 0 || user.userType === 1) {
            router.push('/admin/home')
          }
          // 2:家属 -> 去门户
          else {
            router.push('/portal')
          }
        }
      }).catch(() => loading.value = false)
    }
  })
}

// --- 注册逻辑 ---
const regFormRef = ref(null)
const regForm = reactive({
  username: '', password: '', confirmPass: '', realName: '', phone: ''
})

// 验证两次密码是否一致
const validatePass2 = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== regForm.password) {
    callback(new Error('两次输入密码不一致!'))
  } else {
    callback()
  }
}

const regRules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  confirmPass: [{ validator: validatePass2, trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }]
}

const handleRegister = () => {
  regFormRef.value.validate((valid) => {
    if (valid) {
      loading.value = true
      request.post('/user/register', regForm).then(res => {
        loading.value = false
        if (res.code === 200) {
          ElMessage.success('注册成功，请登录')
          isLogin.value = true // 切换回登录页
          // 自动填入账号
          loginForm.username = regForm.username
          loginForm.password = ''
        }
      }).catch(() => loading.value = false)
    }
  })
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #2d3a4b; /* 深色背景，也可换图片 */
  background-image: linear-gradient(135deg, #2d3a4b 0%, #4b6cb7 100%);
}
.login-box {
  width: 400px;
  padding: 40px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.15);
}
.header {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 30px;
}
.title {
  font-size: 22px;
  color: #333;
  font-weight: 600;
  margin: 0;
}
.w-100 {
  width: 100%;
}
.footer-links {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
  font-size: 14px;
}
</style>