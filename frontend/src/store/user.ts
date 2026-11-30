import { defineStore } from 'pinia'
import { ref } from 'vue'
import { loginApi, getMeApi } from '@/utils/api'

export interface UserInfo {
  id: number
  username: string
  role: number
  classId?: number
  name: string
  studentId?: string
  avatar?: string
}

export const useUserStore = defineStore('user', () => {
  const token = ref<string | null>(localStorage.getItem('token'))
  const userInfo = ref<UserInfo | null>(null)

  const setToken = (val: string | null) => {
    token.value = val
    if (val) {
      localStorage.setItem('token', val)
    } else {
      localStorage.removeItem('token')
    }
  }

  const setUserInfo = (info: UserInfo | null) => {
    userInfo.value = info
  }

  const login = async (username: string, password: string) => {
    const res = await loginApi({ username, password })
    setToken(res.token)
    setUserInfo(res.userInfo)
  }

  const fetchMe = async () => {
    const res = await getMeApi()
    setUserInfo(res)
  }

  const logout = () => {
    setToken(null)
    setUserInfo(null)
  }

  return {
    token,
    userInfo,
    setToken,
    setUserInfo,
    login,
    fetchMe,
    logout
  }
})

