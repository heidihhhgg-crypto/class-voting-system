<template>
  <div class="watermark-mask"></div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

// 生成SVG水印背景
const watermarkUrl = computed(() => {
  const user = userStore.userInfo
  const text = user ? `${user.id} ${user.name}` : '游客'
  const time = new Date().toLocaleString()
  const fullText = `${text} ${time}`

  // SVG转DataURI，性能最好且不干扰点击
  const svg = `
    <svg xmlns="http://www.w3.org/2000/svg" width="300" height="200">
      <text x="0" y="50" font-size="14" fill="rgba(0,0,0,0.08)" transform="rotate(-30 150,100)">
        ${fullText}
      </text>
    </svg>
  `
  return `url('data:image/svg+xml;base64,${btoa(unescape(encodeURIComponent(svg)))}')`
})
</script>

<style scoped>
.watermark-mask {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none; /* 关键：不挡鼠标点击 */
  z-index: 9999;
  background-repeat: repeat;
  background-image: v-bind(watermarkUrl); /* Vue3特性：绑定计算属性到CSS */
}
</style>