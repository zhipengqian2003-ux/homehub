<template>
  <div class="login-page">
    <div class="login-card">
      <div class="logo">📹</div>
      <h1>homehub 视频通话</h1>
      <p class="subtitle">使用 dinner 账号登录，进入房间即可通话</p>

      <div class="mode-switch">
        <button :class="{ active: mode === 'login' }" @click="mode = 'login'">登录</button>
        <button :class="{ active: mode === 'register' }" @click="mode = 'register'">注册</button>
      </div>

      <form @submit.prevent="submit">
        <label class="field">
          <span>用户名</span>
          <input
            v-model="form.username"
            autocomplete="username"
            maxlength="50"
            placeholder="请输入用户名"
          />
        </label>
        <label class="field">
          <span>密码</span>
          <input
            v-model="form.password"
            type="password"
            :autocomplete="mode === 'login' ? 'current-password' : 'new-password'"
            maxlength="100"
            placeholder="请输入密码"
          />
        </label>

        <p v-if="error" class="error-text">{{ error }}</p>

        <button class="primary-btn" type="submit" :disabled="loading">
          {{ loading ? '请稍候…' : mode === 'login' ? '登录' : '注册并登录' }}
        </button>
      </form>

      <p class="footnote">登录状态与 dinner 前端共用同一套账号体系</p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { login, register } from '../api/user'

const router = useRouter()
const route = useRoute()

const mode = ref('login')
const loading = ref(false)
const error = ref('')
const form = ref({ username: '', password: '' })

async function submit() {
  error.value = ''
  const username = form.value.username.trim()
  if (!username || !form.value.password) {
    error.value = '请输入用户名和密码'
    return
  }

  loading.value = true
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
.login-page {
  min-height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

.login-card {
  width: 100%;
  max-width: 400px;
  padding: 32px 28px 24px;
  border-radius: 24px;
  background: rgba(17, 21, 33, 0.82);
  border: 1px solid var(--border);
  box-shadow: 0 24px 80px rgba(0, 0, 0, 0.45);
  backdrop-filter: blur(18px);
}

.logo {
  font-size: 48px;
  text-align: center;
}

h1 {
  margin: 8px 0 0;
  font-size: 24px;
  text-align: center;
}

.subtitle {
  margin: 8px 0 24px;
  text-align: center;
  font-size: 13px;
  color: var(--muted);
}

.mode-switch {
  display: flex;
  padding: 4px;
  margin-bottom: 20px;
  border-radius: 14px;
  background: var(--panel);
}

.mode-switch button {
  flex: 1;
  padding: 9px 0;
  border: none;
  border-radius: 10px;
  background: transparent;
  color: var(--muted);
  font-weight: 600;
  transition: all 0.2s;
}

.mode-switch button.active {
  color: #fff;
  background: linear-gradient(135deg, var(--accent), var(--accent-2));
}

.field {
  display: block;
  margin-bottom: 16px;
}

.field span {
  display: block;
  margin-bottom: 6px;
  font-size: 13px;
  color: var(--muted);
}

.field input {
  width: 100%;
  height: 46px;
  padding: 0 14px;
  border-radius: 12px;
  border: 1px solid var(--border);
  background: rgba(0, 0, 0, 0.25);
  outline: none;
  transition: border-color 0.2s;
}

.field input:focus {
  border-color: rgba(124, 92, 255, 0.75);
}

.error-text {
  margin-bottom: 12px;
}

.primary-btn {
  width: 100%;
  height: 48px;
  margin-top: 4px;
  border: none;
  border-radius: 14px;
  background: linear-gradient(135deg, var(--accent), var(--accent-2));
  color: #fff;
  font-size: 15px;
  font-weight: 700;
  transition: transform 0.15s, opacity 0.2s;
}

.primary-btn:active {
  transform: scale(0.98);
}

.primary-btn:disabled {
  opacity: 0.6;
  cursor: default;
}

.footnote {
  margin: 18px 0 0;
  text-align: center;
  font-size: 12px;
  color: var(--muted);
}
</style>
