import axios from 'axios'

const service = axios.create({
  baseURL: '/api',
  timeout: 30000
})

service.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

service.interceptors.response.use(
  (response) => {
    // 从响应头获取Sa-Token
    const satoken = response.headers['satoken'] || response.headers['authorization']
    if (satoken) {
      const token = satoken.replace('Bearer ', '')
      localStorage.setItem('token', token)
    }

    const res = response.data
    if (res.code && res.code !== 200) {
      if (res.code === 401) {
        localStorage.removeItem('token')
        window.location.href = '/login'
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  (error) => {
    if (error.response) {
      if (error.response.status === 401) {
        localStorage.removeItem('token')
        window.location.href = '/login'
      }
      if (error.response.status === 403) {
        // 权限不足，不跳转，让调用方处理
        return Promise.reject(new Error(error.response.data?.message || '权限不足'))
      }
    }
    return Promise.reject(error)
  }
)

export default service
