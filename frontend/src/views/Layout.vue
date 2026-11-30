<template>
  <div class="layout">
    <el-container>
      <el-header class="layout-header">
        <div class="logo" @click="goHome">
          <img
            class="logo-icon"
            src="https://picsum.photos/seed/class-vote-logo/40/40"
            alt="Class Voting Logo"
          />
          <div class="logo-text">
            <span class="logo-main">班级投票评比系统</span>
            <span class="logo-sub">Class Voting</span>
          </div>
        </div>
        <div class="header-right">
          <el-tag type="success" v-if="userStore.userInfo">
            {{ roleText }} · {{ userStore.userInfo.name }}
          </el-tag>
          <el-dropdown>
            <span class="user-dropdown">快捷</span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="goUserCenter">个人中心</el-dropdown-item>
                <el-dropdown-item divided @click="onLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px" class="layout-aside">
          <el-menu :default-active="activePath" background-color="#ffffff" @select="onMenuSelect">
            <el-menu-item index="/dashboard">
              <span>首页</span>
            </el-menu-item>
            <el-menu-item index="/vote/list">
              <span>投票列表</span>
            </el-menu-item>
            <el-menu-item index="/vote/feedback">
              <span>学生反馈词云</span>
            </el-menu-item>
            <el-menu-item index="/vote/archive">
              <span>历史归档公示</span>
            </el-menu-item>
            <el-menu-item index="/vote/honor">
              <span>荣誉证书排名</span>
            </el-menu-item>
            <el-menu-item index="/vote/class-screen">
              <span>班级投票大屏</span>
            </el-menu-item>
            <el-menu-item v-if="userStore.userInfo?.role === 2" index="/vote/teacher">
              <span>班主任投票管理</span>
            </el-menu-item>
            <el-sub-menu v-if="userStore.userInfo?.role === 3" index="admin">
              <template #title>管理员</template>
              <el-menu-item index="/admin/class">班级管理</el-menu-item>
              <el-menu-item index="/admin/notice">公告管理</el-menu-item>
            </el-sub-menu>
          </el-menu>
        </el-aside>
        <el-main class="layout-main">
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item>首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ pageTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activePath = computed(() => route.path)

const pageTitle = computed(() => {
  if (route.path.startsWith('/vote/screen/')) return '投票大屏'
  const map: Record<string, string> = {
    '/dashboard': '仪表盘',
    '/vote/list': '投票列表',
    '/vote/feedback': '学生反馈词云',
    '/vote/archive': '历史归档公示',
    '/vote/honor': '荣誉证书排名',
    '/vote/class-screen': '班级投票大屏',
    '/vote/teacher': '班主任投票管理',
    '/admin/class': '班级管理',
    '/admin/notice': '公告管理',
    '/user/center': '个人中心'
  }
  return map[route.path] || '功能页'
})

const roleText = computed(() => {
  const r = userStore.userInfo?.role
  if (r === 3) return '管理员'
  if (r === 2) return '班主任'
  return '学生'
})

const onMenuSelect = (index: string) => {
  router.push(index)
}

const goHome = () => {
  router.push('/dashboard')
}

const goUserCenter = () => {
  router.push('/user/center')
}

const onLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    type: 'warning'
  }).then(() => {
    userStore.logout()
    router.push('/login')
  })
}
</script>

<style scoped lang="scss">
.layout {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(90deg, #409eff, #66b1ff);
  color: #fff;
}

.logo {
  display: flex;
  align-items: center;
  cursor: pointer;
  gap: 10px;
}

.logo-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  box-shadow: 0 0 0 2px rgba(255, 255, 255, 0.4);
}

.logo-text {
  display: flex;
  flex-direction: column;
  .logo-main {
    font-size: 18px;
    font-weight: 600;
  }
  .logo-sub {
    font-size: 12px;
    opacity: 0.85;
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-dropdown {
  display: inline-flex;
  align-items: center;
  cursor: pointer;
  color: #fff;
  padding: 6px 10px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.18);
}

.layout-aside {
  background-color: #ffffff;
  border-right: 1px solid #ebeef5;
}

.layout-main {
  padding: 16px;
}

.breadcrumb {
  margin-bottom: 12px;
  opacity: 0.9;
}
</style>

