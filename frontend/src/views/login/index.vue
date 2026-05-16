<template>
  <div class="login-wrapper">
    <div class="login-bg">
      <div class="bg-shape bg-shape-1"></div>
      <div class="bg-shape bg-shape-2"></div>
      <div class="bg-shape bg-shape-3"></div>
    </div>

    <div class="login-container">
      <div class="login-card">
        <div class="card-header">
          <div class="logo-icon">
            <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M8 7h8M8 11h6" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            </svg>
          </div>
          <h1 class="system-title">图书管理系统</h1>
          <p class="system-subtitle">Book Management System</p>
        </div>

        <div class="tab-switch">
          <div
            class="tab-item"
            :class="{ active: activeTab === 'login' }"
            @click="activeTab = 'login'"
          >
            登录
          </div>
          <div
            class="tab-item"
            :class="{ active: activeTab === 'register' }"
            @click="activeTab = 'register'"
          >
            注册
          </div>
          <div class="tab-indicator" :style="{ left: activeTab === 'login' ? '0' : '50%' }"></div>
        </div>

        <!-- Login Form -->
        <div v-if="activeTab === 'login'" class="form-section">
          <div class="input-group">
            <div class="input-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                <circle cx="12" cy="7" r="4"/>
              </svg>
            </div>
            <input
              v-model="loginForm.username"
              type="text"
              placeholder="请输入用户名"
              @keydown.enter="handleLogin"
            />
          </div>

          <div class="input-group">
            <div class="input-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
              </svg>
            </div>
            <input
              v-model="loginForm.password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="请输入密码"
              @keydown.enter="handleLogin"
            />
            <div class="input-action" @click="showPassword = !showPassword">
              <svg v-if="!showPassword" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                <circle cx="12" cy="12" r="3"/>
              </svg>
              <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"/>
                <line x1="1" y1="1" x2="23" y2="23"/>
              </svg>
            </div>
          </div>

          <div class="captcha-wrapper">
            <SliderCaptcha ref="loginCaptchaRef" @success="loginCaptchaVerified = true" @fail="loginCaptchaVerified = false" />
          </div>

          <button
            class="submit-btn"
            :class="{ loading: loading }"
            :disabled="loading || !loginCaptchaVerified"
            @click="handleLogin"
          >
            <span v-if="loading" class="btn-spinner"></span>
            <span v-else>登 录</span>
          </button>
        </div>

        <!-- Register Form -->
        <div v-if="activeTab === 'register'" class="form-section">
          <div class="input-group">
            <div class="input-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                <circle cx="12" cy="7" r="4"/>
              </svg>
            </div>
            <input
              v-model="registerForm.username"
              type="text"
              placeholder="请输入用户名（3-30个字符）"
            />
          </div>

          <div class="input-group">
            <div class="input-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
              </svg>
            </div>
            <input
              v-model="registerForm.password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="请输入密码（6-50个字符）"
            />
          </div>

          <div class="input-group">
            <div class="input-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                <circle cx="12" cy="7" r="4"/>
              </svg>
            </div>
            <input
              v-model="registerForm.realName"
              type="text"
              placeholder="请输入真实姓名（选填）"
            />
          </div>

          <div class="input-group">
            <div class="input-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/>
                <polyline points="22,6 12,13 2,6"/>
              </svg>
            </div>
            <input
              v-model="registerForm.email"
              type="email"
              placeholder="请输入邮箱（选填）"
            />
          </div>

          <div class="captcha-wrapper">
            <SliderCaptcha ref="registerCaptchaRef" @success="registerCaptchaVerified = true" @fail="registerCaptchaVerified = false" />
          </div>

          <button
            class="submit-btn"
            :class="{ loading: loading }"
            :disabled="loading || !registerCaptchaVerified"
            @click="handleRegister"
          >
            <span v-if="loading" class="btn-spinner"></span>
            <span v-else>注 册</span>
          </button>
        </div>

        <div class="card-footer">
          <p>默认管理员: admin / admin123</p>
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
import SliderCaptcha from '@/components/SliderCaptcha.vue'

const router = useRouter()
const message = useMessage()
const userStore = useUserStore()

const activeTab = ref('login')
const loading = ref(false)
const showPassword = ref(false)
const loginCaptchaVerified = ref(false)
const registerCaptchaVerified = ref(false)
const loginCaptchaRef = ref(null)
const registerCaptchaRef = ref(null)

const loginForm = reactive({
  username: 'admin',
  password: 'admin123'
})

const registerForm = reactive({
  username: '',
  password: '',
  realName: '',
  email: ''
})

async function handleLogin() {
  if (!loginForm.username || !loginForm.password) {
    message.warning('请输入用户名和密码')
    return
  }

  if (!loginCaptchaVerified.value) {
    message.warning('请先完成滑块验证')
    return
  }

  loading.value = true
  try {
    const res = await userStore.login(loginForm)
    if (res.code === 200) {
      message.success('登录成功')
      router.push('/')
    }
  } catch (error) {
    message.error(error.message || '登录失败')
    loginCaptchaRef.value?.reset()
    loginCaptchaVerified.value = false
  } finally {
    loading.value = false
  }
}

async function handleRegister() {
  if (!registerForm.username || !registerForm.password) {
    message.warning('请输入用户名和密码')
    return
  }

  if (registerForm.username.length < 3) {
    message.warning('用户名至少3个字符')
    return
  }

  if (registerForm.password.length < 6) {
    message.warning('密码至少6个字符')
    return
  }

  if (!registerCaptchaVerified.value) {
    message.warning('请先完成滑块验证')
    return
  }

  loading.value = true
  try {
    const res = await register(registerForm)
    if (res.code === 200) {
      message.success('注册成功')
      router.push('/')
    }
  } catch (error) {
    message.error(error.message || '注册失败')
    registerCaptchaRef.value?.reset()
    registerCaptchaVerified.value = false
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.login-wrapper {
  width: 100%;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0c1426 0%, #1a2742 50%, #0d1b2e 100%);
  position: relative;
  overflow: hidden;
}

.login-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;

  .bg-shape {
    position: absolute;
    border-radius: 50%;
    filter: blur(80px);
    opacity: 0.3;
  }

  .bg-shape-1 {
    width: 500px;
    height: 500px;
    background: #3b82f6;
    top: -150px;
    right: -100px;
    animation: float 8s ease-in-out infinite;
  }

  .bg-shape-2 {
    width: 400px;
    height: 400px;
    background: #8b5cf6;
    bottom: -100px;
    left: -100px;
    animation: float 10s ease-in-out infinite reverse;
  }

  .bg-shape-3 {
    width: 300px;
    height: 300px;
    background: #06b6d4;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    animation: float 12s ease-in-out infinite;
  }
}

@keyframes float {
  0%, 100% { transform: translateY(0) scale(1); }
  50% { transform: translateY(-30px) scale(1.05); }
}

.login-container {
  position: relative;
  z-index: 10;
}

.login-card {
  width: 420px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.3);
}

.card-header {
  text-align: center;
  margin-bottom: 30px;

  .logo-icon {
    width: 60px;
    height: 60px;
    margin: 0 auto 16px;
    background: linear-gradient(135deg, #3b82f6, #8b5cf6);
    border-radius: 16px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;

    svg {
      width: 32px;
      height: 32px;
    }
  }

  .system-title {
    font-size: 24px;
    font-weight: 700;
    color: #1e293b;
    margin: 0;
  }

  .system-subtitle {
    font-size: 13px;
    color: #94a3b8;
    margin: 6px 0 0;
  }
}

.tab-switch {
  display: flex;
  background: #f1f5f9;
  border-radius: 12px;
  padding: 4px;
  margin-bottom: 24px;
  position: relative;

  .tab-item {
    flex: 1;
    text-align: center;
    padding: 10px 0;
    cursor: pointer;
    font-size: 14px;
    font-weight: 500;
    color: #64748b;
    transition: color 0.3s;
    position: relative;
    z-index: 1;

    &.active {
      color: #1e293b;
    }
  }

  .tab-indicator {
    position: absolute;
    top: 4px;
    width: 50%;
    height: calc(100% - 8px);
    background: white;
    border-radius: 10px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
    transition: left 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  }
}

.form-section {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.input-group {
  display: flex;
  align-items: center;
  background: #f8fafc;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  padding: 0 16px;
  margin-bottom: 16px;
  transition: all 0.3s;

  &:focus-within {
    border-color: #3b82f6;
    background: white;
    box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.1);
  }

  .input-icon {
    width: 20px;
    height: 20px;
    color: #94a3b8;
    flex-shrink: 0;

    svg {
      width: 100%;
      height: 100%;
    }
  }

  input {
    flex: 1;
    border: none;
    background: transparent;
    padding: 14px 12px;
    font-size: 14px;
    color: #1e293b;
    outline: none;

    &::placeholder {
      color: #94a3b8;
    }
  }

  .input-action {
    width: 20px;
    height: 20px;
    color: #94a3b8;
    cursor: pointer;
    flex-shrink: 0;
    transition: color 0.2s;

    &:hover {
      color: #64748b;
    }

    svg {
      width: 100%;
      height: 100%;
    }
  }
}

.captcha-wrapper {
  margin-bottom: 20px;
}

.submit-btn {
  width: 100%;
  padding: 14px;
  background: linear-gradient(135deg, #3b82f6, #8b5cf6);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  overflow: hidden;

  &:hover:not(:disabled) {
    transform: translateY(-2px);
    box-shadow: 0 8px 20px rgba(59, 130, 246, 0.4);
  }

  &:active:not(:disabled) {
    transform: translateY(0);
  }

  &:disabled {
    opacity: 0.6;
    cursor: not-allowed;
  }

  &.loading {
    pointer-events: none;
  }
}

.btn-spinner {
  display: inline-block;
  width: 20px;
  height: 20px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.card-footer {
  margin-top: 24px;
  text-align: center;

  p {
    font-size: 12px;
    color: #94a3b8;
    margin: 0;
  }
}
</style>
