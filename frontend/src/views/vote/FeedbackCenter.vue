<template>
  <div class="page-container">
    <el-row :gutter="12">
      <el-col :span="10">
        <el-card shadow="never">
          <template #header>学生反馈</template>
          <el-form label-width="90px">
            <el-form-item label="关联投票">
              <el-select v-model="form.voteId" placeholder="请选择投票" style="width: 100%">
                <el-option v-for="v in voteOptions" :key="v.id" :label="v.title" :value="v.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="反馈内容">
              <el-input
                v-model="form.content"
                type="textarea"
                :rows="5"
                maxlength="300"
                show-word-limit
                placeholder="请输入你对投票过程、公示结果或系统体验的反馈"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitting" @click="onSubmit">提交反馈</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      <el-col :span="14">
        <el-card shadow="never">
          <template #header>反馈词云（ECharts）</template>
          <div ref="wordRef" class="chart"></div>
          <div class="empty-tip" v-if="wordData.length === 0">暂无有效关键词，提交反馈后自动生成</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" style="margin-top: 12px">
      <template #header>
        <div class="table-head">
          <span>反馈记录</span>
          <el-button size="small" @click="onExport">导出 Excel</el-button>
        </div>
      </template>
      <el-table :data="records" v-loading="tableLoading" stripe>
        <el-table-column prop="voteTitle" label="关联投票" min-width="180" />
        <el-table-column prop="content" label="反馈内容" min-width="280" />
        <el-table-column prop="userName" label="提交人" width="120" />
        <el-table-column label="提交时间" width="180">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column v-if="isAdmin" label="操作" width="100">
          <template #default="{ row }">
            <el-button type="danger" text @click="onDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          background
          layout="prev, pager, next, total"
          :total="total"
          :current-page="pageNum"
          :page-size="pageSize"
          @current-change="onPageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import dayjs from 'dayjs'
import * as echarts from 'echarts'
import 'echarts-wordcloud'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import {
  adminVoteListApi,
  getTeacherVoteListApi,
  getVoteListApi,
  getVoteFeedbackListApi,
  getVoteFeedbackWordCloudApi,
  submitVoteFeedbackApi,
  deleteVoteFeedbackApi
} from '@/utils/api'

const userStore = useUserStore()
const voteOptions = ref<any[]>([])
const records = ref<any[]>([])
const wordData = ref<{ name: string; value: number }[]>([])
const wordRef = ref<HTMLDivElement | null>(null)
let chart: echarts.ECharts | null = null
const submitting = ref(false)
const tableLoading = ref(false)
const pageNum = ref(1)
const pageSize = ref(20)
const total = ref(0)
const isAdmin = computed(() => userStore.userInfo?.role === 3)

const form = reactive({
  voteId: undefined as number | undefined,
  content: ''
})

const formatTime = (v: string) => dayjs(v).format('YYYY-MM-DD HH:mm:ss')

const loadVotes = async () => {
  const user = userStore.userInfo
  if (!user) return
  if (user.role === 3) {
    const res = await adminVoteListApi({ pageNum: 1, pageSize: 100 })
    voteOptions.value = res.list || []
    return
  }
  if (user.role === 2) {
    const res = await getTeacherVoteListApi({ pageNum: 1, pageSize: 100 })
    voteOptions.value = res.list || []
    return
  }
  if (user.classId) {
    const res = await getVoteListApi({ classId: user.classId, pageNum: 1, pageSize: 100 })
    voteOptions.value = res.list || []
  }
}

const renderWordCloud = async () => {
  await nextTick()
  if (!wordRef.value) return
  if (!chart) chart = echarts.init(wordRef.value)
  chart.setOption({
    tooltip: { show: true },
    series: [
      {
        type: 'wordCloud',
        shape: 'circle',
        left: 'center',
        top: 'center',
        width: '100%',
        height: '100%',
        sizeRange: [16, 52],
        rotationRange: [-30, 30],
        gridSize: 10,
        drawOutOfBound: false,
        textStyle: {
          color: () => {
            const colors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399']
            return colors[Math.floor(Math.random() * colors.length)]
          }
        },
        data: wordData.value
      } as any
    ]
  })
}

const reloadFeedback = async () => {
  tableLoading.value = true
  try {
    const [listRes, wc] = await Promise.all([
      getVoteFeedbackListApi({
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }),
      getVoteFeedbackWordCloudApi()
    ])
    records.value = listRes.list || []
    total.value = listRes.total ?? 0
    const arr = Array.isArray(wc) ? wc : []
    wordData.value = arr.map((w: any) => ({ name: w.name, value: w.value }))
    await renderWordCloud()
  } finally {
    tableLoading.value = false
  }
}

const onPageChange = (p: number) => {
  pageNum.value = p
  reloadFeedback()
}

const onSubmit = async () => {
  if (!form.voteId) {
    ElMessage.warning('请先选择关联投票')
    return
  }
  const content = form.content.trim()
  if (!content) {
    ElMessage.warning('请输入反馈内容')
    return
  }
  submitting.value = true
  try {
    await submitVoteFeedbackApi({ voteId: form.voteId, content })
    form.content = ''
    ElMessage.success('反馈提交成功')
    pageNum.value = 1
    await reloadFeedback()
  } finally {
    submitting.value = false
  }
}

const onDelete = async (id: number) => {
  await ElMessageBox.confirm('确认删除该反馈记录吗？', '提示', { type: 'warning' })
  await deleteVoteFeedbackApi(id)
  ElMessage.success('删除成功')
  await reloadFeedback()
}

const onExport = async () => {
  try {
    const token = userStore.token
    const res = await fetch('/api/vote/feedback/export', {
      method: 'GET',
      headers: token ? { Authorization: token } : {}
    })
    if (!res.ok) {
      throw new Error('导出失败')
    }
    const blob = await res.blob()
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = 'vote_feedback.xlsx'
    a.click()
    URL.revokeObjectURL(url)
  } catch (e) {
    ElMessage.error('导出失败')
  }
}

const onResize = () => chart?.resize()

onMounted(async () => {
  if (!userStore.userInfo) {
    await userStore.fetchMe()
  }
  await loadVotes()
  if (voteOptions.value.length) {
    form.voteId = voteOptions.value[0].id
  }
  await reloadFeedback()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  chart?.dispose()
  chart = null
})
</script>

<style scoped lang="scss">
.chart {
  width: 100%;
  height: 320px;
}
.empty-tip {
  margin-top: 6px;
  color: #909399;
  font-size: 12px;
}
.pager {
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;
}
.table-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
