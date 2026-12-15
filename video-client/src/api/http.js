// 统一前缀（dev / prod 默认都是 /homehub），与 vite.config.js 的 envPrefix 保持一致。
// 本前端只调用 video 模块，接口统一位于 <API_PREFIX>/api/video 下。
const API_PREFIX = (import.meta.env.API_PREFIX || '').replace(/\/+$/, '')
// Web 部署用同源相对路径；Capacitor APK 里页面源是 localhost，必须用 VITE_API_BASE_URL 指向宿主机
const API_BASE = (import.meta.env.VITE_API_BASE_URL || `${API_PREFIX}/api/video`).replace(/\/+$/, '')

/**
 * 轻量 fetch 封装：自动携带 JWT，统一解析 { error } 错误格式。
 * 与 dinner 前端共用同一套后端接口。
 */
export async function request(path, options = {}) {
  const headers = { ...(options.headers || {}) }
  if (options.body && !headers['Content-Type']) {
    headers['Content-Type'] = 'application/json'
  }

  const token = localStorage.getItem('videoToken')
  if (token) {
    headers.Authorization = `Bearer ${token}`
  }

  const response = await fetch(`${API_BASE}${path}`, { ...options, headers })

  let data = null
  try {
    data = await response.json()
  } catch {
    // 204 或非 JSON 响应
  }

  if (!response.ok) {
    if (response.status === 401) {
      localStorage.removeItem('videoToken')
      localStorage.removeItem('videoUser')
    }
    throw new Error(data?.error || `请求失败（${response.status}）`)
  }

  return data
}
