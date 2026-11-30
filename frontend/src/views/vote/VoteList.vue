<template>
  <div class="page-container">
    <el-card shadow="never" class="list-card">
      <div class="toolbar">
        <div>
          <div class="title">本班投票</div>
          <div class="info" v-if="userStore.userInfo">
            当前班级：{{ userStore.userInfo.classId || '—' }}
          </div>
        </div>
        <div class="filters">
          <el-segmented v-model="statusFilter" :options="statusOptions" />
          <el-input
            v-model="keyword"
            placeholder="搜索投票标题"
            clearable
            style="width: 220px"
          />
          <el-button type="primary" @click="fetchData">查询</el-button>
        </div>
      </div>

      <el-skeleton :loading="loading" animated>
        <template #template>
          <el-row :gutter="12">
            <el-col :span="8" v-for="i in 6" :key="i">
              <el-skeleton-item variant="rect" style="height: 140px; border-radius: 14px" />
            </el-col>
          </el-row>
        </template>
        <template #default>
          <el-empty v-if="filteredList.length === 0" description="暂无投票，稍后再来看看~" />
          <el-row v-else :gutter="12">
            <el-col :span="8" v-for="v in filteredList" :key="v.id">
              <el-card class="vote-card" shadow="hover" @click="goDetail(v.id)">
                <div class="vote-head">
                  <div class="vote-title">{{ v.title }}</div>
                  <el-tag :type="statusType(v.status)" size="small">{{ statusText(v) }}</el-tag>
                </div>
                <div class="vote-meta">
                  <el-tag type="info" size="small">{{ v.type === 1 ? '单选' : '多选' }}</el-tag>
                  <span class="time">{{ formatTime(v.startTime) }} ~ {{ formatTime(v.endTime) }}</span>
                </div>
                <div class="countdown" v-if="countdownText(v)">{{ countdownText(v) }}</div>
                <div class="vote-actions">
                  <el-button size="small" type="primary" @click.stop="goDetail(v.id)">进入</el-button>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </template>
      </el-skeleton>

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
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import dayjs from 'dayjs'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { adminVoteListApi, getVoteListApi } from '@/utils/api'

interface VoteItem {
  id: number
  title: string
  type: number
  startTime: string
  endTime: string
  status: number
}

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const list = ref<VoteItem[]>([])
const keyword = ref('')
const statusFilter = ref<'all' | 'notStart' | 'running' | 'ended'>('all')
const statusOptions = [
  { label: '全部', value: 'all' },
  { label: '未开始', value: 'notStart' },
  { label: '进行中', value: 'running' },
  { label: '已结束', value: 'ended' }
]
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const fetchData = async () => {
  loading.value = true
  try {
    // 管理员：拉取全校所有投票
    if (userStore.userInfo?.role === 3) {
      const res = await adminVoteListApi({ pageNum: pageNum.value, pageSize: pageSize.value })
      list.value = res.list
      total.value = res.total
      return
    }

    // 非管理员：仅展示本班投票
    if (!userStore.userInfo?.classId) return
    const res = await getVoteListApi({
      classId: userStore.userInfo.classId,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    list.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const filteredList = computed(() => {
  const kw = keyword.value.trim()
  return list.value
    .filter((v) => {
      if (statusFilter.value === 'notStart') return v.status === 0
      if (statusFilter.value === 'running') return v.status === 1
      if (statusFilter.value === 'ended') return v.status === 2
      return true
    })
    .filter((v) => (kw ? v.title.includes(kw) : true))
})

onMounted(async () => {
  if (!userStore.userInfo) {
    await userStore.fetchMe()
  }
  await fetchData()
})

const statusType = (row: VoteItem) => {
  const now = dayjs()
  const start = dayjs(row.startTime)
  const end = dayjs(row.endTime)
  if (now.isBefore(start)) return 'warning'
  if (now.isBefore(end)) return 'success'
  return 'info'
}

const statusText = (row: VoteItem) => {
  const now = dayjs()
  const start = dayjs(row.startTime)
  const end = dayjs(row.endTime)
  if (now.isBefore(start)) return '未开始'
  if (now.isBefore(end)) return '进行中'
  return '已结束'
}

const formatTime = (t: string) => dayjs(t).format('YYYY-MM-DD HH:mm:ss')

const countdownText = (row: VoteItem) => {
  const now = dayjs()
  const start = dayjs(row.startTime)
  const end = dayjs(row.endTime)
  if (now.isBefore(start)) {
    const diff = start.diff(now, 'second')
    const d = Math.floor(diff / 86400)
    const h = Math.floor((diff % 86400) / 3600)
    return `开始倒计时：剩余${d}天${h}小时`
  }
  if (now.isBefore(end)) {
    const diff = end.diff(now, 'second')
    const d = Math.floor(diff / 86400)
    const h = Math.floor((diff % 86400) / 3600)
    return `结束倒计时：剩余${d}天${h}小时`
  }
  return ''
}

const goDetail = (id: number) => {
  router.push(`/vote/detail/${id}`)
}

const onPageChange = (p: number) => {
  pageNum.value = p
  fetchData()
}

const onSizeChange = (s: number) => {
  pageSize.value = s
  pageNum.value = 1
  fetchData()
}
</script>

<style scoped lang="scss">
.page-container {
  animation: fade-in-up 0.35s ease-out;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.title {
  font-size: 16px;
  font-weight: 600;
}

.info {
  color: #909399;
  font-size: 13px;
  margin-top: 4px;
}

.sub {
  font-size: 12px;
  color: #909399;
}

.filters {
  display: flex;
  align-items: center;
  gap: 10px;
}

.vote-card {
  border-radius: 14px;
  cursor: pointer;
   // 现代卡片动效
  border: 1px solid rgba(0, 0, 0, 0.02);
  background: linear-gradient(135deg, #ffffff, #f9fbff);
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
  position: relative;
  overflow: hidden;
}

.vote-card::before {
  content: '';
  position: absolute;
  inset: 0;
  background: radial-gradient(circle at top left, rgba(64, 158, 255, 0.14), transparent 55%);
  opacity: 0;
  transition: opacity 0.2s ease;
  pointer-events: none;
}

.vote-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 26px rgba(15, 35, 95, 0.08);
  border-color: rgba(64, 158, 255, 0.25);
}

.vote-card:hover::before {
  opacity: 1;
}

.vote-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 8px;
}

.vote-title {
  font-weight: 700;
  color: #303133;
  line-height: 1.3;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.vote-meta {
  margin-top: 10px;
  display: flex;
  align-items: center;
  gap: 10px;
  color: #909399;
  font-size: 12px;
}

.time {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.countdown {
  margin-top: 10px;
  font-size: 12px;
  color: #606266;
  background: rgba(64, 158, 255, 0.08);
  padding: 6px 10px;
  border-radius: 10px;
}

.vote-actions {
  margin-top: 10px;
  text-align: right;
}

.pager {
  margin-top: 16px;
  text-align: right;
}

@keyframes fade-in-up {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>

