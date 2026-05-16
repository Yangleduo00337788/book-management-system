<template>
  <div class="slider-captcha" :class="{ verified: isVerified }">
    <div class="captcha-track" ref="trackRef">
      <div class="captcha-fill" :style="{ width: sliderLeft + 'px' }"></div>
      <div class="captcha-text">
        <span v-if="isVerified">验证通过</span>
        <span v-else>请拖动滑块完成验证</span>
      </div>
      <div
        class="captcha-slider"
        :style="{ left: sliderLeft + 'px' }"
        @mousedown="onStart"
        @touchstart.prevent="onStart"
      >
        <svg v-if="!isVerified" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
          <path d="M9 18l6-6-6-6"/>
        </svg>
        <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
          <path d="M20 6L9 17l-5-5"/>
        </svg>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const emit = defineEmits(['success', 'fail'])

const trackRef = ref(null)
const sliderLeft = ref(0)
const isVerified = ref(false)
const isDragging = ref(false)
const startX = ref(0)
const trackWidth = ref(0)
const sliderWidth = ref(40)

onMounted(() => {
  if (trackRef.value) {
    trackWidth.value = trackRef.value.offsetWidth - sliderWidth.value
  }
})

function onStart(e) {
  if (isVerified.value) return

  isDragging.value = true
  const clientX = e.type === 'touchstart' ? e.touches[0].clientX : e.clientX
  startX.value = clientX - sliderLeft.value

  document.addEventListener('mousemove', onMove)
  document.addEventListener('mouseup', onEnd)
  document.addEventListener('touchmove', onMove, { passive: false })
  document.addEventListener('touchend', onEnd)
}

function onMove(e) {
  if (!isDragging.value) return
  e.preventDefault()

  const clientX = e.type === 'touchmove' ? e.touches[0].clientX : e.clientX
  let left = clientX - startX.value

  if (left < 0) left = 0
  if (left > trackWidth.value) left = trackWidth.value

  sliderLeft.value = left
}

function onEnd() {
  if (!isDragging.value) return
  isDragging.value = false

  document.removeEventListener('mousemove', onMove)
  document.removeEventListener('mouseup', onEnd)
  document.removeEventListener('touchmove', onMove)
  document.removeEventListener('touchend', onEnd)

  const threshold = trackWidth.value * 0.9
  if (sliderLeft.value >= threshold) {
    isVerified.value = true
    sliderLeft.value = trackWidth.value
    emit('success')
  } else {
    sliderLeft.value = 0
    emit('fail')
  }
}

function reset() {
  isVerified.value = false
  sliderLeft.value = 0
}

defineExpose({ reset })
</script>

<style scoped lang="scss">
.slider-captcha {
  user-select: none;
}

.captcha-track {
  position: relative;
  height: 44px;
  background: #e8ecf1;
  border-radius: 22px;
  overflow: hidden;
}

.captcha-fill {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  background: linear-gradient(90deg, #3b82f6, #8b5cf6);
  border-radius: 22px;
  transition: none;
}

.verified .captcha-fill {
  background: linear-gradient(90deg, #10b981, #34d399);
}

.captcha-text {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  color: #64748b;
  pointer-events: none;

  .verified & {
    color: white;
    font-weight: 500;
  }
}

.captcha-slider {
  position: absolute;
  top: 2px;
  width: 40px;
  height: 40px;
  background: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: grab;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  transition: box-shadow 0.2s;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  }

  &:active {
    cursor: grabbing;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  }

  svg {
    width: 18px;
    height: 18px;
    color: #3b82f6;

    .verified & {
      color: #10b981;
    }
  }
}
</style>
