<template>
  <div class="click-love-container">
    <div
      v-for="(heart, index) in hearts"
      :key="index"
      class="heart"
      :style="heart.style"
    >
      ❤️
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const hearts = ref<{ style: Record<string, string> }[]>([])

const createHeart = (x: number, y: number) => {
  const id = Date.now()
  const heart = {
    style: {
      left: x + 'px',
      top: y + 'px',
      animation: 'float-up 1s ease-out forwards'
    }
  }
  hearts.value.push(heart)

  // 1秒后移除
  setTimeout(() => {
    hearts.value.shift()
  }, 1000)
}

// 暴露方法给父组件
defineExpose({ createHeart })
</script>

<style scoped>
.click-love-container {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 9999;
}

.heart {
  position: absolute;
  font-size: 20px;
  user-select: none;
  pointer-events: none;
}

@keyframes float-up {
  0% {
    transform: translateY(0) scale(1);
    opacity: 1;
  }
  100% {
    transform: translateY(-100px) scale(1.5);
    opacity: 0;
  }
}
</style>