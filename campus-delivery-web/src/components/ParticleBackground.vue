<template>
  <canvas ref="canvasRef" class="particle-canvas"></canvas>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const canvasRef = ref(null)
let animationId = null
let particles = []

const cuteEmojis = ['🌸', '🍀', '🌈', '⭐', '💫', '✨', '🎀', '🦄', '🐰', '🐱', '🍬', '🍭', '🎈', '🎁', '💝']

class Particle {
  constructor(canvas) {
    this.canvas = canvas
    this.reset()
  }

  reset() {
    this.x = Math.random() * this.canvas.width
    this.y = Math.random() * this.canvas.height
    this.size = Math.random() * 20 + 15
    this.speedX = (Math.random() - 0.5) * 0.5
    this.speedY = (Math.random() - 0.5) * 0.5
    this.emoji = cuteEmojis[Math.floor(Math.random() * cuteEmojis.length)]
    this.rotation = Math.random() * Math.PI * 2
    this.rotationSpeed = (Math.random() - 0.5) * 0.02
    this.opacity = Math.random() * 0.5 + 0.5
    this.bobOffset = Math.random() * Math.PI * 2
  }

  update() {
    this.x += this.speedX
    this.y += this.speedY
    this.y += Math.sin(Date.now() * 0.002 + this.bobOffset) * 0.3
    this.rotation += this.rotationSpeed

    if (this.x < -this.size) this.x = this.canvas.width + this.size
    if (this.x > this.canvas.width + this.size) this.x = -this.size
    if (this.y < -this.size) this.y = this.canvas.height + this.size
    if (this.y > this.canvas.height + this.size) this.y = -this.size
  }

  draw(ctx) {
    ctx.save()
    ctx.globalAlpha = this.opacity
    ctx.translate(this.x, this.y)
    ctx.rotate(this.rotation)
    ctx.font = `${this.size}px Arial`
    ctx.textAlign = 'center'
    ctx.textBaseline = 'middle'
    ctx.fillText(this.emoji, 0, 0)
    ctx.restore()
  }
}

const initCanvas = () => {
  const canvas = canvasRef.value
  if (!canvas) return

  const ctx = canvas.getContext('2d')
  
  const resize = () => {
    canvas.width = window.innerWidth
    canvas.height = window.innerHeight
  }
  
  resize()
  window.addEventListener('resize', resize)

  for (let i = 0; i < 30; i++) {
    particles.push(new Particle(canvas))
  }

  const animate = () => {
    ctx.clearRect(0, 0, canvas.width, canvas.height)
    
    particles.forEach(particle => {
      particle.update()
      particle.draw(ctx)
    })

    animationId = requestAnimationFrame(animate)
  }

  animate()
}

onMounted(() => {
  initCanvas()
})

onUnmounted(() => {
  if (animationId) {
    cancelAnimationFrame(animationId)
  }
})
</script>

<style scoped>
.particle-canvas {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 9999;
  opacity: 0.6;
}
</style>