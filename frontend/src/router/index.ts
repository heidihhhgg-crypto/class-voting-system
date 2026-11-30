import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/store/user'

const Login = () => import('@/views/Login.vue')
const Layout = () => import('@/views/Layout.vue')
const VoteList = () => import('@/views/vote/VoteList.vue')
const VoteDetail = () => import('@/views/vote/VoteDetail.vue')
const VoteBigScreen = () => import('@/views/vote/VoteBigScreen.vue')
const ClassVoteScreen = () => import('@/views/vote/ClassVoteScreen.vue')
const TeacherVoteList = () => import('@/views/vote/TeacherVoteList.vue')
const FeedbackCenter = () => import('@/views/vote/FeedbackCenter.vue')
const HistoryArchive = () => import('@/views/vote/HistoryArchive.vue')
const HonorRank = () => import('@/views/vote/HonorRank.vue')
const UserCenter = () => import('@/views/UserCenter.vue')
const AdminClassManage = () => import('@/views/admin/ClassManage.vue')
const AdminNoticeManage = () => import('@/views/admin/NoticeManage.vue')
const Dashboard = () => import('@/views/Dashboard.vue')

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { public: true }
  },
  {
    path: '/',
    component: Layout,
    children: [
      {
        path: '',
        redirect: '/dashboard'
      },
      {
        path: '/dashboard',
        name: 'Dashboard',
        component: Dashboard
      },
      {
        path: '/vote/list',
        name: 'VoteList',
        component: VoteList
      },
      {
        path: '/vote/teacher',
        name: 'TeacherVoteList',
        component: TeacherVoteList
      },
      {
        path: '/vote/detail/:id',
        name: 'VoteDetail',
        component: VoteDetail,
        props: true
      },
      {
        path: '/vote/screen/:id',
        name: 'VoteBigScreen',
        component: VoteBigScreen,
        props: true
      },
      {
        path: '/vote/class-screen',
        name: 'ClassVoteScreen',
        component: ClassVoteScreen
      },
      {
        path: '/vote/feedback',
        name: 'FeedbackCenter',
        component: FeedbackCenter
      },
      {
        path: '/vote/archive',
        name: 'HistoryArchive',
        component: HistoryArchive
      },
      {
        path: '/vote/honor',
        name: 'HonorRank',
        component: HonorRank
      },
      {
        path: '/user/center',
        name: 'UserCenter',
        component: UserCenter
      },
      {
        path: '/admin/class',
        name: 'AdminClassManage',
        component: AdminClassManage
      },
      {
        path: '/admin/notice',
        name: 'AdminNoticeManage',
        component: AdminNoticeManage
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  const userStore = useUserStore()
  if (to.meta.public) {
    next()
    return
  }
  if (!userStore.token) {
    next({ path: '/login' })
    return
  }
  next()
})

export default router

