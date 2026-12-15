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
const form = ref({ username: localStorage.getItem('videoLoginUsername') || '', password: '' })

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
  localStorage.setItem('videoLoginUsername', username)
  try {
    const action = mode.value === 'login' ? login : register
    const data = await action(username, form.value.password)
    localStorage.setItem('videoToken', data.token)
    localStorage.setItem('videoUser', JSON.stringify(data.user))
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
  background: radial-gradient(ellipse at 50% 28%, rgba(10, 132, 255, 0.11), transparent 48%), #090a0c;
}

.app-bar { display: flex; height: 68px; flex: 0 0 auto; align-items: center; border-bottom: 1px solid var(--line); }
.brand-lockup { display: inline-flex; align-items: center; gap: 10px; color: inherit; text-decoration: none; }
.brand-mark { display: grid; width: 34px; height: 34px; place-items: center; border: 1px solid rgba(255, 255, 255, 0.16); border-radius: 11px; background: linear-gradient(145deg, #35a2ff, #0875e1); color: white; font-size: 17px; box-shadow: 0 5px 18px rgba(10, 132, 255, 0.2); }
.brand-name { font-size: 15px; font-weight: 650; letter-spacing: -0.03em; }

.auth-layout { display: grid; width: min(100%, 420px); flex: 1 0 auto; place-items: center; align-self: center; padding: 36px 0; }
.login-panel { width: 100%; padding: clamp(24px, 4vw, 38px); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 26px; background: rgba(28, 28, 30, 0.84); box-shadow: 0 28px 80px rgba(0, 0, 0, 0.3), inset 0 1px rgba(255, 255, 255, 0.045); backdrop-filter: blur(24px); }
.panel-heading { margin-bottom: 22px; }
.section-kicker { color: #64b5ff; font-size: 11px; font-weight: 650; letter-spacing: 0.08em; }
.panel-heading h1 { margin: 8px 0 0; font-size: 28px; font-weight: 600; letter-spacing: -0.04em; }

.mode-switch { display: grid; grid-template-columns: 1fr 1fr; gap: 4px; padding: 4px; margin-bottom: 20px; border: 1px solid rgba(255, 255, 255, 0.06); border-radius: 14px; background: rgba(12, 12, 14, 0.72); }
.mode-switch button { height: 38px; border: 0; border-radius: 11px; background: transparent; color: #9296a1; font-size: 13px; }
.mode-switch button.active { background: #3a3a3c; color: #fff; box-shadow: inset 0 1px rgba(255, 255, 255, 0.08); }

.auth-form { display: grid; gap: 15px; }
.field { display: grid; gap: 7px; }
.field > span:first-child { color: #c2c4cc; font-size: 12px; }
.field-control { display: flex; height: 49px; align-items: center; gap: 10px; padding: 0 14px; border: 1px solid rgba(255, 255, 255, 0.09); border-radius: 13px; background: rgba(10, 10, 12, 0.54); color: #98989d; transition: border-color .18s, box-shadow .18s, background .18s; }
.field-control:focus-within { border-color: rgba(10, 132, 255, 0.72); background: rgba(10, 10, 12, 0.78); box-shadow: 0 0 0 3px rgba(10, 132, 255, 0.14); }
.field-control :deep(.app-icon) { width: 17px; height: 17px; }
.field-control input { width: 100%; min-width: 0; height: 100%; padding: 0; border: 0; outline: 0; background: transparent; color: #f2f0f7; font-size: 14px; }
.field-control input::placeholder { color: #656a77; }
.error-text { padding: 10px 12px; border: 1px solid rgba(255, 92, 119, 0.24); border-radius: 12px; background: rgba(255, 77, 109, 0.08); }
.primary-btn { display: flex; width: 100%; height: 49px; align-items: center; justify-content: space-between; margin-top: 2px; padding: 0 16px; border: 1px solid rgba(255, 255, 255, 0.12); border-radius: 13px; background: #0a84ff; color: white; font-size: 14px; font-weight: 650; box-shadow: 0 7px 18px rgba(10, 132, 255, 0.18); transition: background .18s, transform .15s, box-shadow .18s; }
.primary-btn:hover:not(:disabled) { background: #2997ff; box-shadow: 0 9px 22px rgba(10, 132, 255, 0.24); }
.primary-btn:active:not(:disabled) { transform: scale(.985); }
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
