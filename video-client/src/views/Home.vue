<template>
  <div class="home-page">
    <header class="home-header">
      <div class="brand">
        <span class="brand-emoji">📹</span>
        <div>
          <h1>homehub 视频通话</h1>
          <p>输入相同的房间号，即可开始点对点通话</p>
        </div>
      </div>
      <button class="ghost-btn" @click="logout">退出登录</button>
    </header>

    <main class="home-card">
      <div class="user-row">
        <div class="avatar">{{ initial }}</div>
        <div class="user-meta">
          <strong>{{ username }}</strong>
          <span class="muted">当前登录账号</span>
        </div>
      </div>

      <label class="field">
        <span>房间号</span>
        <div class="input-row">
          <input
            v-model="room"
            maxlength="64"
            placeholder="例如 family"
            @keyup.enter="join"
          />
          <button class="mini-btn" type="button" @click="randomRoom">随机</button>
        </div>
      </label>

      <label class="field">
        <span>通话昵称</span>
        <input v-model="name" maxlength="32" placeholder="对方看到的名字" />
      </label>

      <p v-if="error" class="error-text">{{ error }}</p>

      <button class="primary-btn" :disabled="joining" @click="join">
        {{ joining ? '正在进入…' : '进入房间' }}
      </button>

      <p class="hint">
        房间号相同的设备会自动建立 WebRTC 点对点连接。首次进入需要允许摄像头和麦克风权限；
        公网跨网络使用时建议配置 TURN 服务器。
      </p>
    </main>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const user = (() => {
  try {
    return JSON.parse(localStorage.getItem('user') || 'null')
  } catch {
    return null
  }
})()

const username = user?.username || '用户'
const initial = username.slice(0, 1).toUpperCase()

const room = ref('')
const name = ref(localStorage.getItem('videoName') || username)
const joining = ref(false)
const error = ref('')

function randomRoom() {
  room.value = Math.random().toString(36).slice(2, 8)
}

function join() {
  const value = room.value.trim()
  if (!/^[A-Za-z0-9_-]{1,64}$/.test(value)) {
    error.value = '房间号只能包含字母、数字、下划线和短横线（1-64 位）'
    return
  }
  error.value = ''
  joining.value = true
  localStorage.setItem('videoName', name.value.trim() || username)
  router.push({ name: 'Call', params: { room: value } })
}

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  router.replace('/login')
}
</script>

<style scoped>
.home-page {
  min-height: 100%;
  max-width: 720px;
  margin: 0 auto;
  padding: 28px 20px 40px;
}

.home-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 24px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-emoji {
  font-size: 34px;
}

h1 {
  margin: 0;
  font-size: 20px;
}

.brand p {
  margin: 4px 0 0;
  font-size: 12px;
  color: var(--muted);
}

.ghost-btn {
  padding: 8px 14px;
  border-radius: 10px;
  border: 1px solid var(--border);
  background: var(--panel);
  color: var(--muted);
  font-size: 12px;
  transition: all 0.2s;
}

.ghost-btn:hover {
  color: var(--text);
  border-color: rgba(255, 255, 255, 0.24);
}

.home-card {
  padding: 24px;
  border-radius: 22px;
  background: rgba(17, 21, 33, 0.82);
  border: 1px solid var(--border);
  box-shadow: 0 24px 80px rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(18px);
}

.user-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-bottom: 20px;
  margin-bottom: 20px;
  border-bottom: 1px solid var(--border);
}

.avatar {
  width: 46px;
  height: 46px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 700;
  background: linear-gradient(135deg, var(--accent), var(--accent-2));
}

.user-meta {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.user-meta span {
  font-size: 12px;
}

.field {
  display: block;
  margin-bottom: 18px;
}

.field > span {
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

.input-row {
  display: flex;
  gap: 8px;
}

.mini-btn {
  flex-shrink: 0;
  padding: 0 16px;
  border-radius: 12px;
  border: 1px solid var(--border);
  background: var(--panel);
  color: var(--muted);
  font-size: 13px;
}

.mini-btn:hover {
  color: var(--text);
}

.error-text {
  margin-bottom: 12px;
}

.primary-btn {
  width: 100%;
  height: 50px;
  margin-top: 4px;
  border: none;
  border-radius: 14px;
  background: linear-gradient(135deg, var(--accent), var(--accent-2));
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  transition: transform 0.15s, opacity 0.2s;
}

.primary-btn:active {
  transform: scale(0.98);
}

.primary-btn:disabled {
  opacity: 0.6;
}

.hint {
  margin: 18px 0 0;
  font-size: 12px;
  line-height: 1.7;
  color: var(--muted);
}
</style>
