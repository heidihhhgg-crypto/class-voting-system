<template>
  <div class="page-container" v-loading="loading">
    <el-card v-if="vote">
      <template #header>
        <div class="header">
          <div>
            <div class="title">
              {{ vote.title }}
              <el-tag size="small" :type="statusType(vote.status, vote)" style="margin-left: 8px">
                {{ statusText(vote.status, vote) }}
              </el-tag>
            </div>
            <div class="sub">
              {{ formatTime(vote.startTime) }} ~ {{ formatTime(vote.endTime) }}
              <span v-if="countdownText(vote)"> · {{ countdownText(vote) }}</span>
            </div>
          </div>
          <div class="meta">
            <el-tag type="info">{{ vote.type === 1 ? '单选' : '多选' }}</el-tag>
            <el-button size="small" @click="goBigScreen">投票大屏</el-button>
            <el-button size="small" @click="onExport">导出Excel</el-button>
          </div>
        </div>
      </template>

      <div class="content">
        <div class="desc" v-if="vote.description">
          {{ vote.description }}
        </div>

        <el-card class="progress-card" shadow="never">
          <div class="progress-top">
            <div class="progress-title">投票进度</div>
            <div class="progress-sub">{{ votedCount }}/{{ totalCount }} 人已参与</div>
          </div>
          <el-progress :percentage="participationRate" :stroke-width="10" />
        </el-card>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-card shadow="never" class="inner-card">
              <template #header>评比项</template>
              <template v-if="canVote">
                <el-checkbox-group v-model="selected" :max="vote.type === 1 ? 1 : undefined">
                  <div
                    v-for="item in sortedItems"
                    :key="item.id"
                    class="item-row"
                    :class="{ 'is-my-choice': myChoiceIds.includes(item.id) }"
                  >
                    <el-checkbox :label="item.id" class="item-checkbox" />
                    <div class="item-main">
                      <div class="item-title">
                        <span v-if="rankMap[item.id]">第 {{ rankMap[item.id] }} 名 · </span>
                        {{ item.title }}
                      </div>
                      <div class="item-desc" v-if="item.description">{{ item.description }}</div>
                      <div class="item-bar" v-if="resultMap[item.id] && canSeeResult">
                        <el-progress
                          :percentage="resultMap[item.id].rate"
                          :stroke-width="8"
                          :show-text="false"
                        />
                        <div class="item-bar-text">
                          {{ resultMap[item.id].count }} 票 · {{ resultMap[item.id].rate }}%
                        </div>
                      </div>
                    </div>
                  </div>
                </el-checkbox-group>
                <div class="actions">
                  <el-button
                    type="primary"
                    :loading="submitting"
                    :disabled="!canSubmit"
                    @click="onSubmit"
                  >
                    提交投票
                  </el-button>
                  <div class="hint-text" v-if="submitHint">
                    {{ submitHint }}
                  </div>
                  <div class="captcha-block" v-if="captchaQuestion">
                    <div class="captcha-question">请完成验证码：{{ captchaQuestion }}</div>
                    <el-input
                      v-model="captchaAnswer"
                      size="small"
                      placeholder="请输入答案"
                      style="width: 240px; margin-top: 8px"
                    />
                  </div>
                </div>
              </template>
              <template v-else>
                <div class="readonly-tip">
                  当前投票未在进行中，您无法提交，仅可查看结果。
                </div>
                <div
                  v-for="item in sortedItems"
                  :key="item.id"
                  class="item-row"
                  :class="{ 'is-my-choice': myChoiceIds.includes(item.id) }"
                >
                  <div class="item-main">
                    <div class="item-title">
                      <span v-if="rankMap[item.id]">第 {{ rankMap[item.id] }} 名 · </span>
                      {{ item.title }}
                    </div>
                    <div class="item-desc" v-if="item.description">{{ item.description }}</div>
                    <div class="item-bar" v-if="resultMap[item.id] && canSeeResult">
                      <el-progress
                        :percentage="resultMap[item.id].rate"
                        :stroke-width="8"
                        :show-text="false"
                      />
                      <div class="item-bar-text">
                        {{ resultMap[item.id].count }} 票 · {{ resultMap[item.id].rate }}%
                      </div>
                    </div>
                  </div>
                </div>
              </template>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card shadow="never" class="inner-card">
              <template #header>
                <div class="result-header">
                  <span>投票结果</span>
                  <div class="result-controls">
                    <el-radio-group v-model="chartType" size="small">
                      <el-radio-button label="bar">柱状图</el-radio-button>
                      <el-radio-button label="pie">饼图</el-radio-button>
                    </el-radio-group>
                    <el-radio-group
                      v-model="chartMetric"
                      size="small"
                      style="margin-left: 8px"
                      :disabled="!canSeeResult"
                    >
                      <el-radio-button label="count">票数</el-radio-button>
                      <el-radio-button label="rate">得票率</el-radio-button>
                      <el-radio-button label="rank">排名</el-radio-button>
                    </el-radio-group>
                  </div>
                </div>
              </template>
              <div v-if="canSeeResult" ref="chartRef" class="chart"></div>
              <div v-else class="result-locked">
                老师已关闭实时结果展示，投票结束后将公开结果。
              </div>
            </el-card>
            <el-card shadow="never" class="inner-card ai-card">
              <template #header>
                <div class="ai-header">
                  <span>AI点评投票结果</span>
                  <el-button
                    size="small"
                    type="primary"
                    :loading="aiLoading"
                    :disabled="!canGenerateAi"
                    @click="generateAiReview"
                  >
                    生成点评
                  </el-button>
                </div>
              </template>
              <el-empty v-if="!aiReviewText" description="投票结束后可生成AI点评" />
              <div v-else class="ai-text">{{ aiReviewText }}</div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onBeforeUnmount, ref, watch, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { getVoteDetailApi, getVoteTokenApi, submitVoteWithAntiFraudApi, getVoteResultApi, getVoteProgressApi, exportVoteExcelUrl, aiReviewVoteApi, getAiReviewApi } from '@/utils/api'
import SockJS from 'sockjs-client'
import { Client } from '@stomp/stompjs'

interface Vote {
  id: number
  title: string
  type: number
  startTime: string
  endTime: string
  status: number
  description?: string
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
const submitting = ref(false)
const vote = ref<Vote | null>(null)
const items = ref<VoteItem[]>([])
const selected = ref<number[]>([])
const myChoiceIds = ref<number[]>([])

const chartRef = ref<HTMLDivElement | null>(null)
let chart: echarts.ECharts | null = null
let stompClient: Client | null = null
let stompSubscription: any = null
const wsConnected = ref(false)
let tickTimer: any = null

// 防刷票：匿名令牌 + 行为指纹 + 动态验证码
const voteToken = ref<string | null>(null)
const fingerprintHash = ref<string | null>(null)
const captchaQuestion = ref<string | null>(null)
const captchaAnswer = ref<string>('')

// AI点评
const aiLoading = ref(false)
const aiReviewText = ref('')
// 需求：任何时候都允许点击生成（只要已加载到投票详情）
const canGenerateAi = computed(() => !!vote.value)

const voteId = Number(route.params.id)

const goBigScreen = () => {
  router.push(`/vote/screen/${voteId}`)
}

const chartType = ref<'bar' | 'pie'>('pie')
const chartMetric = ref<'count' | 'rate' | 'rank'>('count')
const resultData = ref<ResultItem[]>([])
const votedCount = ref(0)
const totalCount = ref(0)
const timeTick = ref(Date.now())

const participationRate = computed(() => {
  if (!totalCount.value) return 0
  return Math.min(100, Math.round((votedCount.value * 10000) / totalCount.value) / 100)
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

const now = () => dayjs(timeTick.value)

const isBeforeStart = computed(() => {
  if (!vote.value) return true
  return now().isBefore(dayjs(vote.value.startTime))
})

const isAfterEnd = computed(() => {
  if (!vote.value) return false
  return now().isAfter(dayjs(vote.value.endTime))
})

const isOngoing = computed(() => {
  return !isBeforeStart.value && !isAfterEnd.value
})

// 是否可以投票
const canVote = computed(() => {
  return isOngoing.value
})

// 是否可以实时查看结果：如果老师关闭实时结果，则仅在结束后可看
const canSeeResult = computed(() => {
  if (!vote.value) return false
  if (vote.value.showRealtime) return true
  return isAfterEnd.value
})

// 提交按钮下方的提示文案
const submitHint = computed(() => {
  if (!vote.value) return ''
  if (isBeforeStart.value) return '投票尚未开始，开始后即可参与。'
  if (isAfterEnd.value) return '投票已结束，您可以查看结果。'
  return ''
})

// 按票数做排名 & 对列表和图表统一使用排序后的顺序
const sortedItems = computed(() => {
  const dataWithItem = items.value.map((it) => {
    const res = resultMap.value[it.id]
    return {
      ...it,
      count: res ? res.count : 0
    }
  })
  // 按票数从高到低，如果相同则按原顺序
  return [...dataWithItem].sort((a, b) => b.count - a.count)
})

const rankMap = computed<Record<number, number>>(() => {
  const map: Record<number, number> = {}
  sortedItems.value.forEach((it, index) => {
    map[it.id] = index + 1
  })
  return map
})

const initChart = () => {
  if (!chartRef.value) return
  chart = echarts.init(chartRef.value)
}

const renderChart = () => {
  if (!chart || !canSeeResult.value) return
  const names = sortedItems.value.map((it) => it.title)
  const total = resultData.value.reduce((sum, d) => sum + d.count, 0)
  let values: number[]
  if (chartMetric.value === 'count') {
    values = sortedItems.value.map((it) => (resultMap.value[it.id]?.count ?? 0))
  } else if (chartMetric.value === 'rate') {
    values = sortedItems.value.map((it) => {
      const cnt = resultMap.value[it.id]?.count ?? 0
      return total ? Math.round((cnt * 10000) / total) / 100 : 0
    })
  } else {
    // 排名模式下，Y 轴按名次显示（1 名、2 名...），只是视觉上的另一种视角
    values = sortedItems.value.map((_it, idx) => idx + 1)
  }

  let option: echarts.EChartsOption
  if (chartType.value === 'bar') {
    option = {
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: names },
      yAxis: { type: 'value' },
      series: [
        {
          type: 'bar',
          data: values,
          itemStyle: { color: '#409EFF' }
        }
      ]
    }
  } else {
    option = {
      tooltip: { trigger: 'item' },
      series: [
        {
          type: 'pie',
          radius: '62%',
          data: sortedItems.value.map((it) => ({
            name: it.title,
            value: resultMap.value[it.id]?.count ?? 0
          }))
        }
      ]
    }
  }
  chart.setOption(option)
}

const disconnectWs = () => {
  wsConnected.value = false
  stompSubscription = null
  stompClient?.deactivate()
  stompClient = null
}

const handleLiveMessage = (payload: any) => {
  if (!payload || payload.voteId !== voteId) return

  if (typeof payload.votedCount === 'number') votedCount.value = payload.votedCount
  if (typeof payload.totalCount === 'number') totalCount.value = payload.totalCount

  // 票数明细仅在 showRealtime 开启时下发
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
    renderChart()
  }
}

const resetCaptcha = () => {
  captchaQuestion.value = null
  captchaAnswer.value = ''
}

// 计算“轻量行为指纹”：用于设备级别限制，演示用避免复杂指纹脚本
const calcFingerprintHash = async () => {
  // 组合一些相对稳定的浏览器/设备特征
  const parts = [
    navigator.userAgent,
    navigator.language,
    // 时区字符串可比 offset 更稳定
    Intl.DateTimeFormat().resolvedOptions().timeZone,
    screen.width + 'x' + screen.height,
    screen.colorDepth,
    // platform 在不同浏览器里可能变化，但仍能用于风险识别
    (navigator as any).platform || '',
    navigator.hardwareConcurrency ? String(navigator.hardwareConcurrency) : '',
    (navigator as any).deviceMemory ? String((navigator as any).deviceMemory) : '',
    String(new Date().getTimezoneOffset())
  ]
  const raw = parts.join('|')

  if (!window.crypto?.subtle) {
    // 极端情况兜底：不要中断投票
    return raw
      .split('')
      .reduce((acc, ch) => acc + ch.charCodeAt(0).toString(16), '')
      .slice(0, 64)
  }

  const buf = await window.crypto.subtle.digest('SHA-256', new TextEncoder().encode(raw))
  const hex = Array.from(new Uint8Array(buf))
    .map((b) => b.toString(16).padStart(2, '0'))
    .join('')
  return hex
}

const ensureAntiFraudReady = async () => {
  if (!fingerprintHash.value) {
    fingerprintHash.value = await calcFingerprintHash()
  }
  if (!voteToken.value) {
    resetCaptcha()
    const res = await getVoteTokenApi(voteId)
    voteToken.value = res.token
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
      wsConnected.value = true
      stompSubscription = client.subscribe(`/topic/vote-live/${voteId}`, (msg: any) => {
        try {
          handleLiveMessage(JSON.parse(msg.body))
        } catch (e) {
          // ignore invalid message
        }
      })
    },
    onStompError: () => {
      wsConnected.value = false
    },
    debug: () => {}
  })

  stompClient = client
  client.activate()
}

const fetchDetail = async () => {
  loading.value = true
  try {
    disconnectWs()
    const res = await getVoteDetailApi(voteId)
    vote.value = res.vote
    items.value = res.items
    aiReviewText.value = ''
    // 注意：模板整体被 v-if="vote" 包裹，chartRef 只有在 vote 有值后才会渲染出来
    await nextTick()
    if (!chart) {
      initChart()
    }
    // 实时结果取决于 canSeeResult；避免在实时展示被关闭时提前拉取结果
    if (canSeeResult.value) {
      await Promise.all([fetchResult(), fetchProgress()])
    } else {
      resultData.value = []
      await fetchProgress()
    }
    // 仅在投票进行中开启实时推送
    if (isOngoing.value) {
      connectWs()
      await ensureAntiFraudReady()
    }
  } finally {
    loading.value = false
  }
}

const fetchResult = async () => {
  const data = await getVoteResultApi(voteId)
  // 按当前评比项列表对齐结果数据，为每个评比项生成一条记录，确保柱状图/饼图始终有数据可用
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
  renderChart()
}

const fetchProgress = async () => {
  const data = await getVoteProgressApi(voteId)
  votedCount.value = data.votedCount
  totalCount.value = data.totalCount
}

const statusType = (status: number, v?: Vote | null) => {
  if (v) {
    const now = dayjs()
    const start = dayjs(v.startTime)
    const end = dayjs(v.endTime)
    if (now.isBefore(start)) return 'warning'
    if (now.isBefore(end)) return 'success'
    return 'info'
  }
  if (status === 1) return 'success'
  if (status === 2) return 'info'
  return 'warning'
}

const statusText = (status: number, v?: Vote | null) => {
  if (v) {
    const now = dayjs()
    const start = dayjs(v.startTime)
    const end = dayjs(v.endTime)
    if (now.isBefore(start)) return '未开始'
    if (now.isBefore(end)) return '进行中'
    return '已结束'
  }
  if (status === 0) return '未开始'
  if (status === 1) return '进行中'
  return '已结束'
}

const formatTime = (t: string) => dayjs(t).format('YYYY-MM-DD HH:mm:ss')

const countdownText = (v: Vote) => {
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

const canSubmit = computed(() => {
  if (!vote.value) return false
  if (captchaQuestion.value) {
    return captchaAnswer.value.trim().length > 0
  }
  const now = dayjs()
  if (now.isBefore(dayjs(vote.value.startTime))) return false
  if (now.isAfter(dayjs(vote.value.endTime))) return false
  return true
})

const onSubmit = async () => {
  if (!vote.value) return
  if (selected.value.length === 0) {
    ElMessage.warning('请选择至少一个评比项')
    return
  }

  // 若尚未触发验证码，先走确认框；触发验证码后直接提交校验，避免重复确认打断体验
  if (!captchaQuestion.value) {
    await ElMessageBox.confirm('确认提交本次投票吗？提交后将无法修改。', '提示', {
      type: 'warning'
    })
  }

  await ensureAntiFraudReady()
  submitting.value = true
  try {
    const headers: Record<string, string> = {
      'X-Vote-Token': voteToken.value || '',
      'X-Fingerprint-Hash': fingerprintHash.value || ''
    }
    if (captchaQuestion.value) {
      headers['X-Captcha-Answer'] = captchaAnswer.value.trim()
    }

    await submitVoteWithAntiFraudApi(voteId, selected.value, headers)
    ElMessage.success('投票成功，谢谢参与！')
    resetCaptcha()
    voteToken.value = null
    // 优先依赖 WebSocket 推送；若 ws 尚未连上则兜底拉取一次
    if (!wsConnected.value) {
      if (canSeeResult.value) await fetchResult()
      await fetchProgress()
    }
  } catch (err: any) {
    // 423：服务端要求验证码
    if (err && err.code === 423) {
      captchaQuestion.value = err?.data?.captchaQuestion || ''
      captchaAnswer.value = ''
      return
    }
    // 424：验证码错误（页面会收到新的验证码题目）
    if (err && err.code === 424) {
      if (err?.data?.captchaQuestion) captchaQuestion.value = err.data.captchaQuestion
      captchaAnswer.value = ''
      return
    }
    throw err
  } finally {
    submitting.value = false
  }
}

const onExport = () => {
  // 直接跳转下载（需已登录，浏览器会带上当前域 cookie；我们用 token header 的话可改为 XHR blob）
  window.open(exportVoteExcelUrl(voteId), '_blank')
}

const onResize = () => chart?.resize()

onMounted(async () => {
  await fetchDetail()
  window.addEventListener('resize', onResize)
  // 刷新时间状态：用于自动从“未开始/进行中/已结束”切换展示
  tickTimer = setInterval(() => {
    timeTick.value = Date.now()
  }, 1000)
})

onBeforeUnmount(() => {
  chart?.dispose()
  chart = null
  window.removeEventListener('resize', onResize)
  if (tickTimer) clearInterval(tickTimer)
  disconnectWs()
})

watch(
  () => route.params.id,
  async () => {
    await fetchDetail()
  }
)

// 投票结束后如果老师关闭了实时结果展示，则补拉取一次最终结果
watch(canSeeResult, async (v) => {
  if (!v) return
  if (resultData.value.length > 0) return
  await nextTick()
  if (!chart) initChart()
  await fetchResult()
})

watch(isOngoing, async (v) => {
  if (v) {
    if (!wsConnected.value) connectWs()
    // 票开始后发放令牌（如果之前没发放）
    if (!voteToken.value) {
      await ensureAntiFraudReady()
    }
  } else {
    disconnectWs()
  }
})

const loadAiReview = async () => {
  try {
    const text = await getAiReviewApi(voteId)
    if (typeof text === 'string' && text.trim().length > 0) {
      aiReviewText.value = text
    }
  } catch (e) {
    // no-op
  }
}

// 只有投票结束后，才自动加载缓存（避免进行中缓存文本误导）
watch(isAfterEnd, async (v) => {
  if (!v) return
  if (aiReviewText.value && aiReviewText.value.trim().length > 0) return
  await loadAiReview()
})

const generateAiReview = async () => {
  if (!vote.value) return
  if (!canGenerateAi.value) {
    ElMessage.info('请先加载投票信息后再生成')
    return
  }
  aiLoading.value = true
  aiReviewText.value = ''
  try {
    const text = await aiReviewVoteApi(voteId)
    aiReviewText.value = typeof text === 'string' ? text : JSON.stringify(text)
  } catch (e: any) {
    ElMessage.error(e?.message || 'AI点评生成失败')
  } finally {
    aiLoading.value = false
  }
}

watch([chartType, chartMetric], () => {
  renderChart()
})
</script>

<style scoped lang="scss">
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.title {
  font-size: 18px;
  font-weight: 600;
}

.sub {
  margin-top: 4px;
  font-size: 13px;
  color: #909399;
}

.meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.content {
  margin-top: 8px;
}

.desc {
  margin-bottom: 16px;
  color: #606266;
}

.inner-card {
  margin-bottom: 16px;
}

.item-row {
  display: flex;
  align-items: center;
  padding: 10px 0;
  transition: background-color 0.2s ease, transform 0.2s ease;
}

.item-row.is-my-choice {
  background: rgba(64, 158, 255, 0.06);
  border-radius: 8px;
  transform: translateY(-1px);
}

.item-main {
  flex: 1;
  margin-left: 10px;
}

.item-checkbox :deep(.el-checkbox__label) {
  display: none;
}

.item-title {
  font-weight: 500;
}

.item-desc {
  font-size: 12px;
  color: #909399;
}

.actions {
  margin-top: 16px;
  text-align: right;
}

.progress-card {
  margin-bottom: 16px;
  border-radius: 14px;
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.10), rgba(230, 162, 60, 0.10));
}

.progress-top {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 8px;
}

.progress-title {
  font-weight: 700;
}

.progress-sub {
  color: #909399;
  font-size: 12px;
}

.result-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.result-controls {
  display: flex;
  align-items: center;
}

.item-bar {
  margin-top: 8px;
}

.item-bar-text {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
}

.chart {
  width: 100%;
  height: 320px;
  animation: fade-in-up 0.3s ease-out;
}

.result-locked {
  height: 320px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 13px;
}

.readonly-tip {
  margin-bottom: 8px;
  font-size: 13px;
  color: #909399;
}

.hint-text {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

.captcha-block {
  margin-top: 10px;
}

.captcha-question {
  font-size: 12px;
  color: #909399;
}

.ai-card {
  margin-top: 16px;
}

.ai-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  width: 100%;
}

.ai-text {
  white-space: pre-wrap;
  line-height: 1.7;
  color: #303133;
  font-size: 13px;
}

@keyframes fade-in-up {
  from {
    opacity: 0;
    transform: translateY(6px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>

