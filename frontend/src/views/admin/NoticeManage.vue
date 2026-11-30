<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="toolbar">
          <div class="title">公告管理</div>
          <el-button type="primary" @click="openCreate">发布公告</el-button>
        </div>
      </template>
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="220" />
        <el-table-column prop="content" label="内容" min-width="260" />
        <el-table-column prop="createTime" label="发布时间" width="180" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="发布公告" width="520px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="例如：本周完成班干部评选" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="4"
            placeholder="请输入公告具体内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="onSave">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  adminNoticeListApi,
  adminNoticeCreateApi,
  adminNoticeDeleteApi
} from '@/utils/api'

interface Notice {
  id?: number
  title: string
  content: string
  createTime?: string
}

const loading = ref(false)
const list = ref<Notice[]>([])

const dialogVisible = ref(false)
const saving = ref(false)
const form = reactive<Notice>({
  title: '',
  content: ''
})

const fetchList = async () => {
  loading.value = true
  try {
    const res = await adminNoticeListApi()
    list.value = res || []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchList()
})

const openCreate = () => {
  form.title = ''
  form.content = ''
  dialogVisible.value = true
}

const onSave = async () => {
  if (!form.title || !form.content) {
    ElMessage.warning('请填写完整公告标题和内容')
    return
  }
  saving.value = true
  try {
    await adminNoticeCreateApi({ title: form.title, content: form.content })
    ElMessage.success('公告已发布')
    dialogVisible.value = false
    fetchList()
  } finally {
    saving.value = false
  }
}

const onDelete = async (row: Notice) => {
  await ElMessageBox.confirm('确认删除该公告吗？', '提示', { type: 'warning' })
  await adminNoticeDeleteApi(row.id!)
  ElMessage.success('删除成功')
  fetchList()
}
</script>

<style scoped lang="scss">
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.title {
  font-size: 16px;
  font-weight: 600;
}
</style>

