<template>
  <div class="danmaku-container">
    <div
      v-for="item in danmakuList"
      :key="item.id"
      class="danmaku-item"
      :style="{
        top: item.top + '%',
        animationDuration: item.duration + 's',
        color: item.color
      }"
    >
      <span class="user">{{ item.user }}</span>
      <span class="action">投票给</span>
      <span class="target">{{ item.target }}</span>
      <span class="count">· 当前{{ item.count }}票</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

interface DanmakuItem {
  id: number
  user: string
  target: string
  count: number
  top: number
  duration: number
  color: string
}

const danmakuList = ref<DanmakuItem[]>([])
let idCounter = 0

// 颜色库
const colors = ['#ff6b6b', '#4ecdc4', '#45b7d1', '#f9ca24', '#6c5ce7', '#fd79a8']

const addDanmaku = (userName: string, targetName: string, voteCount: number) => {
  const item: DanmakuItem = {
    id: Date.now() + (idCounter++), // 用时间戳+计数器生成唯一ID
    user: userName,
    target: targetName,
    count: voteCount,
    top: Math.random() * 70 + 10, // 10%-80%随机高度
    duration: Math.random() * 3 + 8, // 8-11秒随机速度
    color: colors[Math.floor(Math.random() * colors.length)]
  }

  danmakuList.value.push(item)

  // 动画结束后移除
  setTimeout(() => {
    const index = danmakuList.value.findIndex(d => d.id === item.id)
    if (index > -1) danmakuList.value.splice(index, 1)
  }, item.duration * 1000)
}

defineExpose({ addDanmaku })
</script>

<style scoped>
.danmaku-container {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 9990;
  overflow: hidden;
}

.danmaku-item {
  position: absolute;
  right: -400px;
  white-space: nowrap;
  font-size: 16px;
  font-weight: 600;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.3);
  animation: slideLeft linear forwards;
  pointer-events: none;
  padding: 4px 12px;
  background: rgba(255,255,255,0.9);
  border-radius: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.user { color: #e74c3c; margin-right: 4px; }
.action { color: #7f8c8d; margin-right: 4px; font-size: 14px; }
.target { color: #27ae60; margin-right: 4px; font-weight: 700; }
.count { color: #3498db; font-size: 14px; }

@keyframes slideLeft {
  0% { transform: translateX(0); }
  100% { transform: translateX(calc(-100vw - 400px)); }
}
</style>