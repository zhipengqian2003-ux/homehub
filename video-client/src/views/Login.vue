<template>
  <div class="auth-shell">
    <header class="app-bar">
      <router-link class="brand-lockup" to="/" aria-label="HomeHub 首页">
        <span class="brand-mark"><AppIcon name="video" /></span>
        <span class="brand-name">HomeHub</span>
      </router-link>
    </header>

    <main class="auth-layout">
      <section class="login-panel">
        <div class="panel-heading">
          <span class="section-kicker">视频通话</span>
          <h1>{{ mode === 'login' ? '登录' : '注册' }}</h1>
        </div>

        <div class="mode-switch" role="tablist" aria-label="登录或注册">
          <button role="tab" :aria-selected="mode === 'login'" :class="{ active: mode === 'login' }" @click="mode = 'login'">登录</button>
          <button role="tab" :aria-selected="mode === 'register'" :class="{ active: mode === 'register' }" @click="mode = 'register'">注册</button>
        </div>

        <form class="auth-form" @submit.prevent="submit">
          <label class="field">
            <span>用户名</span>
            <span class="field-control">
              <AppIcon name="user" />
              <input v-model="form.username" autocomplete="username" maxlength="50" placeholder="输入用户名" required />
            </span>
          </label>
          <label class="field">
            <span>密码</span>
            <span class="field-control">
              <AppIcon name="lock" />
              <input
                v-model="form.password"
                type="password"
                :autocomplete="mode === 'login' ? 'current-password' : 'new-password'"
                maxlength="100"
                placeholder="输入密码"
                required
              />
            </span>
          </label>

          <p v-if="error" class="error-text" role="alert">{{ error }}</p>

          <button class="primary-btn" type="submit" :disabled="loading">
            <span>{{ loading ? '请稍候…' : mode === 'login' ? '登录' : '注册并登录' }}</span>
            <AppIcon name="arrow-right" />
          </button>
        </form>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppIcon from '../components/AppIcon.vue'
import { login, register } from '../api/user'
import { requestWebFullscreen } from '../utils/webFullscreen'

const router = useRouter()
const route = useRoute()

const mode = ref('login')
const loading = ref(false)
const error = ref('')
const form = ref({ username: localStorage.getItem('loginUsername') || '', password: '' })

async function submit() {
  error.value = ''
  const username = form.value.username.trim()
  if (!username || !form.value.password) {
    error.value = '请输入用户名和密码'
    return
  }

  loading.value = true
  if (typeof route.query.redirect === 'string' && route.query.redirect.includes('/call/')) {
    requestWebFullscreen()
  }
  localStorage.setItem('loginUsername', username)
  try {
    const action = mode.value === 'login' ? login : register
    const data = await action(username, form.value.password)
    localStorage.setItem('token', data.token)
    localStorage.setItem('user', JSON.stringify(data.user))
    router.replace(typeof route.query.redirect === 'string' ? route.query.redirect : '/')
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-shell {
  --line: rgba(255, 255, 255, 0.09);
  display: flex;
  width: 100%;
  min-height: 100%;
  flex-direction: column;
  padding: 0 clamp(18px, 5vw, 72px);
  color: #f4f4f6;
  background: radial-gradient(ellipse at 50% 38%, rgba(103, 76, 194, 0.16), transparent 46%), #0c0e13;
}

.app-bar { display: flex; height: 68px; flex: 0 0 auto; align-items: center; border-bottom: 1px solid var(--line); }
.brand-lockup { display: inline-flex; align-items: center; gap: 10px; color: inherit; text-decoration: none; }
.brand-mark { display: grid; width: 34px; height: 34px; place-items: center; border: 1px solid rgba(198, 180, 255, 0.32); border-radius: 12px; background: linear-gradient(145deg, #8d78ea, #51418e); color: white; font-size: 17px; box-shadow: 0 5px 18px rgba(105, 83, 191, 0.22); }
.brand-name { font-size: 15px; font-weight: 650; letter-spacing: -0.03em; }

.auth-layout { display: grid; width: min(100%, 420px); flex: 1 0 auto; place-items: center; align-self: center; padding: 36px 0; }
.login-panel { width: 100%; padding: clamp(24px, 4vw, 38px); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 24px; background: linear-gradient(145deg, rgba(27, 29, 38, 0.96), rgba(19, 21, 28, 0.98)); box-shadow: 0 28px 80px rgba(0, 0, 0, 0.28), inset 0 1px rgba(255, 255, 255, 0.04); }
.panel-heading { margin-bottom: 22px; }
.section-kicker { color: #a9a2c9; font-size: 11px; font-weight: 650; letter-spacing: 0.12em; }
.panel-heading h1 { margin: 8px 0 0; font-size: 28px; font-weight: 600; letter-spacing: -0.04em; }

.mode-switch { display: grid; grid-template-columns: 1fr 1fr; gap: 4px; padding: 4px; margin-bottom: 20px; border: 1px solid rgba(255, 255, 255, 0.06); border-radius: 15px; background: rgba(7, 8, 12, 0.55); }
.mode-switch button { height: 38px; border: 0; border-radius: 11px; background: transparent; color: #9296a1; font-size: 13px; }
.mode-switch button.active { background: #302b40; color: #f1edff; box-shadow: inset 0 0 0 1px rgba(200, 185, 255, 0.12); }

.auth-form { display: grid; gap: 15px; }
.field { display: grid; gap: 7px; }
.field > span:first-child { color: #c2c4cc; font-size: 12px; }
.field-control { display: flex; height: 48px; align-items: center; gap: 10px; padding: 0 13px; border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 14px; background: rgba(8, 9, 13, 0.56); color: #88839c; transition: border-color .18s, box-shadow .18s; }
.field-control:focus-within { border-color: rgba(173, 151, 255, 0.68); box-shadow: 0 0 0 3px rgba(124, 92, 255, 0.12); }
.field-control :deep(.app-icon) { width: 17px; height: 17px; }
.field-control input { width: 100%; min-width: 0; height: 100%; padding: 0; border: 0; outline: 0; background: transparent; color: #f2f0f7; font-size: 14px; }
.field-control input::placeholder { color: #656a77; }
.error-text { padding: 10px 12px; border: 1px solid rgba(255, 92, 119, 0.24); border-radius: 12px; background: rgba(255, 77, 109, 0.08); }
.primary-btn { display: flex; width: 100%; height: 49px; align-items: center; justify-content: space-between; margin-top: 2px; padding: 0 16px; border: 1px solid rgba(221, 213, 255, 0.22); border-radius: 14px; background: linear-gradient(105deg, #705ac1, #6251a3 55%, #55478c); color: white; font-size: 14px; font-weight: 650; box-shadow: 0 8px 20px rgba(83, 65, 153, 0.2); }
.primary-btn:disabled { opacity: .65; cursor: wait; }
.primary-btn :deep(.app-icon) { width: 18px; height: 18px; }

@media (max-width: 680px) {
  .auth-shell { height: 100dvh; min-height: 0; padding: 0 18px; }
  .app-bar { height: 58px; }
  .auth-layout { width: 100%; min-height: 0; padding: 20px 0; }
  .login-panel { max-width: 460px; padding: 24px 20px; }
}

@media (max-height: 600px) and (pointer: coarse) {
  .auth-shell { height: 100dvh; min-height: 0; }
  .app-bar { height: 46px; }
  .auth-layout { min-height: 0; padding: 8px 0; }
  .login-panel { padding: 16px 18px; }
  .panel-heading { margin-bottom: 12px; }
  .panel-heading h1 { margin-top: 5px; font-size: 23px; }
  .mode-switch { margin-bottom: 11px; }
  .auth-form { gap: 9px; }
  .field-control { height: 40px; }
  .primary-btn { height: 42px; }
}
</style>
