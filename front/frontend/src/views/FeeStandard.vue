<template>
  <div style="padding: 10px;">
    <!-- 1. 功能操作区 -->
    <div style="margin: 10px 0">
      <el-button type="primary" icon="Plus" @click="handleAdd">新增收费标准</el-button>
      <el-button icon="Refresh" @click="load">刷新</el-button>
    </div>

    <!-- 2. 数据表格 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="feeId" label="ID" width="80" align="center" />

      <el-table-column prop="feeName" label="费用名称" width="200">
        <template #default="scope">
          <span style="font-weight: bold;">{{ scope.row.feeName }}</span>
        </template>
      </el-table-column>

      <el-table-column prop="amount" label="金额" width="150" sortable>
        <template #default="scope">
          <span style="color: #F56C6C;">¥ {{ scope.row.amount }}</span>
        </template>
      </el-table-column>

      <el-table-column prop="unit" label="计费单位" width="120" align="center">
        <template #default="scope">
          <el-tag effect="plain">/ {{ scope.row.unit }}</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="备注说明">
        <template #default="scope">
          用于计算账单时的自动匹配项
        </template>
      </el-table-column>

      <el-table-column label="操作" width="180" align="center">
        <template #default="scope">
          <el-button size="small" type="primary" icon="Edit" @click="handleEdit(scope.row)">编辑</el-button>
          <el-popconfirm title="确定删除该收费项？" @confirm="handleDelete(scope.row.feeId)">
            <template #reference>
              <el-button size="small" type="danger" icon="Delete">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div style="margin: 10px 0; text-align: right;">
      <el-pagination
          v-model:currentPage="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="load"
      />
    </div>

    <!-- 3. 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.feeId ? '编辑收费标准' : '新增收费标准'" width="30%">
      <el-form :model="form" label-width="100px">
        <el-form-item label="费用名称" required>
          <el-input v-model="form.feeName" placeholder="例如：一级护理费、标准餐费" />
          <div style="font-size: 12px; color: #999; line-height: 1.5;">
            提示：若要系统自动计算护理费，名称请包含“护理费”且与老人等级对应（如“一级护理费”）。
          </div>
        </el-form-item>

        <el-form-item label="金额" required>
          <el-input v-model="form.amount" type="number" placeholder="0.00">
            <template #prefix>¥</template>
          </el-input>
        </el-form-item>

        <el-form-item label="单位" required>
          <el-select v-model="form.unit" placeholder="请选择或输入" allow-create filterable>
            <el-option label="月" value="月" />
            <el-option label="天" value="天" />
            <el-option label="次" value="次" />
            <el-option label="年" value="年" />
          </el-select>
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

// 数据定义
const tableData = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const form = reactive({})

// 加载数据
const load = () => {
  loading.value = true
  request.get('/fee-standard/page', {
    params: {
      pageNum: currentPage.value,
      pageSize: pageSize.value
    }
  }).then(res => {
    tableData.value = res.data.records
    total.value = res.data.total
    loading.value = false
  })
}

// 打开新增
const handleAdd = () => {
  dialogVisible.value = true
  // 清空表单
  Object.keys(form).forEach(key => delete form[key])
  form.unit = '月' // 默认单位
}

// 打开编辑
const handleEdit = (row) => {
  // 深拷贝，防止修改影响表格显示
  Object.assign(form, JSON.parse(JSON.stringify(row)))
  dialogVisible.value = true
}

// 保存提交
const save = () => {
  if (!form.feeName || !form.amount) {
    return ElMessage.warning('请填写名称和金额')
  }

  const method = form.feeId ? 'put' : 'post'
  request[method]('/fee-standard', form).then(res => {
    if (res.code === 200) {
      ElMessage.success('保存成功')
      dialogVisible.value = false
      load()
    }
  })
}

// 删除
const handleDelete = (id) => {
  request.delete('/fee-standard/' + id).then(res => {
    if (res.code === 200) {
      ElMessage.success('删除成功')
      load()
    }
  })
}

onMounted(() => load())
</script>