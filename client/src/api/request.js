import axios from 'axios'
import router from '../router'

// 与 vite.config.js / .env 中的 API_PREFIX 保持一致（开发环境为空，生产为 /homehub）。
// 本前端只调用 meal 模块，接口统一位于 <API_PREFIX>/api/meal 下。
const API_PREFIX = (import.meta.env.API_PREFIX || '').replace(/\/+$/, '')

const request = axios.create({
  baseURL: `${API_PREFIX}/api/meal`,
  timeout: 10000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      router.push('/login')
    }
    return Promise.reject(error)
  }
)

export default request
