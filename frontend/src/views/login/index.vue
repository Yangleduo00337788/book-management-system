<template>
  <div class="login-wrapper" @mousemove="handleMouseMove">
    <!-- 左侧：可爱人物区域 -->
    <div class="left-panel">
      <!-- 星空粒子背景 -->
      <div class="stars">
        <div v-for="n in 30" :key="n" class="star" :style="starStyle(n)"></div>
      </div>

      <!-- 波浪底部 -->
      <div class="wave-wrap">
        <svg class="wave" viewBox="0 0 1440 120" preserveAspectRatio="none">
          <path d="M0,60 C360,120 720,0 1080,60 C1260,90 1380,40 1440,60 L1440,120 L0,120 Z" fill="rgba(255,255,255,0.03)"/>
          <path d="M0,80 C320,30 640,100 960,50 C1120,30 1320,70 1440,50 L1440,120 L0,120 Z" fill="rgba(255,255,255,0.02)"/>
        </svg>
      </div>

      <div class="left-content">
        <div class="logo-badge">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="28" height="28">
            <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/><path d="M8 7h8M8 11h6"/>
          </svg>
        </div>
        <h2 class="left-title">Smart Library</h2>
        <p class="left-subtitle">智慧图书管理系统</p>

        <!-- 5个小人 -->
        <div class="characters-row">
          <div v-for="(ch, i) in characters" :key="i" class="char-wrapper" :style="{ animationDelay: i * 0.2 + 's' }">
            <svg viewBox="0 0 100 120" class="char-svg">
              <!-- 身体 -->
              <ellipse cx="50" cy="70" :rx="ch.bodyRx" :ry="ch.bodyRy" :fill="ch.bodyColor"/>
              <ellipse cx="50" cy="74" :rx="ch.bodyRx - 8" :ry="ch.bodyRy - 8" :fill="ch.bodyLight"/>
              <!-- 手 -->
              <g :class="{ covering: showPassword }" class="char-hands">
                <ellipse :cx="50 - ch.bodyRx + 2" cy="65" rx="10" ry="7" :fill="ch.handColor" class="hand-l"/>
                <ellipse :cx="50 + ch.bodyRx - 2" cy="65" rx="10" ry="7" :fill="ch.handColor" class="hand-r"/>
              </g>
              <!-- 眼睛 -->
              <g class="char-eyes" :class="{ closed: showPassword }">
                <circle :cx="50 - ch.eyeGap" cy="58" :r="ch.eyeSize" fill="white"/>
                <circle :cx="50 + ch.eyeGap" cy="58" :r="ch.eyeSize" fill="white"/>
                <circle :cx="50 - ch.eyeGap + eyeX" :cy="58 + eyeY" :r="ch.pupilSize" fill="#1E1B4B"/>
                <circle :cx="50 + ch.eyeGap + eyeX" :cy="58 + eyeY" :r="ch.pupilSize" fill="#1E1B4B"/>
                <circle :cx="50 - ch.eyeGap + eyeX * 0.3 + 2" :cy="56 + eyeY * 0.3" :r="ch.pupilSize * 0.35" fill="white"/>
                <circle :cx="50 + ch.eyeGap + eyeX * 0.3 + 2" :cy="56 + eyeY * 0.3" :r="ch.pupilSize * 0.35" fill="white"/>
              </g>
              <!-- 闭眼 -->
              <g class="char-closed-eyes" :class="{ show: showPassword }">
                <path :d="`M${50 - ch.eyeGap - ch.eyeSize + 2} 58 Q${50 - ch.eyeGap} 64 ${50 - ch.eyeGap + ch.eyeSize - 2} 58`" stroke="#1E1B4B" stroke-width="2.5" fill="none" stroke-linecap="round"/>
                <path :d="`M${50 + ch.eyeGap - ch.eyeSize + 2} 58 Q${50 + ch.eyeGap} 64 ${50 + ch.eyeGap + ch.eyeSize - 2} 58`" stroke="#1E1B4B" stroke-width="2.5" fill="none" stroke-linecap="round"/>
              </g>
              <!-- 嘴巴 -->
              <path :d="ch.mouth" :stroke="ch.mouthColor" stroke-width="2.5" fill="none" stroke-linecap="round"/>
              <!-- 脚 -->
              <ellipse :cx="50 - ch.footGap" cy="100" rx="12" ry="6" :fill="ch.footColor"/>
              <ellipse :cx="50 + ch.footGap" cy="100" rx="12" ry="6" :fill="ch.footColor"/>
            </svg>
            <div class="char-shadow" :style="{ background: ch.bodyColor }"></div>
          </div>
        </div>

        <p class="left-hint">移动鼠标试试 ~</p>
      </div>

      <!-- 背景光晕 -->
      <div class="left-bg">
        <div class="bg-circle c1"></div>
        <div class="bg-circle c2"></div>
        <div class="bg-circle c3"></div>
      </div>
    </div>

    <!-- 右侧：表单区域 -->
    <div class="right-panel">
      <div class="form-container">
        <div class="form-header">
          <h1>{{ activeTab === 'login' ? '欢迎回来' : '创建账号' }}</h1>
          <p>{{ activeTab === 'login' ? '登录您的账号继续使用' : '注册一个新账号开始使用' }}</p>
        </div>

        <div class="tab-switch">
          <button class="tab-item" :class="{ active: activeTab === 'login' }" @click="activeTab = 'login'">登录</button>
          <button class="tab-item" :class="{ active: activeTab === 'register' }" @click="activeTab = 'register'">注册</button>
          <div class="tab-slider" :style="{ transform: activeTab === 'login' ? 'translateX(0)' : 'translateX(100%)' }"></div>
        </div>

        <!-- Login Form -->
        <div v-if="activeTab === 'login'" class="form-section">
          <div class="form-group">
            <label>用户名</label>
            <div class="input-box">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
              <input v-model="loginForm.username" type="text" placeholder="请输入用户名" @keydown.enter="handleLogin" />
            </div>
          </div>
          <div class="form-group">
            <label>密码</label>
            <div class="input-box">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
              <input v-model="loginForm.password" :type="showPassword ? 'text' : 'password'" placeholder="请输入密码" @keydown.enter="handleLogin" />
              <button class="eye-btn" @click="showPassword = !showPassword" type="button">
                <svg v-if="!showPassword" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
                <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"/><line x1="1" y1="1" x2="23" y2="23"/></svg>
              </button>
            </div>
          </div>
          <button class="submit-btn" :class="{ loading }" :disabled="loading" @click="handleLogin">
            <span v-if="loading" class="btn-spinner"></span>
            <span v-else>登 录</span>
          </button>
        </div>

        <!-- Register Form -->
        <div v-if="activeTab === 'register'" class="form-section">
          <div class="form-group">
            <label>用户名</label>
            <div class="input-box">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
              <input v-model="registerForm.username" type="text" placeholder="请输入用户名（3-30个字符）" />
            </div>
          </div>
          <div class="form-group">
            <label>密码</label>
            <div class="input-box">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
              <input v-model="registerForm.password" :type="showPassword ? 'text' : 'password'" placeholder="请输入密码（6-50个字符）" />
              <button class="eye-btn" @click="showPassword = !showPassword" type="button">
                <svg v-if="!showPassword" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
                <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"/><line x1="1" y1="1" x2="23" y2="23"/></svg>
              </button>
            </div>
          </div>
          <div class="form-group">
            <label>真实姓名 <span class="optional">选填</span></label>
            <div class="input-box">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
              <input v-model="registerForm.realName" type="text" placeholder="请输入真实姓名" />
            </div>
          </div>
          <div class="form-group">
            <label>邮箱 <span class="optional">选填</span></label>
            <div class="input-box">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/><polyline points="22,6 12,13 2,6"/></svg>
              <input v-model="registerForm.email" type="email" placeholder="请输入邮箱" />
            </div>
          </div>
          <div class="role-hint">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14"><circle cx="12" cy="12" r="10"/><line x1="12" y1="16" x2="12" y2="12"/><line x1="12" y1="8" x2="12.01" y2="8"/></svg>
            <span>注册后默认为<strong>读者</strong>角色，可借阅和预约图书</span>
          </div>
          <button class="submit-btn" :class="{ loading }" :disabled="loading" @click="handleRegister">
            <span v-if="loading" class="btn-spinner"></span>
            <span v-else>注 册</span>
          </button>
        </div>

        <div class="form-footer">
<!--          <p>默认管理员: admin / admin123</p>-->
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useMessage } from 'naive-ui'
import { useUserStore } from '@/stores/user'
import { register } from '@/api/auth'

const router = useRouter()
const message = useMessage()
const userStore = useUserStore()

const activeTab = ref('login')
const loading = ref(false)
const showPassword = ref(false)
const eyeX = ref(0)
const eyeY = ref(0)

const characters = [
  { bodyRx: 30, bodyRy: 28, eyeGap: 10, eyeSize: 10, pupilSize: 5, footGap: 10, bodyColor: '#8B5CF6', bodyLight: '#A78BFA', handColor: '#7C3AED', footColor: '#7C3AED', mouthColor: '#F97316', mouth: 'M42 76 Q50 82 58 76' },
  { bodyRx: 28, bodyRy: 26, eyeGap: 9, eyeSize: 9, pupilSize: 4.5, footGap: 9, bodyColor: '#EC4899', bodyLight: '#F472B6', handColor: '#DB2777', footColor: '#DB2777', mouthColor: '#FB923C', mouth: 'M43 74 Q50 79 57 74' },
  { bodyRx: 32, bodyRy: 30, eyeGap: 11, eyeSize: 11, pupilSize: 5.5, footGap: 11, bodyColor: '#06B6D4', bodyLight: '#22D3EE', handColor: '#0891B2', footColor: '#0891B2', mouthColor: '#FBBF24', mouth: 'M41 78 Q50 85 59 78' },
  { bodyRx: 26, bodyRy: 24, eyeGap: 8, eyeSize: 8, pupilSize: 4, footGap: 8, bodyColor: '#F59E0B', bodyLight: '#FBBF24', handColor: '#D97706', footColor: '#D97706', mouthColor: '#EF4444', mouth: 'M44 72 Q50 77 56 72' },
  { bodyRx: 29, bodyRy: 27, eyeGap: 10, eyeSize: 10, pupilSize: 5, footGap: 10, bodyColor: '#10B981', bodyLight: '#34D399', handColor: '#059669', footColor: '#059669', mouthColor: '#F97316', mouth: 'M42 75 Q50 81 58 75' }
]

function starStyle(n) {
  const x = (n * 37 + 13) % 100
  const y = (n * 53 + 7) % 100
  const size = 1 + (n % 3)
  const delay = (n * 0.3) % 5
  const duration = 2 + (n % 4)
  return { left: x + '%', top: y + '%', width: size + 'px', height: size + 'px', animationDelay: delay + 's', animationDuration: duration + 's' }
}

const loginForm = reactive({ username: 'admin', password: 'admin123' })
const registerForm = reactive({ username: '', password: '', realName: '', email: '' })

function handleMouseMove(e) {
  const leftPanel = document.querySelector('.left-panel')
  if (!leftPanel) return
  const rect = leftPanel.getBoundingClientRect()
  const cx = rect.left + rect.width / 2
  const cy = rect.top + rect.height * 0.38
  const dx = e.clientX - cx
  const dy = e.clientY - cy
  const maxDist = 200
  const dist = Math.sqrt(dx * dx + dy * dy)
  const factor = Math.min(dist / maxDist, 1)
  eyeX.value = (dx / (dist || 1)) * factor * 5
  eyeY.value = (dy / (dist || 1)) * factor * 4
}

async function handleLogin() {
  if (!loginForm.username || !loginForm.password) { message.warning('请输入用户名和密码'); return }
  loading.value = true
  try { const res = await userStore.login({ ...loginForm }); if (res.code === 200) { message.success('登录成功'); router.push('/') } }
  catch (error) { message.error(error.message || '登录失败') }
  finally { loading.value = false }
}

async function handleRegister() {
  if (!registerForm.username || !registerForm.password) { message.warning('请输入用户名和密码'); return }
  if (registerForm.username.length < 3) { message.warning('用户名至少3个字符'); return }
  if (registerForm.password.length < 6) { message.warning('密码至少6个字符'); return }
  loading.value = true
  try {
    const res = await register({ ...registerForm })
    if (res.code === 200) {
      // 注册后后端已自动登录，存储用户信息到store
      userStore.userInfo = res.data
      userStore.roles = res.data.roles || []
      userStore.permissions = res.data.permissions || []
      userStore.token = localStorage.getItem('token') || 'logged-in'
      message.success('注册成功')
      router.push('/')
    }
  }
  catch (error) { message.error(error.message || '注册失败') }
  finally { loading.value = false }
}
</script>

<style scoped lang="scss">
.login-wrapper {
  width: 100%;
  height: 100vh;
  display: flex;
  overflow: hidden;
}

// ====== 左侧面板 ======
.left-panel {
  flex: 1;
  min-width: 0;
  background: linear-gradient(135deg, #0f0c29 0%, #302b63 50%, #24243e 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

// 星星
.stars {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.star {
  position: absolute;
  background: #fff;
  border-radius: 50%;
  animation: twinkle 3s ease-in-out infinite;
}

@keyframes twinkle {
  0%, 100% { opacity: 0.1; transform: scale(0.8); }
  50% { opacity: 0.8; transform: scale(1.2); }
}

// 波浪
.wave-wrap {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  pointer-events: none;
}

.wave {
  display: block;
  width: 100%;
  height: 80px;
}

// 内容
.left-content {
  position: relative;
  z-index: 2;
  text-align: center;
}

.logo-badge {
  width: 52px;
  height: 52px;
  margin: 0 auto 16px;
  background: linear-gradient(135deg, #8B5CF6, #6366F1);
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  box-shadow: 0 4px 20px rgba(139, 92, 246, 0.4);
}

.left-title {
  color: #fff;
  font-size: 26px;
  font-weight: 700;
  margin: 0 0 4px;
  letter-spacing: 2px;
}

.left-subtitle {
  color: rgba(255, 255, 255, 0.45);
  font-size: 13px;
  margin: 0 0 36px;
}

.left-hint {
  color: rgba(255, 255, 255, 0.25);
  font-size: 11px;
  margin-top: 28px;
  letter-spacing: 1px;
}

// 小人
.characters-row {
  display: flex;
  align-items: flex-end;
  justify-content: center;
  gap: 8px;
}

.char-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  animation: charBounce 2.5s ease-in-out infinite;
}

@keyframes charBounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.char-svg {
  width: 76px;
  height: 92px;
  filter: drop-shadow(0 6px 16px rgba(0, 0, 0, 0.4));
}

.char-shadow {
  width: 36px;
  height: 7px;
  border-radius: 50%;
  opacity: 0.15;
  margin-top: -1px;
  animation: shadowPulse 2.5s ease-in-out infinite;
}

@keyframes shadowPulse {
  0%, 100% { transform: scaleX(1); opacity: 0.15; }
  50% { transform: scaleX(0.6); opacity: 0.06; }
}

.char-eyes { transition: opacity 0.2s; &.closed { opacity: 0; } }
.char-closed-eyes { opacity: 0; transition: opacity 0.2s; &.show { opacity: 1; } }

.char-hands {
  .hand-l, .hand-r { transition: all 0.3s ease; }
  &.covering {
    .hand-l { transform: translate(14px, -12px); }
    .hand-r { transform: translate(-14px, -12px); }
  }
}

// 背景光晕
.left-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
}

.bg-circle {
  position: absolute;
  border-radius: 50%;
  filter: blur(60px);

  &.c1 { width: 350px; height: 350px; background: rgba(139, 92, 246, 0.15); top: -100px; right: -80px; animation: bgF 10s ease-in-out infinite; }
  &.c2 { width: 280px; height: 280px; background: rgba(236, 72, 153, 0.1); bottom: -80px; left: -60px; animation: bgF 12s ease-in-out infinite reverse; }
  &.c3 { width: 200px; height: 200px; background: rgba(6, 182, 212, 0.1); top: 50%; left: 50%; animation: bgF 8s ease-in-out infinite; }
}

@keyframes bgF {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(20px, -20px) scale(1.1); }
}

// ====== 右侧面板 ======
.right-panel {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  padding: 40px;
}

.form-container {
  width: 100%;
  max-width: 400px;
}

.form-header {
  margin-bottom: 28px;
  h1 { font-size: 24px; font-weight: 700; color: #1e293b; margin: 0 0 6px; }
  p { font-size: 13px; color: #94a3b8; margin: 0; }
}

.tab-switch {
  display: flex;
  background: #f1f5f9;
  border-radius: 10px;
  padding: 3px;
  margin-bottom: 24px;
  position: relative;

  .tab-item {
    flex: 1; padding: 9px; text-align: center; font-size: 14px; font-weight: 500;
    color: #64748b; background: transparent; border: none; cursor: pointer;
    position: relative; z-index: 1; transition: color 0.3s;
    &.active { color: #1e293b; }
  }

  .tab-slider {
    position: absolute; top: 3px; left: 3px;
    width: calc(50% - 3px); height: calc(100% - 6px);
    background: #fff; border-radius: 8px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
    transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  }
}

.form-section { animation: formIn 0.3s ease; }
@keyframes formIn { from { opacity: 0; transform: translateY(8px); } to { opacity: 1; transform: translateY(0); } }

.form-group {
  margin-bottom: 16px;
  label {
    display: block; font-size: 13px; font-weight: 500; color: #374151; margin-bottom: 5px;
    .optional { color: #9ca3af; font-weight: 400; }
  }
}

.input-box {
  display: flex; align-items: center; background: #f8fafc;
  border: 2px solid #e2e8f0; border-radius: 10px; padding: 0 12px;
  transition: all 0.2s;

  &:focus-within { border-color: #8B5CF6; background: #fff; box-shadow: 0 0 0 3px rgba(139, 92, 246, 0.1); }

  svg { width: 17px; height: 17px; color: #94a3b8; flex-shrink: 0; }

  input {
    flex: 1; border: none; background: transparent; padding: 11px 8px;
    font-size: 14px; color: #1e293b; outline: none;
    &::placeholder { color: #94a3b8; }
  }
}

.eye-btn {
  background: transparent; border: none; padding: 4px; cursor: pointer;
  color: #94a3b8; display: flex; align-items: center; justify-content: center;
  transition: color 0.2s;
  &:hover { color: #64748b; }
  svg { width: 17px; height: 17px; }
}

.submit-btn {
  width: 100%; padding: 12px;
  background: linear-gradient(135deg, #8B5CF6 0%, #7C3AED 100%);
  color: #fff; border: none; border-radius: 10px;
  font-size: 15px; font-weight: 600; cursor: pointer;
  transition: all 0.2s; margin-top: 4px;

  &:hover:not(:disabled) { transform: translateY(-1px); box-shadow: 0 6px 20px rgba(139, 92, 246, 0.4); }
  &:active:not(:disabled) { transform: translateY(0); }
  &:disabled { opacity: 0.6; cursor: not-allowed; }
}

.btn-spinner {
  display: inline-block; width: 18px; height: 18px;
  border: 2px solid rgba(255, 255, 255, 0.3); border-top-color: #fff;
  border-radius: 50%; animation: spin 0.8s linear infinite;
}

@keyframes spin { to { transform: rotate(360deg); } }

.form-footer {
  margin-top: 20px; text-align: center;
  p { font-size: 12px; color: #94a3b8; margin: 0; }
}

.role-hint {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  background: #f0f9ff;
  border: 1px solid #bae6fd;
  border-radius: 8px;
  margin-bottom: 12px;
  font-size: 12px;
  color: #0369a1;

  svg { flex-shrink: 0; color: #0ea5e9; }
  strong { color: #0284c7; }
}

@media (max-width: 860px) {
  .left-panel { display: none; }
  .right-panel { width: 100%; }
}
</style>
