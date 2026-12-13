import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  // 统一前缀：与后端 context-path 保持一致（dev / prod 默认都是 /homehub）
  const apiPrefix = (env.API_PREFIX || '').replace(/\/+$/, '')
  // 视频前端 Web 部署路径固定为 /video；打包进 Capacitor APK 时用 VITE_BASE_PATH=/（资源在 WebView 根目录）
  const basePath = env.VITE_BASE_PATH
    ? env.VITE_BASE_PATH.replace(/\/*$/, '/')
    : '/video/'

  return {
    plugins: [vue()],
    base: basePath,
    // 让业务代码也能通过 import.meta.env.API_PREFIX 读取
    envPrefix: ['VITE_', 'API_'],
    server: {
      host: '0.0.0.0',
      port: 5174,
      proxy: {
        // video 模块 REST：登录、注册等（后端 dev 端口 8080）
        [`${apiPrefix}/api/video`]: {
          target: 'http://localhost:8080',
          changeOrigin: true
        },
        // WebRTC 信令 WebSocket：<API_PREFIX>/api/ws
        [`${apiPrefix}/api/ws`]: {
          target: 'ws://localhost:8080',
          ws: true,
          changeOrigin: true
        }
      }
    }
  }
})
