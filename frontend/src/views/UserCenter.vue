<template>
  <div class="page-container user-center" v-loading="loading">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card>
          <template #header>个人信息</template>
          <el-form :model="infoForm" label-width="80px">
            <el-form-item label="头像">
              <el-input v-model="infoForm.avatar" placeholder="请输入头像图片URL" />
              <div class="avatar-preview" v-if="infoForm.avatar">
                <img :src="infoForm.avatar" alt="avatar" />
              </div>
            </el-form-item>
            <el-form-item label="姓名">
              <el-input v-model="infoForm.name" />
            </el-form-item>
            <el-form-item label="学号" v-if="isStudent">
              <el-input v-model="infoForm.studentId" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="onSaveInfo">保存信息</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card style="margin-top: 16px">
          <template #header>修改密码</template>
          <el-form :model="pwdForm" label-width="80px">
            <el-form-item label="原密码">
              <el-input v-model="pwdForm.oldPassword" show-password />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="pwdForm.newPassword" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="onChangePwd">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card>
          <template #header>我的投票记录</template>
          <el-table :data="records" v-loading="recordLoading" height="400">
            <el-table-column prop="voteId" label="投票ID" width="80" />
            <el-table-column prop="itemId" label="选项ID" width="80" />
            <el-table-column prop="createTime" label="投票时间" min-width="160" />
            <el-table-column label="操作" width="140">
              <template #default="{ row }">
                <el-button size="small" @click="goVoteDetail(row.voteId)">查看详情</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pager">
            <el-pagination
              background
              layout="prev, pager, next, sizes, total"
              :total="total"
              :page-size="pageSize"
              :page-sizes="[10, 20, 50]"
              :current-page="pageNum"
              @current-change="onPageChange"
              @size-change="onSizeChange"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { updateUserInfoApi, updatePasswordApi, getMyVotesApi } from '@/utils/api'

const userStore = useUserStore()
const router = useRouter()

const loading = ref(false)
const recordLoading = ref(false)

const infoForm = reactive({
  avatar: '',
  name: '',
  studentId: ''
})

const pwdForm = reactive({
  oldPassword: '',
  newPassword: ''
})

const isStudent = computed(() => userStore.userInfo?.role === 1)

const records = ref<any[]>([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadInfo = async () => {
  loading.value = true
  try {
    if (!userStore.userInfo) {
      await userStore.fetchMe()
    }
    if (userStore.userInfo) {
      infoForm.avatar = userStore.userInfo.avatar || ''
      infoForm.name = userStore.userInfo.name
      infoForm.studentId = userStore.userInfo.studentId || ''
    }
  } finally {
    loading.value = false
  }
}

const loadRecords = async () => {
  recordLoading.value = true
  try {
    const res = await getMyVotesApi({ pageNum: pageNum.value, pageSize: pageSize.value })
    records.value = res.list
    total.value = res.total
  } finally {
    recordLoading.value = false
  }
}

onMounted(async () => {
  await loadInfo()
  await loadRecords()
})

const onSaveInfo = async () => {
  await updateUserInfoApi(infoForm)
  ElMessage.success('个人信息已更新')
  await userStore.fetchMe()
}

const onChangePwd = async () => {
  if (!pwdForm.oldPassword || !pwdForm.newPassword) {
    ElMessage.warning('请填写完整密码信息')
    return
  }
  await updatePasswordApi(pwdForm)
  ElMessage.success('密码修改成功，请使用新密码重新登录')
}

const onPageChange = (p: number) => {
  pageNum.value = p
  loadRecords()
}

const onSizeChange = (s: number) => {
  pageSize.value = s
  pageNum.value = 1
  loadRecords()
}

const goVoteDetail = (voteId: number) => {
  router.push(`/vote/detail/${voteId}`)
}
</script>

<style scoped lang="scss">
.user-center {
  .avatar-preview {
    margin-top: 8px;
    img {
      width: 80px;
      height: 80px;
      border-radius: 50%;
      object-fit: cover;
      border: 1px solid #ebeef5;
    }
  }
}

.pager {
  margin-top: 12px;
  text-align: right;
}
</style>

