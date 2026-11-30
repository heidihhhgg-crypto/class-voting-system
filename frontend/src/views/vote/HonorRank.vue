<template>
  <div class="page-container">
    <el-card shadow="never">
      <template #header>
        <div class="head">荣誉证书与排名</div>
      </template>
      <el-table :data="ranking" v-loading="loading" stripe>
        <el-table-column label="排名" width="80">
          <template #default="{ $index }">
            <el-tag :type="$index < 3 ? 'warning' : 'info'">第 {{ $index + 1 }} 名</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="候选项" min-width="220" />
        <el-table-column prop="voteCount" label="累计票数" width="120" />
        <el-table-column prop="winCount" label="冠军次数" width="120" />
        <el-table-column label="荣誉证书" min-width="280">
          <template #default="{ row, $index }">
            <div class="cert" :class="{ top: $index === 0 }">
              班级投票荣誉证书：授予 <b>{{ row.title }}</b>，累计得票 {{ row.voteCount }}，表现优异。
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useUserStore } from '@/store/user'
import { getVoteSummaryHonorRankApi } from '@/utils/api'

const userStore = useUserStore()
const loading = ref(false)
const ranking = ref<any[]>([])

const loadRank = async () => {
  loading.value = true
  try {
    const data = await getVoteSummaryHonorRankApi()
    ranking.value = Array.isArray(data) ? data : []
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  if (!userStore.userInfo) {
    await userStore.fetchMe()
  }
  await loadRank()
})
</script>

<style scoped lang="scss">
.head {
  font-weight: 700;
}
.cert {
  padding: 8px 10px;
  border-radius: 10px;
  background: rgba(64, 158, 255, 0.08);
}
.cert.top {
  background: rgba(230, 162, 60, 0.16);
}
</style>
