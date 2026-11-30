import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { webcrypto } from 'node:crypto'

// 兼容处理：某些较旧 Node 环境下 globalThis.crypto.getRandomValues 不存在，Vite 启动会报错
// 这里将 Node 的 webcrypto 挂到 globalThis.crypto，保证 getRandomValues 可用
const g: any = globalThis as any
if (!g.crypto || typeof g.crypto.getRandomValues !== 'function') {
  g.crypto = webcrypto as any
}

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/ws': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        ws: true
      }
    }
  },
  resolve: {
    alias: {
      '@': '/src'
    }
  }
})

