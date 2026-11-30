<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="toolbar">
          <div class="title">班级管理</div>
          <el-button type="primary" @click="openEdit()">新增班级</el-button>
        </div>
      </template>
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="班级名称" min-width="160" />
        <el-table-column prop="grade" label="年级" width="120" />
        <el-table-column prop="teacherId" label="班主任" min-width="160">
          <template #default="{ row }">
            {{ teacherName(row.teacherId) || '未分配' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          background
          layout="prev, pager, next, sizes, total"
          :total="total"
          :current-page="pageNum"
          :page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          @current-change="onPageChange"
          @size-change="onSizeChange"
        />
      </div>
    </el-card>

    <el-drawer v-model="editVisible" :title="editForm.id ? '编辑班级' : '新增班级'" size="420px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="editForm.name" placeholder="例如：高一一班" />
        </el-form-item>
        <el-form-item label="年级">
          <el-input v-model="editForm.grade" placeholder="例如：高一" />
        </el-form-item>
        <el-form-item label="班主任">
          <el-select v-model="editForm.teacherId" placeholder="请选择班主任" clearable style="width: 100%">
            <el-option v-for="t in teachers" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <div class="drawer-footer">
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="onSave">保存</el-button>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  adminClassListApi,
  adminClassCreateApi,
  adminClassUpdateApi,
  adminClassDeleteApi,
  adminTeachersApi
} from '@/utils/api'

interface ClassInfo {
  id?: number
  name: string
  grade?: string
  teacherId?: number
}

interface Teacher {
  id: number
  name: string
}

const loading = ref(false)
const list = ref<ClassInfo[]>([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const teachers = ref<Teacher[]>([])

const editVisible = ref(false)
const saving = ref(false)
const editForm = reactive<ClassInfo>({
  name: '',
  grade: '',
  teacherId: undefined
})

const fetchTeachers = async () => {
  const res = await adminTeachersApi()
  teachers.value = res
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await adminClassListApi({ pageNum: pageNum.value, pageSize: pageSize.value })
    list.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await fetchTeachers()
  await fetchList()
})

const teacherName = (id?: number) => teachers.value.find((t) => t.id === id)?.name

const onPageChange = (p: number) => {
  pageNum.value = p
  fetchList()
}

const onSizeChange = (s: number) => {
  pageSize.value = s
  pageNum.value = 1
  fetchList()
}

const openEdit = (row?: ClassInfo) => {
  if (row) {
    editForm.id = row.id
    editForm.name = row.name
    editForm.grade = row.grade
    editForm.teacherId = row.teacherId
  } else {
    editForm.id = undefined
    editForm.name = ''
    editForm.grade = ''
    editForm.teacherId = undefined
  }
  editVisible.value = true
}

const onSave = async () => {
  if (!editForm.name) {
    ElMessage.warning('请填写班级名称')
    return
  }
  saving.value = true
  try {
    if (editForm.id) {
      await adminClassUpdateApi(editForm)
    } else {
      await adminClassCreateApi(editForm)
    }
    ElMessage.success('保存成功')
    editVisible.value = false
    fetchList()
  } finally {
    saving.value = false
  }
}

const onDelete = async (row: ClassInfo) => {
  await ElMessageBox.confirm('确认删除该班级吗？', '提示', { type: 'warning' })
  await adminClassDeleteApi(row.id!)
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

.pager {
  margin-top: 16px;
  text-align: right;
}

.drawer-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}
</style>

