<template>
  <div style="padding: 20px;">
    <el-row :gutter="20">

      <!-- 左侧：个人信息卡片 -->
      <el-col :span="8">
        <el-card shadow="hover" style="text-align: center;">
          <div class="avatar-container">
            <el-image
                style="width: 100px; height: 100px; border-radius: 50%;"
                :src="user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
                fit="cover" />
          </div>
          <div style="margin-top: 20px; font-size: 20px; font-weight: bold;">{{ user.username }}</div>
          <div style="margin-top: 10px; color: #666;">
            <el-tag v-if="user.userType===0">超级管理员</el-tag>
            <el-tag v-else-if="user.userType===1" type="success">工作人员</el-tag>
            <el-tag v-else type="warning">家属/老人</el-tag>
          </div>
          <div style="margin-top: 20px; text-align: left; padding: 0 20px; color: #666; font-size: 14px; line-height: 30px;">
            <div><el-icon><User /></el-icon> 真实姓名：{{ user.realName }}</div>
            <div><el-icon><Iphone /></el-icon> 联系电话：{{ user.phone || '未绑定' }}</div>
            <div><el-icon><Message /></el-icon> 电子邮箱：{{ user.email || '未绑定' }}</div>
            <div><el-icon><Clock /></el-icon> 注册时间：{{ user.createTime ? user.createTime.substring(0,10) : '未知' }}</div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：编辑表单 -->
      <el-col :span="16">
        <el-card shadow="hover">
          <el-tabs v-model="activeTab">

            <!-- Tab 1: 修改资料 -->
            <el-tab-pane label="基本资料" name="info">
              <el-form :model="form" label-width="100px" style="margin-top: 20px; width: 80%;">
                <el-form-item label="头像上传">
                  <el-upload
                      class="avatar-uploader"
                      :action="uploadUrl"
                      :show-file-list="false"
                      :on-success="handleUploadSuccess"
                  >
                    <img v-if="form.avatar" :src="form.avatar" class="avatar" />
                    <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
                  </el-upload>
                </el-form-item>

                <el-form-item label="真实姓名">
                  <el-input v-model="form.realName" />
                </el-form-item>
                <el-form-item label="手机号码">
                  <el-input v-model="form.phone" />
                </el-form-item>
                <el-form-item label="电子邮箱">
                  <el-input v-model="form.email" />
                </el-form-item>

                <el-form-item>
                  <el-button type="primary" @click="updateInfo">保存修改</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <!-- Tab 2: 修改密码 -->
            <el-tab-pane label="修改密码" name="pass">
              <el-form :model="passForm" :rules="passRules" ref="passFormRef" label-width="100px" style="margin-top: 20px; width: 80%;">
                <el-form-item label="旧密码" prop="oldPass">
                  <el-input v-model="passForm.oldPass" show-password />
                </el-form-item>
                <el-form-item label="新密码" prop="newPass">
                  <el-input v-model="passForm.newPass" show-password />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPass">
                  <el-input v-model="passForm.confirmPass" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="danger" @click="updatePassword">确认修改</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()
const activeTab = ref('info')
const user = ref(JSON.parse(localStorage.getItem('user') || '{}'))

// 资料表单
const form = reactive({
  userId: user.value.userId,
  username: user.value.username, // 账号不可改
  realName: user.value.realName,
  phone: user.value.phone,
  email: user.value.email,
  avatar: user.value.avatar
})

// 密码表单
const passFormRef = ref(null)
const passForm = reactive({ oldPass: '', newPass: '', confirmPass: '' })

// 校验两次密码
const validatePass = (rule, value, callback) => {
  if (value !== passForm.newPass) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}
const passRules = {
  oldPass: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPass: [{ required: true, message: '请输入新密码', trigger: 'blur' }],
  confirmPass: [{ required: true, validator: validatePass, trigger: 'blur' }]
}

// 上传逻辑
const uploadUrl = '/api/common/upload'
const handleUploadSuccess = (res) => {
  if (res.code === 200) {
    form.avatar = res.data
    ElMessage.success('上传成功')
  }
}

// 1. 更新基本信息
const updateInfo = () => {
  request.put('/user', form).then(res => {
    if (res.code === 200) {
      ElMessage.success('资料更新成功')
      // 更新本地缓存
      const updatedUser = { ...user.value, ...form }
      localStorage.setItem('user', JSON.stringify(updatedUser))
      // 刷新页面以更新左侧和头部信息
      setTimeout(() => location.reload(), 500)
    }
  })
}

// 2. 更新密码
const updatePassword = () => {
  passFormRef.value.validate(valid => {
    if (valid) {
      request.put('/user/password', {
        userId: user.value.userId,
        oldPass: passForm.oldPass,
        newPass: passForm.newPass
      }).then(res => {
        if (res.code === 200) {
          ElMessage.success('密码修改成功，请重新登录')
          // 清空缓存，跳回登录页
          localStorage.removeItem('user')
          setTimeout(() => router.push('/login'), 1000)
        }
      })
    }
  })
}
</script>

<style scoped>
/* 上传样式复用 */
.avatar-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 100px;
  height: 100px;
}
.avatar-uploader:hover {
  border-color: #409EFF;
}
.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  text-align: center;
  line-height: 100px;
}
.avatar {
  width: 100px;
  height: 100px;
  display: block;
  object-fit: cover;
}
</style>