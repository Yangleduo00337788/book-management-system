<template>
  <div class="curve-captcha" :class="{ verified: isVerified, dragging: isDragging }">
    <div class="captcha-hint" v-if="!isVerified">
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
        <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
        <polyline points="14 2 14 8 20 8"/>
      </svg>
      <span>请拖动滑块沿曲线到终点</span>
    </div>
    <div class="captcha-hint success" v-else>
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" width="14" height="14">
        <path d="M20 6L9 17l-5-5"/>
      </svg>
      <span>验证通过</span>
    </div>
    <div class="captcha-canvas-wrap">
      <canvas ref="canvasRef" class="captcha-canvas" @mousedown="onStart" @touchstart.prevent="onStart"></canvas>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const emit = defineEmits(['success', 'fail'])

const canvasRef = ref(null)
const isVerified = ref(false)
const isDragging = ref(false)

const W = 300
const H = 80
const HANDLE_R = 18
const dpr = typeof window !== 'undefined' ? (window.devicePixelRatio || 1) : 1

let startX = 0
let t = 0

function getCurvePoint(tt) {
  const s = 1 - tt
  return {
    x: 30 * s * s * s + 80 * 3 * s * s * tt + 220 * 3 * s * tt * tt + 270 * tt * tt * tt,
    y: 60 * s * s * s + 20 * 3 * s * s * tt + 60 * 3 * s * tt * tt + 18 * tt * tt * tt
  }
}

function draw() {
  const cvs = canvasRef.value
  if (!cvs) return
  const ctx = cvs.getContext('2d')
  ctx.clearRect(0, 0, W * dpr, H * dpr)
  ctx.save()
  ctx.scale(dpr, dpr)

  // background
  ctx.fillStyle = '#f0f4f8'
  ctx.fillRect(0, 0, W, H)

  // grid dots
  ctx.fillStyle = '#dde3ea'
  for (let gx = 20; gx < W; gx += 20) {
    for (let gy = 20; gy < H; gy += 20) {
      ctx.beginPath()
      ctx.arc(gx, gy, 0.8, 0, Math.PI * 2)
      ctx.fill()
    }
  }

  // track curve
  ctx.beginPath()
  ctx.moveTo(30, 60)
  ctx.bezierCurveTo(80, 20, 220, 60, 270, 18)
  ctx.strokeStyle = '#cbd5e1'
  ctx.lineWidth = 8
  ctx.lineCap = 'round'
  ctx.stroke()

  // passed curve
  if (t > 0.01) {
    const steps = Math.max(20, Math.floor(t * 80))
    ctx.beginPath()
    const p0 = getCurvePoint(0)
    ctx.moveTo(p0.x, p0.y)
    for (let i = 1; i <= steps; i++) {
      const p = getCurvePoint((i / 80) * t)
      ctx.lineTo(p.x, p.y)
    }
    const grad = ctx.createLinearGradient(30, 0, 270, 0)
    grad.addColorStop(0, '#8b5cf6')
    grad.addColorStop(1, '#6366f1')
    ctx.strokeStyle = grad
    ctx.lineWidth = 8
    ctx.lineCap = 'round'
    ctx.stroke()
  }

  // end dot
  ctx.beginPath()
  ctx.arc(270, 18, 5, 0, Math.PI * 2)
  ctx.fillStyle = isVerified.value ? '#10b981' : '#94a3b8'
  ctx.fill()

  // start marker
  ctx.beginPath()
  ctx.arc(30, 60, 3, 0, Math.PI * 2)
  ctx.fillStyle = '#c4b5fd'
  ctx.fill()

  // handle
  const hp = getCurvePoint(t)
  ctx.beginPath()
  ctx.arc(hp.x, hp.y, HANDLE_R, 0, Math.PI * 2)
  const hg = ctx.createRadialGradient(hp.x - 4, hp.y - 4, 2, hp.x, hp.y, HANDLE_R)
  if (isVerified.value) {
    hg.addColorStop(0, '#34d399')
    hg.addColorStop(1, '#10b981')
  } else {
    hg.addColorStop(0, '#a78bfa')
    hg.addColorStop(1, '#7c3aed')
  }
  ctx.fillStyle = hg
  ctx.fill()
  ctx.strokeStyle = 'rgba(255,255,255,0.9)'
  ctx.lineWidth = 2.5
  ctx.stroke()

  // handle icon
  ctx.save()
  ctx.translate(hp.x, hp.y)
  ctx.strokeStyle = '#fff'
  ctx.lineWidth = 2.5
  ctx.lineCap = 'round'
  ctx.lineJoin = 'round'
  if (isVerified.value) {
    ctx.beginPath()
    ctx.moveTo(-5, 1)
    ctx.lineTo(-1, 5)
    ctx.lineTo(6, -4)
    ctx.stroke()
  } else {
    ctx.beginPath()
    ctx.moveTo(-5, 0)
    ctx.lineTo(5, 0)
    ctx.moveTo(2, -4)
    ctx.lineTo(6, 0)
    ctx.lineTo(2, 4)
    ctx.stroke()
  }
  ctx.restore()

  // glow
  if (!isVerified.value && t > 0) {
    ctx.beginPath()
    ctx.arc(hp.x, hp.y, HANDLE_R + 4, 0, Math.PI * 2)
    ctx.strokeStyle = 'rgba(139, 92, 246, 0.2)'
    ctx.lineWidth = 3
    ctx.stroke()
  }

  ctx.restore()
}

function findT(clientX) {
  const cvs = canvasRef.value
  if (!cvs) return 0
  const rect = cvs.getBoundingClientRect()
  const mx = (clientX - rect.left) / rect.width * W
  let best = 0
  let bestDist = Infinity
  for (let i = 0; i <= 100; i++) {
    const tt = i / 100
    const p = getCurvePoint(tt)
    const d = Math.abs(p.x - mx)
    if (d < bestDist) { bestDist = d; best = tt }
  }
  return best
}

function checkDeviation(clientX, clientY) {
  const cvs = canvasRef.value
  if (!cvs) return false
  const rect = cvs.getBoundingClientRect()
  const mx = (clientX - rect.left) / rect.width * W
  const my = (clientY - rect.top) / rect.height * H
  const p = getCurvePoint(t)
  const scale = rect.width / W
  const dx = (mx - p.x) * scale
  const dy = (my - p.y) * scale
  return Math.sqrt(dx * dx + dy * dy) < 80
}

function onStart(e) {
  if (isVerified.value) return
  const clientX = e.type === 'touchstart' ? e.touches[0].clientX : e.clientX
  const tt = findT(clientX)
  if (tt > 0.15) return

  isDragging.value = true
  startX = clientX
  t = 0
  draw()

  document.addEventListener('mousemove', onMove)
  document.addEventListener('mouseup', onEnd)
  document.addEventListener('touchmove', onMove, { passive: false })
  document.addEventListener('touchend', onEnd)
}

function onMove(e) {
  if (!isDragging.value) return
  e.preventDefault()
  const clientX = e.type === 'touchmove' ? e.touches[0].clientX : e.clientX
  const clientY = e.type === 'touchmove' ? e.touches[0].clientY : e.clientY
  const tt = findT(clientX)

  if (tt > t) t = tt

  if (!checkDeviation(clientX, clientY)) {
    onEnd()
    return
  }

  draw()

  if (t >= 0.95) {
    t = 1
    isVerified.value = true
    isDragging.value = false
    cleanup()
    draw()
    emit('success')
  }
}

function onEnd() {
  if (!isDragging.value) return
  isDragging.value = false
  cleanup()
  if (!isVerified.value) {
    t = 0
    draw()
    emit('fail')
  }
}

function cleanup() {
  document.removeEventListener('mousemove', onMove)
  document.removeEventListener('mouseup', onEnd)
  document.removeEventListener('touchmove', onMove)
  document.removeEventListener('touchend', onEnd)
}

function reset() {
  isVerified.value = false
  isDragging.value = false
  t = 0
  draw()
}

onMounted(() => {
  const cvs = canvasRef.value
  if (cvs) {
    cvs.width = W * dpr
    cvs.height = H * dpr
    cvs.style.width = W + 'px'
    cvs.style.height = H + 'px'
    draw()
  }
})

onUnmounted(cleanup)

defineExpose({ reset })
</script>

<style scoped>
.curve-captcha {
  user-select: none;
}

.captcha-hint {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-bottom: 6px;
  font-size: 12px;
  color: #64748b;
}

.captcha-hint.success {
  color: #10b981;
  font-weight: 500;
}

.captcha-hint svg {
  flex-shrink: 0;
}

.captcha-canvas-wrap {
  border-radius: 10px;
  overflow: hidden;
  border: 2px solid #e2e8f0;
  transition: border-color 0.3s, box-shadow 0.3s;
  line-height: 0;
}

.curve-captcha.dragging .captcha-canvas-wrap {
  border-color: #a78bfa;
  box-shadow: 0 0 0 3px rgba(139, 92, 246, 0.12);
}

.curve-captcha.verified .captcha-canvas-wrap {
  border-color: #34d399;
  box-shadow: 0 0 0 3px rgba(16, 185, 129, 0.12);
}

.captcha-canvas {
  display: block;
  width: 100%;
  cursor: grab;
  touch-action: none;
}

.curve-captcha.dragging .captcha-canvas {
  cursor: grabbing;
}

.curve-captcha.verified .captcha-canvas {
  cursor: default;
}
</style>
