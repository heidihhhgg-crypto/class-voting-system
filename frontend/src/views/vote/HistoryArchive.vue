<template>
  <div class="page-container">
    <el-card shadow="never">
      <template #header>
        <div class="head">
          <span>历史归档 + 结果公示</span>
        </div>
      </template>
      <el-table :data="archives" v-loading="loading" stripe>
        <el-table-column prop="title" label="投票标题" min-width="220" />
        <el-table-column label="公示状态" width="120">
          <template #default="{ row }">
            <el-tag type="success">{{ row.publicText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="结束时间" width="180">
          <template #default="{ row }">{{ formatTime(row.endTime) }}</template>
        </el-table-column>
        <el-table-column label="结果摘要" min-width="220">
          <template #default="{ row }">
            <span v-if="row.topItemTitle">{{ row.topItemTitle }}（{{ row.topItemCount }}票）位列第一</span>
            <span v-else>暂无结果数据</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button size="small" @click="goDetail(row.id)">详情</el-button>
            <el-button size="small" type="primary" plain @click="goScreen(row.id)">大屏</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import dayjs from 'dayjs'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getVoteSummaryArchiveApi } from '@/utils/api'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const archives = ref<any[]>([])

const formatTime = (v: string) => dayjs(v).format('YYYY-MM-DD HH:mm:ss')

const goDetail = (id: number) => router.push(`/vote/detail/${id}`)
const goScreen = (id: number) => router.push(`/vote/screen/${id}`)

const loadData = async () => {
  loading.value = true
  try {
    const data = await getVoteSummaryArchiveApi()
    archives.value = Array.isArray(data) ? data : []
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  if (!userStore.userInfo) {
    await userStore.fetchMe()
  }
  await loadData()
})
</script>

<style scoped lang="scss">
.head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 700;
}
</style>
