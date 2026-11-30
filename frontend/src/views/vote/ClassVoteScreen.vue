<template>
  <div class="page-container" v-loading="loading">
    <el-card shadow="never">
      <template #header>
        <div class="head">
          <span>班级投票大屏（趋势与参与率）</span>
          <el-button size="small" @click="loadData">刷新</el-button>
        </div>
      </template>
      <el-row :gutter="12">
        <el-col :span="8">
          <div class="kpi">
            <div class="kpi-title">近30天投票总数</div>
            <div class="kpi-value">{{ summary.totalVotes }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="kpi">
            <div class="kpi-title">平均参与率</div>
            <div class="kpi-value">{{ summary.avgRate }}%</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="kpi">
            <div class="kpi-title">最高参与率</div>
            <div class="kpi-value">{{ summary.maxRate }}%</div>
          </div>
        </el-col>
      </el-row>
      <el-row :gutter="12" style="margin-top: 12px">
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>投票趋势（按结束日期）</template>
            <div ref="trendRef" class="chart"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>各投票参与率</template>
            <div ref="rateRef" class="chart"></div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import * as echarts from 'echarts'
import { useUserStore } from '@/store/user'
import { getVoteSummaryClassScreenApi } from '@/utils/api'

const userStore = useUserStore()
const loading = ref(false)
const trendRef = ref<HTMLDivElement | null>(null)
const rateRef = ref<HTMLDivElement | null>(null)
let trendChart: echarts.ECharts | null = null
let rateChart: echarts.ECharts | null = null
const summary = reactive({
  totalVotes: 0,
  avgRate: 0,
  maxRate: 0
})

const renderCharts = async (payload: any) => {
  await nextTick()
  if (!trendRef.value || !rateRef.value) return
  if (!trendChart) trendChart = echarts.init(trendRef.value)
  if (!rateChart) rateChart = echarts.init(rateRef.value)

  const trendDates = payload.trendDates || []
  const trendCounts = payload.trendCounts || []
  const rows = payload.participationRows || []

  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: trendDates },
    yAxis: { type: 'value' },
    series: [
      {
        type: 'line',
        smooth: true,
        data: trendCounts,
        itemStyle: { color: '#409EFF' }
      }
    ]
  })

  rateChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'value', max: 100 },
    yAxis: {
      type: 'category',
      data: rows.map((r: any) => r.title),
      axisLabel: { width: 180, overflow: 'truncate' }
    },
    series: [{ type: 'bar', data: rows.map((r: any) => r.rate), itemStyle: { color: '#67C23A' } }]
  })
}

const loadData = async () => {
  loading.value = true
  try {
    const data = await getVoteSummaryClassScreenApi()
    summary.totalVotes = data?.totalVotes ?? 0
    summary.avgRate = data?.avgRate ?? 0
    summary.maxRate = data?.maxRate ?? 0
    await renderCharts(data || {})
  } finally {
    loading.value = false
  }
}

const onResize = () => {
  trendChart?.resize()
  rateChart?.resize()
}

onMounted(async () => {
  if (!userStore.userInfo) {
    await userStore.fetchMe()
  }
  await loadData()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  trendChart?.dispose()
  rateChart?.dispose()
  trendChart = null
  rateChart = null
})
</script>

<style scoped lang="scss">
.head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 700;
}
.kpi {
  padding: 12px;
  border-radius: 12px;
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.1), rgba(103, 194, 58, 0.1));
}
.kpi-title {
  color: #909399;
  font-size: 13px;
}
.kpi-value {
  margin-top: 8px;
  font-size: 24px;
  font-weight: 800;
}
.chart {
  width: 100%;
  height: 360px;
}
</style>
