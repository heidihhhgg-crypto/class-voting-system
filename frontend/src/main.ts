import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import '@/styles/index.scss'
import App from './App.vue'
import router from './router'

// SockJS 在浏览器端依赖 Node 的 `global`，这里做一个最小兼容补丁。
// 放在 main.ts 最前，确保在 import sockjs-client 之前先定义。
;(window as any).global = window

const app = createApp(App)
app.use(createPinia())
app.use(router)
app.use(ElementPlus)
app.mount('#app')

