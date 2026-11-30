<template>
  <div class="page-container">
    <el-row :gutter="16">
      <el-col :span="8">
        <el-card class="kpi" shadow="hover">
          <div class="kpi-title">我的角色</div>
          <div class="kpi-value">{{ roleText }}</div>
          <div class="kpi-sub">欢迎回来，{{ userStore.userInfo?.name }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="kpi" shadow="hover">
          <div class="kpi-title">快捷入口</div>
          <div class="quick">
            <el-button type="primary" @click="go('/vote/list')">进入投票</el-button>
            <el-button @click="go('/user/center')">个人中心</el-button>
          </div>
          <div class="kpi-sub" v-if="userStore.userInfo?.role === 2">班主任可创建并管理投票</div>
          <div class="kpi-sub" v-else-if="userStore.userInfo?.role === 3">管理员可管理班级与全校投票</div>
          <div class="kpi-sub" v-else>学生可参与投票并查看结果</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="kpi" shadow="hover">
          <div class="kpi-title">当前班级</div>
          <div class="kpi-value">{{ userStore.userInfo?.classId || '—' }}</div>
          <div class="kpi-sub">（后续可在这里展示班级名称/人数/参与率）</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="panel" shadow="never">
      <template #header>
        <div class="panel-title">推荐操作</div>
      </template>
      <el-row :gutter="12">
        <el-col :span="6">
          <el-card class="action" shadow="hover" @click="go('/vote/list')">
            <div class="action-title">投票广场</div>
            <div class="action-sub">查看本班投票、倒计时与状态</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="action" shadow="hover" @click="go('/vote/feedback')">
            <div class="action-title">学生反馈词云</div>
            <div class="action-sub">提交反馈并自动生成关键词词云</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="action" shadow="hover" @click="go('/vote/archive')">
            <div class="action-title">历史归档公示</div>
            <div class="action-sub">查看历史投票结果与公示摘要</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="action" shadow="hover" @click="go('/vote/honor')">
            <div class="action-title">荣誉证书排名</div>
            <div class="action-sub">按历史得票累计生成荣誉排名</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="action" shadow="hover" @click="go('/vote/class-screen')">
            <div class="action-title">班级投票大屏</div>
            <div class="action-sub">查看趋势与参与率分析</div>
          </el-card>
        </el-col>
        <el-col :span="6" v-if="userStore.userInfo?.role === 2">
          <el-card class="action" shadow="hover" @click="go('/vote/teacher')">
            <div class="action-title">发起投票</div>
            <div class="action-sub">创建/编辑/结束投票，配置规则</div>
          </el-card>
        </el-col>
        <el-col :span="6" v-if="userStore.userInfo?.role === 3">
          <el-card class="action" shadow="hover" @click="go('/admin/class')">
            <div class="action-title">班级管理</div>
            <div class="action-sub">新增班级、分配班主任</div>
          </el-card>
        </el-col>
        <el-col :span="6" v-if="userStore.userInfo?.role === 3">
          <el-card class="action" shadow="hover" @click="go('/admin/notice')">
            <div class="action-title">公告管理</div>
            <div class="action-sub">系统公告与投票消息管理</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="action" shadow="hover" @click="go('/user/center')">
            <div class="action-title">个人中心</div>
            <div class="action-sub">修改头像/密码，查看我的投票记录</div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <!-- 图表展示：首页增强 -->
    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>公告类型分布</template>
          <div ref="noticeChartRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <span v-if="userStore.userInfo?.role === 3">班级按年级分布</span>
            <span v-else>即将结束投票（剩余时间分布）</span>
          </template>
          <div v-if="userStore.userInfo?.role === 3" ref="classGradeChartRef" class="chart"></div>
          <div v-else ref="endingChartRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>系统公告</template>
          <div v-if="notices.length === 0" class="empty-text">暂无公告</div>
          <ul v-else class="notice-list">
            <li v-for="n in notices" :key="n.id" class="notice-item">
              <div class="notice-title">{{ n.title }}</div>
              <div class="notice-content">{{ n.content }}</div>
              <div class="notice-time">{{ n.createTime }}</div>
            </li>
          </ul>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>投票消息 · 即将结束</template>
          <div v-if="endingVotes.length === 0" class="empty-text">近期暂无即将结束的投票</div>
          <ul v-else class="notice-list">
            <li v-for="v in endingVotes" :key="v.id" class="notice-item">
              <div class="notice-title">{{ v.title }}</div>
              <div class="notice-content">
                截止时间：{{ v.endTime }} · 剩余 {{ v.remainingHours }} 小时
              </div>
            </li>
          </ul>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onBeforeUnmount, ref, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import dayjs from 'dayjs'
import * as echarts from 'echarts'
import { noticeListApi, getTeacherVoteListApi, getVoteListApi, adminClassListApi } from '@/utils/api'

const router = useRouter()
const userStore = useUserStore()

const notices = ref<any[]>([])
const endingVotes = ref<any[]>([])

// ECharts
const noticeChartRef = ref<HTMLDivElement | null>(null)
const classGradeChartRef = ref<HTMLDivElement | null>(null)
const endingChartRef = ref<HTMLDivElement | null>(null)

let noticeChart: echarts.ECharts | null = null
let classGradeChart: echarts.ECharts | null = null
let endingChart: echarts.ECharts | null = null

const chartDispose = () => {
  noticeChart?.dispose()
  classGradeChart?.dispose()
  endingChart?.dispose()
  noticeChart = null
  classGradeChart = null
  endingChart = null
}

const initNoticeChart = () => {
  if (!noticeChartRef.value) return
  noticeChart = echarts.init(noticeChartRef.value)
  const sysCount = notices.value.filter((n) => n.type === 1).length
  const voteCount = notices.value.filter((n) => n.type === 2).length

  noticeChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ['系统公告', '投票消息'] },
    yAxis: { type: 'value' },
    series: [
      {
        type: 'bar',
        data: [sysCount, voteCount],
        itemStyle: { color: '#409EFF' }
      }
    ]
  })
}

const initEndingChart = () => {
  if (!endingChartRef.value) return
  endingChart = echarts.init(endingChartRef.value)

  const bins = [
    { label: '0-6小时', from: 0, to: 6 },
    { label: '6-12小时', from: 6, to: 12 },
    { label: '12-24小时', from: 12, to: 24 }
  ]

  const counts = bins.map((b) =>
    endingVotes.value.filter((v) => v.remainingHours >= b.from && v.remainingHours < b.to).length
  )

  endingChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: bins.map((b) => b.label) },
    yAxis: { type: 'value' },
    series: [
      {
        type: 'bar',
        data: counts,
        itemStyle: { color: '#66b1ff' }
      }
    ]
  })
}

const initClassGradeChart = (classes: any[]) => {
  if (!classGradeChartRef.value) return
  classGradeChart = echarts.init(classGradeChartRef.value)

  const gradeMap: Record<string, number> = {}
  for (const c of classes) {
    const grade = c.grade || '未知'
    gradeMap[grade] = (gradeMap[grade] || 0) + 1
  }

  const grades = Object.keys(gradeMap)
  const values = grades.map((g) => gradeMap[g])

  classGradeChart.setOption({
    tooltip: { trigger: 'item' },
    series: [
      {
        name: '班级数量',
        type: 'pie',
        radius: '70%',
        data: grades.map((g) => ({ name: g, value: gradeMap[g] })),
        emphasis: {
          itemStyle: {
            shadowBlur: 8,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0,0,0,0.15)'
          }
        }
      }
    ]
  })
}

const loadNotices = async () => {
  const data = await noticeListApi()
  notices.value = data || []
}

const loadEndingVotes = async () => {
  if (!userStore.userInfo) {
    await userStore.fetchMe()
  }
  const user = userStore.userInfo
  if (!user) return
  const now = dayjs()
  const in24h = now.add(24, 'hour')
  let votes: any[] = []
  if (user.role === 2) {
    // 班主任：看本班投票
    const res = await getTeacherVoteListApi({ pageNum: 1, pageSize: 100 })
    votes = res.list || []
  } else if (user.role === 1 && user.classId) {
    // 学生：看本班投票
    const res = await getVoteListApi({ classId: user.classId, pageNum: 1, pageSize: 100 })
    votes = res.list || []
  }
  endingVotes.value = votes
    .filter((v) => v.status === 1) // 进行中
    .filter((v) => {
      const end = dayjs(v.endTime)
      return end.isAfter(now) && end.isBefore(in24h)
    })
    .map((v) => {
      const end = dayjs(v.endTime)
      const diffHours = end.diff(now, 'hour')
      return {
        ...v,
        remainingHours: diffHours
      }
    })
}

onMounted(async () => {
  if (!userStore.userInfo) {
    await userStore.fetchMe()
  }

  await Promise.all([loadNotices(), loadEndingVotes()])

  // Admin：额外加载班级，用于图表展示
  let adminClasses: any[] = []
  if (userStore.userInfo?.role === 3) {
    const res = await adminClassListApi({ pageNum: 1, pageSize: 200 })
    adminClasses = res?.list || []
  }

  await nextTick()
  initNoticeChart()
  if (userStore.userInfo?.role === 3) {
    initClassGradeChart(adminClasses)
  } else {
    initEndingChart()
  }
})

onBeforeUnmount(() => {
  chartDispose()
})

const roleText = computed(() => {
  const r = userStore.userInfo?.role
  if (r === 3) return '管理员'
  if (r === 2) return '班主任'
  return '学生'
})

const go = (path: string) => router.push(path)
</script>

<style scoped lang="scss">
.page-container {
  animation: fade-in-up 0.4s ease-out;
}

.kpi {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.12), rgba(230, 162, 60, 0.12));
  border-radius: 14px;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.kpi:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.06);
}

.kpi-title {
  color: #606266;
  font-size: 13px;
}

.kpi-value {
  margin-top: 10px;
  font-size: 22px;
  font-weight: 700;
  color: #303133;
}

.kpi-sub {
  margin-top: 6px;
  color: #909399;
  font-size: 12px;
}

.quick {
  margin-top: 10px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.panel {
  margin-top: 16px;
}

.panel-title {
  font-weight: 600;
}

.notice-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.notice-item {
  padding: 8px 0;
  border-bottom: 1px dashed #ebeef5;
}

.notice-item:last-child {
  border-bottom: none;
}

.notice-title {
  font-weight: 600;
  font-size: 14px;
}

.notice-content {
  margin-top: 4px;
  font-size: 12px;
  color: #606266;
}

.notice-time {
  margin-top: 2px;
  font-size: 12px;
  color: #909399;
}

.empty-text {
  font-size: 13px;
  color: #909399;
}

.action {
  cursor: pointer;
  border-radius: 14px;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.action:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.06);
}

.action-title {
  font-weight: 700;
  color: #303133;
}

.action-sub {
  margin-top: 6px;
  font-size: 12px;
  color: #909399;
}

.chart {
  width: 100%;
  height: 280px;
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

