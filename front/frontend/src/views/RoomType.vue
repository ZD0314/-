<template>
  <div style="padding: 10px;">
    <!-- 功能区 -->
    <div style="margin: 10px 0">
      <el-button type="primary" @click="handleAdd">新增类型</el-button>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" border stripe>
      <el-table-column prop="typeId" label="ID" width="60" />

      <!-- 【新增】封面图预览列 -->
      <el-table-column label="封面图" width="120">
        <template #default="scope">
          <el-image
              style="width: 80px; height: 60px; border-radius: 4px;"
              :src="scope.row.coverImg"
              :preview-src-list="[scope.row.coverImg]"
              fit="cover"
              preview-teleported>
            <template #error>
              <div style="background: #f5f7fa; height: 100%; display: flex; align-items: center; justify-content: center; color: #909399; font-size: 12px;">无图</div>
            </template>
          </el-image>
        </template>
      </el-table-column>

      <el-table-column prop="typeName" label="类型名称" width="150" />
      <el-table-column prop="price" label="价格(元/月)" width="120" />
      <el-table-column prop="description" label="描述" />
      <el-table-column prop="facilities" label="配套设施" />
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-popconfirm title="确定删除吗？" @confirm="handleDelete(scope.row.typeId)">
            <template #reference>
              <el-button size="small" type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 弹窗 -->
    <el-dialog v-model="dialogVisible" title="房间类型" width="30%">
      <el-form :model="form" label-width="100px">

        <!-- 【新增】图片上传组件 -->
        <el-form-item label="封面图片">
          <el-upload
              class="avatar-uploader"
              :action="uploadUrl"
              :show-file-list="false"
              :on-success="handleUploadSuccess"
          >
            <!-- 如果有图显示图片，没图显示加号图标 -->
            <img v-if="form.coverImg" :src="form.coverImg" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>

        <el-form-item label="类型名称">
          <el-input v-model="form.typeName" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input v-model="form.price" type="number" />
        </el-form-item>
        <el-form-item label="配套设施">
          <el-input v-model="form.facilities" type="textarea" placeholder="如：电视,空调" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'
// 如果 main.js 没有全局注册 Plus 图标，这里需要取消注释下一行
// import { Plus } from '@element-plus/icons-vue'

const tableData = ref([])
const dialogVisible = ref(false)
const form = reactive({})

// 定义上传地址 (后端 CommonController 的接口)
const uploadUrl = '/api/common/upload'

// 上传成功的回调
const handleUploadSuccess = (res) => {
  if (res.code === 200) {
    // 后端返回的是完整 URL，直接赋值给表单字段
    form.coverImg = res.data
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.msg)
  }
}

const load = () => {
  request.get('/roomType/page').then(res => {
    tableData.value = res.data.records
  })
}

const handleAdd = () => {
  dialogVisible.value = true
  Object.keys(form).forEach(key => delete form[key])
}

const handleEdit = (row) => {
  // 这里需要深拷贝，防止修改表单时直接变动表格数据
  Object.assign(form, JSON.parse(JSON.stringify(row)))
  dialogVisible.value = true
}

const save = () => {
  const method = form.typeId ? 'put' : 'post'
  request[method]('/roomType', form).then(res => {
    if (res.code === 200) {
      ElMessage.success('操作成功')
      dialogVisible.value = false
      load()
    }
  })
}

const handleDelete = (id) => {
  request.delete('/roomType/' + id).then(res => {
    if (res.code === 200) {
      ElMessage.success('删除成功')
      load()
    }
  })
}

onMounted(() => load())
</script>

<style scoped>
/* 上传组件样式 */
.avatar-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader .el-upload:hover {
  border-color: #409EFF;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  text-align: center;
  line-height: 100px; /* 让加号垂直居中 */
}

.avatar {
  width: 100px;
  height: 100px;
  display: block;
  object-fit: cover; /* 防止图片变形 */
}
</style>