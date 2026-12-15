import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { noAuth: true }
  },
  {
    path: '/call/:room',
    name: 'Call',
    component: () => import('../views/Call.vue'),
    props: true
  }
]

// Web 部署时 base 为 /video/；打进 Capacitor APK 时为 /（见 vite.config.js 的 VITE_BASE_PATH）
const base = import.meta.env.BASE_URL.replace(/\/+$/, '')
const configuredAndroidRoom = import.meta.env.MODE === 'capacitor'
  ? String(import.meta.env.VITE_ANDROID_DEFAULT_ROOM || '').trim()
  : ''
const androidDefaultRoom = /^[A-Za-z0-9_-]{1,64}$/.test(configuredAndroidRoom)
  ? configuredAndroidRoom
  : ''
let openedAndroidDefaultRoom = false

const router = createRouter({
  history: createWebHistory(base || '/'),
  routes
})

router.beforeEach((to) => {
  const token = localStorage.getItem('videoToken')
  if (to.meta.noAuth) {
    // 已登录时不再停留在登录页
    return token ? { path: '/' } : true
  }
  if (!token) return { path: '/login', query: { redirect: to.fullPath } }

  // APK only: open the configured room once on app startup. Returning home after
  // leaving a call should still show the room entry screen.
  if (androidDefaultRoom && to.path === '/' && !openedAndroidDefaultRoom) {
    openedAndroidDefaultRoom = true
    return { name: 'Call', params: { room: androidDefaultRoom } }
  }

  return true
})

export default router
