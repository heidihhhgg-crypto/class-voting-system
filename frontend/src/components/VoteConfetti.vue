<template>
  <div></div>
</template>

<script setup lang="ts">
import confetti from 'canvas-confetti'

const celebrate = () => {
  // 左侧喷射
  confetti({
    particleCount: 100,
    spread: 70,
    origin: { y: 0.6, x: 0.2 },
    colors: ['#ff0000', '#00ff00', '#0000ff', '#ffff00', '#ff00ff']
  })

  // 右侧喷射（延迟200ms）
  setTimeout(() => {
    confetti({
      particleCount: 100,
      spread: 70,
      origin: { y: 0.6, x: 0.8 },
      colors: ['#ff0000', '#00ff00', '#0000ff', '#ffff00', '#ff00ff']
    })
  }, 200)
}

defineExpose({ celebrate })
</script>