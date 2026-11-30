<template>
  <div class="screen" v-loading="loading">
    <div class="topbar" v-if="vote">
      <div class="left">
        <div class="title">{{ vote.title }}</div>
        <div class="sub">
          {{ formatTime(vote.startTime) }} ~ {{ formatTime(vote.endTime) }}
          <span v-if="countdownText(vote)"> · {{ countdownText(vote) }}</span>
        </div>
      </div>
      <div class="right">
        <el-button size="small" @click="goBack">返回</el-button>
      </div>
    </div>

    <div v-if="vote" class="content">
      <div class="kpis">
        <div class="kpi">
          <div class="kpi-label">投票进度</div>
          <div class="kpi-value">{{ votedCount }}/{{ totalCount }} 人已参与</div>
          <el-progress :percentage="participationRate" :stroke-width="10" />
        </div>
        <div class="kpi">
          <div class="kpi-label">展示规则</div>
          <div class="kpi-hint">
            {{ canSeeResult ? '实时票数已开启' : '老师已关闭实时票数展示（投票结束后公开）' }}
          </div>
        </div>
      </div>

      <div class="charts" :class="{ locked: !canSeeResult }">
        <div class="chart-card">
          <div class="chart-title">票数跳动（当前计数）</div>
          <div ref="barRef" class="chart"></div>
        </div>
        <div class="chart-card">
          <div class="chart-title">占比动态图（得票率）</div>
          <div ref="pieRef" class="chart"></div>
        </div>
        <div class="chart-card">
          <div class="chart-title">投票趋势分析（近20分钟）</div>
          <div ref="lineRef" class="chart"></div>
        </div>
      </div>

      <div class="locked" v-if="!canSeeResult">
        投票未开启实时展示，请耐心等待投票结束后查看结果。
      </div>

      <div class="anomaly-section" v-if="canSeeResult">
        <div class="items-title">异常投票检测</div>
        <el-empty v-if="anomalies.length === 0" description="未检测到明显异常投票" />
        <div v-else class="anomaly-list">
          <div v-for="a in anomalies" :key="a.type + '-' + a.itemId + '-' + a.bucketStartTime" class="anomaly-row">
            <div class="anomaly-left">
              <span class="anomaly-type">{{ a.type }}</span>
              <span class="anomaly-item">{{ a.itemTitle || '-' }}</span>
            </div>
            <div class="anomaly-mid">
              {{ formatTimeFromMs(a.bucketStartTime) }} ~ {{ formatTimeFromMs(a.bucketEndTime) }}
            </div>
            <div class="anomaly-right">
              风险分：{{ a.score }}
            </div>
            <div class="anomaly-reason">{{ a.reason }}</div>
          </div>
        </div>
      </div>

      <div class="ai-section" v-if="canSeeResult">
        <div class="items-title">AI点评</div>
        <div class="ai-controls">
          <el-button
            type="primary"
            size="small"
            :loading="aiLoading"
            :disabled="!canGenerateAi"
            @click="generateAiReview"
          >
            生成AI点评
          </el-button>
        </div>
        <el-empty v-if="!aiReviewText" description="点击按钮生成点评" />
        <div v-else class="ai-text">{{ aiReviewText }}</div>
      </div>

      <div class="items" v-if="canSeeResult">
        <div class="items-title">实时排名</div>
        <div v-for="it in sortedItems" :key="it.id" class="item-row">
          <div class="item-left">
            <span class="rank" v-if="rankMap[it.id]">第 {{ rankMap[it.id] }} 名</span>
            <span class="name">{{ it.title }}</span>
          </div>
          <el-progress
            class="item-progress"
            :percentage="resultMap[it.id]?.rate ?? 0"
            :stroke-width="8"
            :show-text="false"
          />
          <div class="item-right">
            {{ resultMap[it.id]?.count ?? 0 }} 票 · {{ resultMap[it.id]?.rate ?? 0 }}%
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, nextTick, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import { aiReviewVoteApi, getAiReviewApi, getVoteAnalysisApi, getVoteDetailApi, getVoteProgressApi, getVoteResultApi } from '@/utils/api'
import { ElMessage } from 'element-plus'
import SockJS from 'sockjs-client'
import { Client } from '@stomp/stompjs'
import { useUserStore } from '@/store/user'

interface Vote {
  id: number
  title: string
  type: number
  startTime: string
  endTime: string
  status: number
  description?: string
  showRealtime?: boolean
}

interface VoteItem {
  id: number
  title: string
  description?: string
  coverUrl?: string
}

interface ResultItem {
  itemId: number
  title: string
  count: number
}

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const vote = ref<any>(null)
const items = ref<VoteItem[]>([])
const votedCount = ref(0)
const totalCount = ref(0)
const resultData = ref<ResultItem[]>([])

const barRef = ref<HTMLDivElement | null>(null)
const pieRef = ref<HTMLDivElement | null>(null)
const lineRef = ref<HTMLDivElement | null>(null)

let barChart: echarts.ECharts | null = null
let pieChart: echarts.ECharts | null = null
let lineChart: echarts.ECharts | null = null

let stompClient: Client | null = null
let tickTimer: any = null

const trend = ref<any>(null)
const anomalies = ref<any[]>([])
const aiLoading = ref(false)
const aiReviewText = ref('')

const voteId = Number(route.params.id)

const participationRate = computed(() => {
  if (!totalCount.value) return 0
  return Math.min(100, Math.round((votedCount.value * 10000) / totalCount.value) / 100)
})

const timeTick = ref(Date.now())
const now = () => dayjs(timeTick.value)

const isBeforeStart = computed(() => {
  if (!vote.value) return true
  return now().isBefore(dayjs(vote.value.startTime))
})

const isAfterEnd = computed(() => {
  if (!vote.value) return false
  return now().isAfter(dayjs(vote.value.endTime))
})

const isOngoing = computed(() => !isBeforeStart.value && !isAfterEnd.value)

// 与 VoteDetail 保持一致：showRealtime 开启则投票过程中可看
const canSeeResult = computed(() => {
  if (!vote.value) return false
  if (vote.value.showRealtime) return true
  return isAfterEnd.value
})

const renderCharts = () => {
  if (!barChart || !pieChart) return

  const sorted = sortedItems.value
  const total = resultData.value.reduce((sum, d) => sum + d.count, 0)
  const names = sorted.map((it) => it.title)
  const counts = sorted.map((it) => resultMap.value[it.id]?.count ?? 0)

  const pieData = sorted.map((it) => ({
    name: it.title,
    value: resultMap.value[it.id]?.count ?? 0
  }))

  barChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: names },
    yAxis: { type: 'value' },
    series: [
      {
        type: 'bar',
        data: counts,
        itemStyle: { color: '#409EFF' },
        animationDurationUpdate: 600
      }
    ]
  })

  pieChart.setOption({
    tooltip: { trigger: 'item' },
    series: [
      {
        type: 'pie',
        radius: '62%',
        data: pieData,
        animationDurationUpdate: 600
      }
    ]
  })
}

const renderTrendChart = () => {
  if (!lineChart) return
  const t = trend.value
  if (!t || !Array.isArray(t.bucketTimes)) return

  const bucketTimes: number[] = t.bucketTimes
  const categories = bucketTimes.map((ms) => dayjs(ms).format('HH:mm:ss'))
  const totalCounts: number[] = Array.isArray(t.totalCounts) ? t.totalCounts : []

  const series: any[] = []
  if (totalCounts.length === categories.length) {
    series.push({
      name: '总投票量',
      type: 'line',
      data: totalCounts,
      smooth: true,
      showSymbol: false,
      lineStyle: { type: 'dashed', width: 2, color: '#909399' }
    })
  }

  const itemSeries = Array.isArray(t.itemSeries) ? t.itemSeries : []
  for (const s of itemSeries) {
    series.push({
      name: s.title || '-',
      type: 'line',
      data: Array.isArray(s.values) ? s.values : [],
      smooth: true,
      showSymbol: false
    })
  }

  lineChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 0 },
    xAxis: { type: 'category', data: categories },
    yAxis: { type: 'value' },
    series
  })
}

const sortedItems = computed(() => {
  const map: Record<number, { count: number }> = {}
  resultData.value.forEach((d) => {
    map[d.itemId] = { count: d.count }
  })

  const dataWithItem = items.value.map((it) => ({
    ...it,
    count: map[it.id]?.count ?? 0
  }))

  return [...dataWithItem].sort((a, b) => (b as any).count - (a as any).count)
})

const resultMap = computed(() => {
  const total = resultData.value.reduce((sum, d) => sum + d.count, 0)
  const map: Record<number, { count: number; rate: number }> = {}
  for (const r of resultData.value) {
    const rate = total ? Math.round((r.count * 10000) / total) / 100 : 0
    map[r.itemId] = { count: r.count, rate }
  }
  return map
})

const rankMap = computed<Record<number, number>>(() => {
  const map: Record<number, number> = {}
  sortedItems.value.forEach((it: any, index) => {
    map[it.id] = index + 1
  })
  return map
})

const disconnectWs = () => {
  stompClient?.deactivate()
  stompClient = null
}

const handleLiveMessage = (payload: any) => {
  if (!payload || payload.voteId !== voteId) return

  if (typeof payload.votedCount === 'number') votedCount.value = payload.votedCount
  if (typeof payload.totalCount === 'number') totalCount.value = payload.totalCount

  if (payload && payload.trend) {
    trend.value = payload.trend
    renderTrendChart()
  }
  if (payload && Array.isArray(payload.anomalies)) {
    anomalies.value = payload.anomalies
  }

  if (canSeeResult.value && Array.isArray(payload.itemCounts)) {
    const countMap = new Map<number, number>()
    payload.itemCounts.forEach((d: any) => {
      countMap.set(Number(d.itemId), Number(d.count || 0))
    })
    resultData.value = items.value.map((it) => ({
      itemId: it.id,
      title: it.title,
      count: countMap.get(it.id) ?? 0
    }))
    renderCharts()
  }
}

const connectWs = () => {
  disconnectWs()

  const token = userStore.token
  const client = new Client({
    webSocketFactory: () => new SockJS('/ws') as any,
    connectHeaders: token ? { Authorization: token } : {},
    reconnectDelay: 5000,
    onConnect: () => {
      client.subscribe(`/topic/vote-live/${voteId}`, (msg: any) => {
        try {
          handleLiveMessage(JSON.parse(msg.body))
        } catch (e) {
          // ignore
        }
      })
    },
    onStompError: () => {},
    debug: () => {}
  })

  stompClient = client
  client.activate()
}

const initCharts = () => {
  if (barRef.value) barChart = echarts.init(barRef.value)
  if (pieRef.value) pieChart = echarts.init(pieRef.value)
  if (lineRef.value) lineChart = echarts.init(lineRef.value)
}

const fetchResult = async () => {
  const data = await getVoteResultApi(voteId)
  const countMap = new Map<number, number>()
  if (Array.isArray(data)) {
    data.forEach((d: any) => {
      countMap.set(d.itemId, Number(d.count || 0))
    })
  }

  resultData.value = items.value.map((it) => ({
    itemId: it.id,
    title: it.title,
    count: countMap.get(it.id) ?? 0
  }))

  if (canSeeResult.value) {
    renderCharts()
  }
}

const fetchProgress = async () => {
  const data = await getVoteProgressApi(voteId)
  votedCount.value = data.votedCount
  totalCount.value = data.totalCount
}

const fetchAnalysis = async () => {
  const stats = await getVoteAnalysisApi(voteId)
  if (stats && stats.trend) {
    trend.value = stats.trend
    renderTrendChart()
  }
  if (stats && Array.isArray(stats.anomalies)) {
    anomalies.value = stats.anomalies
  }
}

// 需求：任何时候都允许点击生成（只要已加载到投票大屏信息）
const canGenerateAi = computed(() => !!vote.value)

const generateAiReview = async () => {
  if (!canGenerateAi.value) {
    ElMessage.info('请先加载投票信息后再生成')
    return
  }
  aiLoading.value = true
  aiReviewText.value = ''
  try {
    const text = await aiReviewVoteApi(voteId)
    aiReviewText.value = typeof text === 'string' ? text : JSON.stringify(text)
  } finally {
    aiLoading.value = false
  }
}

const loadAiReview = async () => {
  try {
    const text = await getAiReviewApi(voteId)
    if (typeof text === 'string' && text.trim().length > 0) {
      aiReviewText.value = text
    }
  } catch (e) {
    // ignore：没有缓存或读取失败就不展示
  }
}

const fetchDetail = async () => {
  loading.value = true
  try {
    disconnectWs()
    const res = await getVoteDetailApi(voteId)
    vote.value = res.vote
    items.value = res.items
    await nextTick()
    initCharts()
    if (canSeeResult.value) {
      await Promise.all([fetchResult(), fetchProgress()])
      await fetchAnalysis()
    } else {
      resultData.value = []
      await fetchProgress()
    }
    if (isAfterEnd.value) {
      await loadAiReview()
    }
    if (isOngoing.value) connectWs()
  } finally {
    loading.value = false
  }
}

// 投票结束后如果老师关闭了实时结果展示，则补拉取一次最终结果
watch(canSeeResult, async (v) => {
  if (!v) return
  if (resultData.value.length === 0) {
    await fetchResult()
  }
  if (!trend.value || !Array.isArray(trend.value.bucketTimes) || trend.value.bucketTimes.length === 0) {
    await fetchAnalysis()
  }
})

// 只有投票结束后才自动展示缓存（避免进行中缓存误导）
watch(isAfterEnd, async (v) => {
  if (!v) return
  if (aiReviewText.value && aiReviewText.value.trim().length > 0) return
  await loadAiReview()
})

watch(isOngoing, (v) => {
  if (v) {
    if (!stompClient) connectWs()
  } else {
    disconnectWs()
  }
})

const onResize = () => {
  barChart?.resize()
  pieChart?.resize()
  lineChart?.resize()
}

const goBack = () => {
  router.back()
}

const formatTime = (t: string) => dayjs(t).format('YYYY-MM-DD HH:mm:ss')

const formatTimeFromMs = (ms: number) => dayjs(ms).format('YYYY-MM-DD HH:mm:ss')

const countdownText = (v: any) => {
  const now = dayjs()
  const start = dayjs(v.startTime)
  const end = dayjs(v.endTime)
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

onMounted(async () => {
  window.addEventListener('resize', onResize)
  // 刷新时间状态：用于自动从“未开始/进行中/已结束”切换展示
  tickTimer = setInterval(() => {
    timeTick.value = Date.now()
  }, 1000)
  await fetchDetail()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  disconnectWs()
  if (tickTimer) clearInterval(tickTimer)
  barChart?.dispose()
  pieChart?.dispose()
  lineChart?.dispose()
  barChart = null
  pieChart = null
  lineChart = null
})
</script>

<style scoped lang="scss">
.screen {
  padding: 12px;
}

.topbar {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 12px;
  padding: 14px 16px;
  background: linear-gradient(90deg, rgba(64, 158, 255, 0.18), rgba(230, 162, 60, 0.14));
  border-radius: 16px;
}

.title {
  font-size: 20px;
  font-weight: 800;
}

.sub {
  margin-top: 6px;
  color: #909399;
  font-size: 13px;
}

.content {
  padding: 12px;
  background: #ffffff;
  border-radius: 16px;
}

.kpis {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 12px;
  margin-bottom: 12px;
}

.kpi {
  padding: 12px;
  border-radius: 14px;
  border: 1px solid rgba(0, 0, 0, 0.03);
}

.kpi-label {
  font-weight: 700;
  color: #303133;
  margin-bottom: 6px;
}

.kpi-value {
  font-size: 18px;
  font-weight: 800;
}

.kpi-hint {
  margin-top: 6px;
  color: #909399;
  font-size: 13px;
}

.charts {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 12px;
}

.chart-card {
  padding: 12px;
  border-radius: 14px;
  border: 1px solid rgba(0, 0, 0, 0.03);
  min-height: 420px;
}

.chart-title {
  font-weight: 700;
  margin-bottom: 8px;
  color: #303133;
}

.chart {
  width: 100%;
  height: 380px;
}

.locked {
  padding: 12px;
  color: #909399;
  font-size: 14px;
}

.items {
  margin-top: 8px;
}

.items-title {
  font-weight: 700;
  margin-bottom: 8px;
}

.item-row {
  display: grid;
  grid-template-columns: 240px 1fr 160px;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px dashed rgba(0, 0, 0, 0.06);
}

.item-left {
  display: flex;
  gap: 10px;
  align-items: center;
}

.rank {
  color: #409eff;
  font-weight: 800;
}

.name {
  font-weight: 700;
}

.item-progress {
  width: 100%;
}

.item-right {
  text-align: right;
  color: #909399;
  font-size: 13px;
}

.anomaly-section {
  margin-top: 12px;
  padding: 12px;
  background: #ffffff;
  border-radius: 16px;
  border: 1px solid rgba(0, 0, 0, 0.03);
}

.anomaly-list {
  margin-top: 8px;
}

.anomaly-row {
  padding: 10px 0;
  border-bottom: 1px dashed rgba(0, 0, 0, 0.06);
  display: grid;
  grid-template-columns: 200px 1fr 140px;
  gap: 12px;
  align-items: start;
}

.anomaly-row:last-child {
  border-bottom: none;
}

.anomaly-left {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.anomaly-type {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: fit-content;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  color: #fff;
  background: rgba(245, 108, 108, 0.95);
}

.anomaly-item {
  color: #303133;
  font-weight: 700;
}

.anomaly-mid {
  color: #909399;
  font-size: 13px;
}

.anomaly-right {
  text-align: right;
  color: #909399;
  font-size: 13px;
}

.anomaly-reason {
  grid-column: 1 / -1;
  color: #606266;
  font-size: 13px;
  margin-top: 6px;
}

.ai-section {
  margin-top: 12px;
  padding: 12px;
  background: #ffffff;
  border-radius: 16px;
  border: 1px solid rgba(0, 0, 0, 0.03);
}

.ai-controls {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 8px;
  margin-bottom: 6px;
}

.ai-hint {
  color: #909399;
  font-size: 13px;
}

.ai-text {
  margin-top: 10px;
  color: #303133;
  font-size: 13px;
  line-height: 1.7;
  white-space: pre-wrap;
}

@media (max-width: 1100px) {
  .kpis {
    grid-template-columns: 1fr;
  }
  .charts {
    grid-template-columns: 1fr;
  }
  .item-row {
    grid-template-columns: 1fr;
  }
}
</style>

