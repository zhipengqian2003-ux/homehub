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
  return true
})

export default router
