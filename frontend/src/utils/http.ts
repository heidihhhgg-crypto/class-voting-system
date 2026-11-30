import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const instance = axios.create({
  baseURL: '/api',
  timeout: 10000
})

instance.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers = config.headers || {}
      config.headers.Authorization = userStore.token
    }
    return config
  },
  (error) => Promise.reject(error)
)

instance.interceptors.response.use(
  (response) => {
    const data = response.data
    if (data.code !== 0) {
      // CAPTCHA_REQUIRED 这类“可交互校验失败”由页面自行处理，不要抢占式弹窗
      if (data.code !== 423 && data.message) {
        ElMessage.error(data.message)
      }
      return Promise.reject(data)
    }
    return data.data
  },
  (error) => {
    ElMessage.error(error.message || '请求失败')
    return Promise.reject(error)
  }
)

export default instance

