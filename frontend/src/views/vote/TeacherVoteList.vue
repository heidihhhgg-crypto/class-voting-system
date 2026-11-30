<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="toolbar">
          <div class="title">班主任投票管理</div>
          <el-button type="primary" @click="openEdit()">发起新投票</el-button>
        </div>
      </template>

      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="title" label="标题" min-width="180" />
        <el-table-column prop="itemCount" label="评比项数" width="90">
          <template #default="{ row }">
            {{ row.itemCount ?? '-' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="80">
          <template #default="{ row }">
            {{ row.type === 1 ? '单选' : '多选' }}
          </template>
        </el-table-column>
        <el-table-column label="时间" min-width="220">
          <template #default="{ row }">
            <div>{{ row.startTime }} ~ {{ row.endTime }}</div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="340">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="primary" plain @click="duplicateVote(row)">
              复制为新投票
            </el-button>
            <el-button
              v-if="row.status === 1"
              size="small"
              type="warning"
              @click="changeStatus(row, 2)"
            >
              结束
            </el-button>
            <el-button
              v-if="row.status === 0"
              size="small"
              type="danger"
              @click="onDelete(row)"
            >
              删除
            </el-button>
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

    <el-drawer v-model="editVisible" :title="editForm.id ? '编辑投票' : '发起投票'" size="760px">
      <el-form :model="editForm" label-width="120px">
        <el-form-item label="标题">
          <el-input v-model="editForm.title" />
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="editForm.type">
            <el-radio :label="1">单选</el-radio>
            <el-radio :label="2">多选</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="timeRange"
            type="datetimerange"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="投票说明">
          <el-input v-model="editForm.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="高级配置">
          <el-checkbox v-model="editForm.allowRepeat">允许重复投票</el-checkbox>
          <el-checkbox v-model="editForm.isAnonymous">匿名投票</el-checkbox>
          <el-checkbox v-model="editForm.showRealtime">显示实时票数</el-checkbox>
        </el-form-item>
        <el-form-item label="评比项">
          <div v-for="(item, index) in editItems" :key="index" class="item-row">
            <el-input v-model="item.title" placeholder="评比项标题" style="width: 200px" />
            <el-input
              v-model="item.description"
              placeholder="描述"
              style="width: 260px; margin-left: 8px"
            />
            <el-button type="text" @click="removeItem(index)">删除</el-button>
          </div>
          <el-button type="primary" text @click="addItem">添加评比项</el-button>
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
  getTeacherVoteListApi,
  teacherCreateVoteApi,
  teacherUpdateVoteApi,
  teacherChangeStatusApi,
  teacherDeleteVoteApi,
  getVoteDetailApi
} from '@/utils/api'

interface Vote {
  id?: number
  title: string
  type: number
  startTime?: string
  endTime?: string
  description?: string
  allowRepeat: number
  isAnonymous: number
  showRealtime: number
}

interface VoteItem {
  id?: number
  title: string
  description?: string
}

const loading = ref(false)
const list = ref<Vote[]>([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const editVisible = ref(false)
const saving = ref(false)
const editForm = reactive<Vote>({
  title: '',
  type: 1,
  description: '',
  allowRepeat: 0,
  isAnonymous: 1,
  showRealtime: 1
})
const timeRange = ref<[string, string] | []>([])
const editItems = ref<VoteItem[]>([])

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getTeacherVoteListApi({
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    list.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchList()
})

const statusType = (status: number) => {
  if (status === 1) return 'success'
  if (status === 2) return 'info'
  return 'warning'
}

const statusText = (status: number) => {
  if (status === 0) return '未开始'
  if (status === 1) return '进行中'
  return '已结束'
}

const onPageChange = (p: number) => {
  pageNum.value = p
  fetchList()
}

const onSizeChange = (s: number) => {
  pageSize.value = s
  pageNum.value = 1
  fetchList()
}

const openEdit = async (row?: Vote) => {
  if (row && row.id) {
    // 编辑：先填充基本信息
    editForm.id = row.id
    editForm.title = row.title
    editForm.type = row.type
    editForm.description = row.description
    editForm.allowRepeat = row.allowRepeat
    editForm.isAnonymous = row.isAnonymous
    editForm.showRealtime = row.showRealtime
    timeRange.value = [row.startTime || '', row.endTime || '']
    // 再从后端加载已有评比项，避免编辑后评比项被清空
    const detail = await getVoteDetailApi(row.id)
    editItems.value = (detail.items || []).map((it: any) => ({
      id: it.id,
      title: it.title,
      description: it.description,
      coverUrl: it.coverUrl
    }))
  } else {
    // 新建
    editForm.id = undefined
    editForm.title = ''
    editForm.type = 1
    editForm.description = ''
    editForm.allowRepeat = 0
    editForm.isAnonymous = 1
    editForm.showRealtime = 1
    timeRange.value = []
    editItems.value = [{ title: '', description: '', coverUrl: '' }]
  }
  editVisible.value = true
}

const addItem = () => {
  editItems.value.push({ title: '', description: '' })
}

const removeItem = (index: number) => {
  if (editItems.value.length <= 1) {
    ElMessage.warning('至少保留一个评比项')
    return
  }
  editItems.value.splice(index, 1)
}

const onSave = async () => {
  if (!editForm.title || !timeRange.value.length) {
    ElMessage.warning('请填写完整投票信息')
    return
  }
  if (!editItems.value.length) {
    ElMessage.warning('请至少添加一个评比项')
    return
  }
  const invalidItemIndex = editItems.value.findIndex((it) => !it.title)
  if (invalidItemIndex !== -1) {
    ElMessage.warning(`第 ${invalidItemIndex + 1} 个评比项标题不能为空`)
    return
  }
  editForm.startTime = timeRange.value[0]
  editForm.endTime = timeRange.value[1]
  const payload = {
    vote: editForm,
    items: editItems.value
  }
  saving.value = true
  try {
    if (editForm.id) {
      await teacherUpdateVoteApi(payload)
    } else {
      await teacherCreateVoteApi(payload)
    }
    ElMessage.success('保存成功')
    editVisible.value = false
    fetchList()
  } finally {
    saving.value = false
  }
}

const changeStatus = async (row: Vote, status: number) => {
  await teacherChangeStatusApi(row.id!, status)
  ElMessage.success('状态已更新')
  fetchList()
}

const onDelete = async (row: Vote) => {
  await ElMessageBox.confirm('确认删除该未开始的投票吗？', '提示', { type: 'warning' })
  await teacherDeleteVoteApi(row.id!)
  ElMessage.success('删除成功')
  fetchList()
}

// 复制现有投票为一条新的“草稿投票”
const duplicateVote = async (row: Vote) => {
  if (!row.id) return
  // 基于详情接口拿到完整信息（含评比项），然后去掉 id，当作新建
  const detail = await getVoteDetailApi(row.id)
  const v = detail.vote
  // 基本信息复制，但不带原 id
  editForm.id = undefined
  editForm.title = v.title + '（复制）'
  editForm.type = v.type
  editForm.description = v.description
  editForm.allowRepeat = v.allowRepeat
  editForm.isAnonymous = v.isAnonymous
  editForm.showRealtime = v.showRealtime
  timeRange.value = [v.startTime, v.endTime]
  // 评比项复制，但不带原 item 的 id
  editItems.value = (detail.items || []).map((it: any) => ({
    title: it.title,
    description: it.description,
    coverUrl: it.coverUrl
  }))
  editVisible.value = true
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

.item-row {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.drawer-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}
</style>

