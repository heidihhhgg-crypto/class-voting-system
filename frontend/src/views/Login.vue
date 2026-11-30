<template>
  <div class="login-page" @keydown.enter.prevent="onSubmit">
    <div class="bg-wrap" aria-hidden="true">
      <div class="bg-glow bg-glow-1"></div>
      <div class="bg-glow bg-glow-2"></div>
      <div class="bg-grid"></div>
    </div>

    <div class="login-card">
      <div class="login-inner">
        <div class="login-left">
          <div class="brand">
            <div class="brand-mark" aria-hidden="true" />
            <div class="brand-text">
              <div class="brand-title">班级投票评比系统</div>
              <div class="brand-sub">Campus Voting Platform · 实时 · 安全 · 智能分析</div>
            </div>
          </div>

          <div class="features">
            <div class="feature">
              <div class="feature-icon feature-icon-1" aria-hidden="true" />
              <div class="feature-text">
                <div class="feature-title">实时可视化大屏</div>
                <div class="feature-desc">WebSocket 推送，趋势与占比实时更新。</div>
              </div>
            </div>
            <div class="feature">
              <div class="feature-icon feature-icon-2" aria-hidden="true" />
              <div class="feature-text">
                <div class="feature-title">防刷票与公平性</div>
                <div class="feature-desc">匿名令牌 + 行为指纹 + 动态验证码。</div>
              </div>
            </div>
            <div class="feature">
              <div class="feature-icon feature-icon-3" aria-hidden="true" />
              <div class="feature-text">
                <div class="feature-title">AI 点评结果</div>
                <div class="feature-desc">Qwen 生成分析，并进行缓存复用。</div>
              </div>
            </div>
          </div>

          <div class="left-foot">
            <div class="left-foot-title">快捷提示</div>
            <div class="left-foot-desc">按 `Enter` 可直接提交；切换角色会自动填充演示账号。</div>
          </div>
        </div>

        <div class="login-right">
          <el-form :model="form" :rules="rules" ref="formRef" label-width="70px" class="login-form">
            <el-form-item label="账号" prop="username">
              <el-input v-model="form.username" placeholder="请输入账号" />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input v-model="form.password" placeholder="请输入密码" show-password />
            </el-form-item>

            <el-form-item label="角色" class="role-item">
              <el-radio-group v-model="currentPreset" @change="applyPreset">
                <el-radio-button label="student">学生</el-radio-button>
                <el-radio-button label="teacher">班主任</el-radio-button>
                <el-radio-button label="admin">管理员</el-radio-button>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="演示账号" class="demo-item">
              <div class="demo-row">
                <el-button
                  type="primary"
                  link
                  class="demo-link"
                  :underline="false"
                  @click="selectPreset('student')"
                >
                  stu001
                </el-button>
                <el-button
                  type="primary"
                  link
                  class="demo-link"
                  :underline="false"
                  @click="selectPreset('teacher')"
                >
                  tea001
                </el-button>
                <el-button
                  type="primary"
                  link
                  class="demo-link"
                  :underline="false"
                  @click="selectPreset('admin')"
                >
                  admin
                </el-button>
              </div>
              <div class="demo-sub">密码均为：<span class="demo-pwd">123456</span></div>
            </el-form-item>

            <el-form-item class="submit-item">
              <el-button type="primary" class="login-btn" :loading="loading" @click="onSubmit">
                登录
              </el-button>
              <div class="login-hint">
                当前演示角色：<span class="hint-role">{{ presetLabel }}</span>
              </div>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, watch } from 'vue'
import { ElForm, ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

interface LoginForm {
  username: string
  password: string
}

const router = useRouter()
const userStore = useUserStore()
const formRef = ref<InstanceType<typeof ElForm>>()
const loading = ref(false)

const form = reactive<LoginForm>({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const presets = {
  student: { username: 'stu001', password: '123456' },
  teacher: { username: 'tea001', password: '123456' },
  admin: { username: 'admin', password: '123456' }
}

const currentPreset = ref<'student' | 'teacher' | 'admin'>('student')

const applyPreset = () => {
  const p = presets[currentPreset.value]
  form.username = p.username
  form.password = p.password
}

const presetLabel = ref('学生')
const updatePresetLabel = () => {
  if (currentPreset.value === 'student') presetLabel.value = '学生'
  if (currentPreset.value === 'teacher') presetLabel.value = '班主任'
  if (currentPreset.value === 'admin') presetLabel.value = '管理员'
}

const selectPreset = (p: 'student' | 'teacher' | 'admin') => {
  currentPreset.value = p
}

onMounted(() => {
  applyPreset()
  updatePresetLabel()
})

const onSubmit = () => {
  formRef.value?.validate(async (valid) => {
    if (!valid) return
    try {
      loading.value = true
      await userStore.login(form.username, form.password)
      ElMessage.success('登录成功，欢迎回来！')
      router.push('/')
    } finally {
      loading.value = false
    }
  })
}

// 保证切换角色预设时，提示文案同步更新
watch(
  currentPreset,
  () => {
    applyPreset()
    updatePresetLabel()
  },
  { flush: 'sync' }
)
</script>

<style scoped lang="scss">
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  position: relative;
  overflow: hidden;
  background: radial-gradient(800px circle at 20% 10%, rgba(64, 158, 255, 0.18), transparent 55%),
    radial-gradient(900px circle at 80% 20%, rgba(230, 162, 60, 0.18), transparent 60%),
    linear-gradient(180deg, #f7f9ff 0%, #f5f7fa 100%);
}

.bg-wrap {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.bg-glow {
  position: absolute;
  width: 520px;
  height: 520px;
  border-radius: 50%;
  filter: blur(60px);
  opacity: 0.6;
}

.bg-glow-1 {
  left: -160px;
  top: -160px;
  background: radial-gradient(circle, rgba(64, 158, 255, 0.55), transparent 60%);
  animation: float-1 10s ease-in-out infinite;
}

.bg-glow-2 {
  right: -200px;
  bottom: -220px;
  background: radial-gradient(circle, rgba(230, 162, 60, 0.55), transparent 60%);
  animation: float-2 12s ease-in-out infinite;
}

.bg-grid {
  position: absolute;
  inset: 0;
  background-image: linear-gradient(rgba(64, 158, 255, 0.06) 1px, transparent 1px),
    linear-gradient(90deg, rgba(64, 158, 255, 0.06) 1px, transparent 1px);
  background-size: 42px 42px;
  transform: translateZ(0);
  opacity: 0.45;
}

.login-card {
  width: 980px;
  max-width: 100%;
  padding: 0;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.78);
  border: 1px solid rgba(255, 255, 255, 0.65);
  box-shadow: 0 18px 48px rgba(10, 29, 78, 0.12);
  backdrop-filter: blur(10px);
  position: relative;
  z-index: 1;
}

.login-inner {
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
  gap: 0;
}

.login-left {
  padding: 28px 26px;
  border-right: 1px solid rgba(64, 158, 255, 0.12);
}

.login-right {
  padding: 28px 26px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 18px;
}

.brand-mark {
  width: 44px;
  height: 44px;
  border-radius: 14px;
  background: linear-gradient(135deg, rgba(64, 158, 255, 1), rgba(230, 162, 60, 0.95));
  box-shadow: 0 10px 25px rgba(64, 158, 255, 0.25);
  position: relative;
}

.brand-mark::after {
  content: '';
  position: absolute;
  inset: 10px;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.28);
  transform: rotate(12deg);
}

.brand-title {
  font-size: 18px;
  font-weight: 800;
  letter-spacing: 0.2px;
  color: #303133;
}

.brand-sub {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
}

.features {
  margin-top: 14px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.feature {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.feature-icon {
  width: 36px;
  height: 36px;
  border-radius: 12px;
  flex: 0 0 auto;
  position: relative;
}

.feature-icon::after {
  content: '';
  position: absolute;
  inset: 10px;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.38);
}

.feature-icon-1 {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.95), rgba(102, 177, 255, 0.65));
}
.feature-icon-2 {
  background: linear-gradient(135deg, rgba(230, 162, 60, 0.95), rgba(255, 185, 66, 0.65));
}
.feature-icon-3 {
  background: linear-gradient(135deg, rgba(103, 194, 58, 0.95), rgba(64, 158, 255, 0.55));
}

.feature-title {
  font-size: 13px;
  font-weight: 800;
  color: #303133;
}
.feature-desc {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
  line-height: 1.6;
}

.left-foot {
  margin-top: 22px;
  padding: 14px 14px;
  border-radius: 14px;
  background: rgba(245, 247, 250, 0.75);
  border: 1px solid rgba(64, 158, 255, 0.12);
}

.left-foot-title {
  font-size: 13px;
  font-weight: 800;
  color: #303133;
}
.left-foot-desc {
  margin-top: 6px;
  font-size: 12px;
  color: #909399;
  line-height: 1.7;
}

.login-form {
  :deep(.el-form-item__label) {
    color: #606266;
    font-weight: 600;
  }

  :deep(.el-input__wrapper) {
    background: rgba(245, 247, 250, 0.65);
    border-radius: 12px;
    padding: 0 12px;
    box-shadow: none;
  }

  :deep(.el-input__wrapper:hover) {
    border-color: rgba(64, 158, 255, 0.45);
  }

  :deep(.el-radio-button__inner) {
    border-radius: 10px;
  }
}

.submit-item {
  margin-top: 6px;
}

.login-btn {
  width: 100%;
  border-radius: 12px;
  height: 42px;
  position: relative;
  overflow: hidden;

  // 覆盖 element-plus 默认 primary 样式
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 45%, #e6a23c 120%) !important;
  border: none !important;
  box-shadow: 0 12px 30px rgba(64, 158, 255, 0.22);
}

.login-btn::after {
  content: '';
  position: absolute;
  top: -40%;
  left: -30%;
  width: 30%;
  height: 180%;
  background: linear-gradient(
    90deg,
    rgba(255, 255, 255, 0) 0%,
    rgba(255, 255, 255, 0.75) 50%,
    rgba(255, 255, 255, 0) 100%
  );
  transform: skewX(-20deg);
  opacity: 0;
}

.login-btn:hover::after {
  opacity: 1;
  animation: shine 1.15s ease-out;
}

.login-hint {
  margin-top: 10px;
  font-size: 12px;
  color: #909399;
  text-align: center;
}

.hint-role {
  color: #409eff;
  font-weight: 700;
}

.demo-item {
  :deep(.el-form-item__label) {
    padding-top: 2px;
  }
}

.demo-row {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.demo-link {
  padding: 0;
}

.demo-sub {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

.demo-pwd {
  color: #409eff;
  font-weight: 800;
}

@keyframes shine {
  0% {
    transform: translateX(0) skewX(-20deg);
  }
  100% {
    transform: translateX(320px) skewX(-20deg);
  }
}

@keyframes float-1 {
  0%,
  100% {
    transform: translate(0, 0);
  }
  50% {
    transform: translate(22px, 18px);
  }
}

@keyframes float-2 {
  0%,
  100% {
    transform: translate(0, 0);
  }
  50% {
    transform: translate(-26px, -18px);
  }
}

@media (max-width: 860px) {
  .login-card {
    width: 420px;
  }

  .login-inner {
    grid-template-columns: 1fr;
  }

  .login-left {
    display: none;
  }

  .login-right {
    padding: 24px 18px;
  }
}
</style>

