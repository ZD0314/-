<template>
  <div style="padding: 10px;">
    <!-- 1. 搜索与操作栏 -->
    <div style="margin: 10px 0">
      <el-input v-model="searchName" placeholder="老人姓名" style="width: 150px" clearable />
      <el-input v-model="searchIdCard" placeholder="身份证号" style="width: 180px; margin-left: 5px" clearable />
      <el-button type="primary" style="margin-left: 5px" icon="Search" @click="load">查询</el-button>
      <el-button type="primary" icon="Plus" @click="handleAdd">办理入住</el-button>
    </div>

    <!-- 2. 表格区域 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="seniorId" label="ID" width="60" />

      <el-table-column label="照片" width="100" align="center">
        <template #default="scope">
          <el-image
              style="width: 50px; height: 50px; border-radius: 50%;"
              :src="scope.row.photo"
              :preview-src-list="[scope.row.photo]"
              preview-teleported
              fit="cover">
            <template #error><div class="img-error">无</div></template>
          </el-image>
        </template>
      </el-table-column>

      <el-table-column prop="name" label="姓名" width="100" sortable />
      <el-table-column prop="gender" label="性别" width="60">
        <template #default="scope">{{ scope.row.gender === 1 ? '男' : '女' }}</template>
      </el-table-column>
      <el-table-column prop="age" label="年龄" width="60" />

      <el-table-column prop="careLevel" label="护理等级" width="100">
        <template #default="scope">
          <el-tag effect="plain">{{ scope.row.careLevel }}</el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="status" label="状态" width="90">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 1" type="success">在院</el-tag>
          <el-tag v-else-if="scope.row.status === 2" type="info">已退住</el-tag>
          <el-tag v-else-if="scope.row.status === 3" type="warning">外出</el-tag>
          <el-tag v-else type="danger">预约中</el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="checkinDate" label="入住日期" width="110" />

      <el-table-column prop="phone" label="联系电话" width="120" show-overflow-tooltip />
      <el-table-column label="紧急联系人" show-overflow-tooltip>
        <template #default="scope">
          {{ scope.row.emergencyContact }} ({{ scope.row.emergencyPhone }})
        </template>
      </el-table-column>

      <el-table-column label="操作" width="280" fixed="right">
        <template #default="scope">
          <!-- 编辑按钮 (通用) -->
          <el-button size="small" type="primary" link @click="handleEdit(scope.row)">编辑</el-button>

          <!-- 【新增】外出/回院按钮 (护工常用) -->
          <!-- 状态1(在院) -> 显示登记外出 -->
          <el-popconfirm
              v-if="scope.row.status === 1"
              title="确定登记该老人外出吗？"
              @confirm="handleChangeStatus(scope.row.seniorId, 3)">
            <template #reference>
              <el-button size="small" type="warning" link>登记外出</el-button>
            </template>
          </el-popconfirm>

          <!-- 状态3(外出) -> 显示登记回院 -->
          <el-popconfirm
              v-if="scope.row.status === 3"
              title="确定该老人已回院？"
              @confirm="handleChangeStatus(scope.row.seniorId, 1)">
            <template #reference>
              <el-button size="small" type="success" link>登记回院</el-button>
            </template>
          </el-popconfirm>

          <!-- 退住按钮 (状态1时显示) -->
          <el-popconfirm
              v-if="scope.row.status === 1"
              title="确定办理退住吗？这将释放关联床位。"
              @confirm="handleCheckout(scope.row.seniorId)">
            <template #reference>
              <el-button size="small" type="danger" link>退住</el-button>
            </template>
          </el-popconfirm>

          <!-- 删除按钮 (非在院状态显示) -->
          <el-popconfirm title="确定删除档案？(不可恢复)" @confirm="handleDelete(scope.row.seniorId)">
            <template #reference>
              <el-button size="small" type="info" link v-if="scope.row.status !== 1">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div style="margin-top: 10px; text-align: right;">
      <el-pagination
          v-model:currentPage="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="load"
      />
    </div>

    <!-- 3. 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.seniorId ? '编辑档案' : '办理入住'" width="40%">
      <el-form :model="form" label-width="110px">

        <el-row>
          <el-col :span="12">
            <el-form-item label="照片上传">
              <el-upload
                  class="avatar-uploader"
                  :action="uploadUrl"
                  :show-file-list="false"
                  :on-success="handleUploadSuccess"
              >
                <img v-if="form.photo" :src="form.photo" class="avatar" />
                <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
              </el-upload>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" required>
              <el-input v-model="form.name" />
            </el-form-item>
            <el-form-item label="身份证号" required>
              <el-input v-model="form.idCard" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="form.gender">
                <el-radio :label="1">男</el-radio>
                <el-radio :label="0">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="年龄">
              <el-input v-model="form.age" type="number" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="护理等级">
          <el-select v-model="form.careLevel" placeholder="请选择" style="width: 100%">
            <el-option label="自理" value="自理" />
            <el-option label="一级护理" value="一级护理" />
            <el-option label="二级护理" value="二级护理" />
            <el-option label="三级护理" value="三级护理" />
            <el-option label="特级护理" value="特级护理" />
          </el-select>
        </el-form-item>

        <el-form-item label="关联家属账号">
          <el-select v-model="form.familyUserId" filterable placeholder="搜索选择家属账号" clearable style="width: 100%">
            <el-option
                v-for="u in familyList"
                :key="u.userId"
                :label="u.realName + ' (' + u.username + ')'"
                :value="u.userId"
            />
          </el-select>
        </el-form-item>

        <el-divider content-position="left">联系信息</el-divider>

        <el-form-item label="老人电话">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="紧急联系人">
          <el-input v-model="form.emergencyContact" />
        </el-form-item>
        <el-form-item label="紧急联系电话">
          <el-input v-model="form.emergencyPhone" />
        </el-form-item>

        <el-form-item label="健康/病史备注">
          <el-input v-model="form.healthNotes" type="textarea" :rows="2" />
        </el-form-item>

      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">确定保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue' // 引入 Plus 图标

// 数据变量
const searchName = ref('')
const searchIdCard = ref('')
const tableData = ref([])
const familyList = ref([]) // 家属下拉框数据
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const form = reactive({})

// 上传相关
const uploadUrl = '/api/common/upload'
const handleUploadSuccess = (res) => {
  if (res.code === 200) {
    form.photo = res.data
    ElMessage.success('照片上传成功')
  } else {
    ElMessage.error(res.msg)
  }
}

// 【新增】快速变更状态
const handleChangeStatus = (id, status) => {
  request.put('/senior/status', {
    seniorId: id,
    status: status
  }).then(res => {
    if (res.code === 200) {
      // 状态对应提示语
      const msg = status === 3 ? '已标记为外出状态' : '已标记为在院状态'
      ElMessage.success(msg)
      load() // 刷新表格
    }
  })
}

// 加载家属列表
const loadFamily = () => {
  request.get('/user/family/list').then(res => {
    familyList.value = res.data
  })
}

// 加载表格
const load = () => {
  loading.value = true
  request.get('/senior/page', {
    params: {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      name: searchName.value,
      idCard: searchIdCard.value
    }
  }).then(res => {
    tableData.value = res.data.records
    total.value = res.data.total
    loading.value = false
  })
}

// 新增
const handleAdd = () => {
  dialogVisible.value = true
  Object.keys(form).forEach(key => delete form[key])
  form.gender = 1
  form.careLevel = '自理'
}

// 编辑
const handleEdit = (row) => {
  Object.assign(form, row)
  dialogVisible.value = true
}

// 保存
const save = () => {
  const method = form.seniorId ? 'put' : 'post'
  request[method]('/senior', form).then(res => {
    if (res.code === 200) {
      ElMessage.success('保存成功')
      dialogVisible.value = false
      load()
    }
  })
}

// 退住
const handleCheckout = (id) => {
  request.put('/senior/checkout/' + id).then(res => {
    if (res.code === 200) {
      ElMessage.success('退住办理成功')
      load()
    }
  })
}

// 删除
const handleDelete = (id) => {
  request.delete('/senior/' + id).then(res => {
    if (res.code === 200) {
      ElMessage.success('删除成功')
      load()
    }
  })
}

onMounted(() => {
  load()
  loadFamily() // 加载家属列表备用
})
</script>

<style scoped>
/* 图片上传样式 */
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
.img-error {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
}
</style>