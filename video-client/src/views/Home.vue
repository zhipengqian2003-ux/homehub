<template>
  <div class="home-shell">
    <header class="app-bar">
      <router-link class="brand-lockup" to="/" aria-label="HomeHub 首页">
        <span class="brand-mark"><AppIcon name="video" /></span>
        <span class="brand-name">HomeHub</span>
      </router-link>
      <div class="account-menu">
        <div class="account-avatar">{{ initial }}</div>
        <strong class="account-name">{{ username }}</strong>
        <button class="logout-btn" aria-label="退出登录" title="退出登录" @click="logout"><AppIcon name="logout" /></button>
      </div>
    </header>

    <main class="home-content">
      <section class="home-intro"><span class="section-kicker">视频通话</span><h1>开始通话</h1></section>

      <section class="join-card">
        <div class="card-heading">
          <div class="heading-icon"><AppIcon name="video" /></div>
          <h2>加入房间</h2>
        </div>

        <label class="field">
          <span>房间号</span>
          <div class="input-row">
            <input v-model="room" maxlength="64" placeholder="输入房间号" autocomplete="off" @keyup.enter="join" />
            <button class="mini-btn" type="button" @click="randomRoom"><AppIcon name="shuffle" /><span>随机</span></button>
          </div>
          <small>输入相同房间号即可通话</small>
        </label>

        <label class="field">
          <span>昵称</span>
          <input v-model="name" maxlength="32" placeholder="对方看到的名字" />
        </label>

        <p v-if="error" class="error-text" role="alert">{{ error }}</p>

        <button class="primary-btn" :disabled="joining" @click="join">
          <span>{{ joining ? '正在连接…' : '开始通话' }}</span>
          <AppIcon name="arrow-right" />
        </button>

        <div class="permission-note"><AppIcon name="camera" /><span>首次使用时允许摄像头和麦克风</span></div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import AppIcon from '../components/AppIcon.vue'
import { requestWebFullscreen } from '../utils/webFullscreen'
import { getVideoProfile, saveVideoProfile } from '../api/user'

const router = useRouter()
const route = useRoute()

const user = (() => {
  try {
    return JSON.parse(localStorage.getItem('videoUser') || 'null')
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

onMounted(async () => {
  const invitedRoom = String(route.query.room || '').trim()
  if (invitedRoom) room.value = invitedRoom
  try {
    const profile = await getVideoProfile()
    name.value = profile.nickname || username
    if (!room.value) room.value = profile.roomId || ''
    if (!room.value) randomRoom()
    localStorage.setItem('videoName', name.value)
  } catch (e) {
    error.value = `读取个人资料失败：${e.message}`
  }
})

function randomRoom() {
  const suffix = typeof crypto !== 'undefined' && crypto.randomUUID
    ? crypto.randomUUID().replaceAll('-', '').slice(0, 10)
    : Math.random().toString(36).slice(2, 12)
  room.value = `room-${suffix}`
}

async function join() {
  if (joining.value) return
  const value = room.value.trim()
  if (!/^[A-Za-z0-9_-]{1,64}$/.test(value)) {
    error.value = '房间号只能用字母、数字、_ 或 -'
    return
  }
  error.value = ''
  joining.value = true
  const nickname = name.value.trim() || username
  try {
    const profile = await saveVideoProfile(nickname, value)
    localStorage.setItem('videoRoom', profile.roomId)
    localStorage.setItem('videoName', profile.nickname)
  } catch (e) {
    error.value = `保存个人资料失败：${e.message}`
    joining.value = false
    return
  }
  requestWebFullscreen()
  router.push({ name: 'Call', params: { room: value } })
}

function logout() {
  localStorage.removeItem('videoToken')
  localStorage.removeItem('videoUser')
  router.replace('/login')
}
</script>

<style scoped>
.home-shell { --line: rgba(255, 255, 255, .085); display: flex; width: 100%; min-height: 100%; flex-direction: column; padding: 0 clamp(18px, 5vw, 72px); background: radial-gradient(ellipse at 50% 22%, rgba(10, 132, 255, .1), transparent 50%), #090a0c; }
.app-bar { display: flex; height: 66px; flex: 0 0 auto; align-items: center; justify-content: space-between; border-bottom: 1px solid var(--line); }
.brand-lockup { display: inline-flex; align-items: center; gap: 10px; color: inherit; text-decoration: none; }
.brand-mark { display: grid; width: 34px; height: 34px; place-items: center; border: 1px solid rgba(255, 255, 255, .16); border-radius: 11px; background: linear-gradient(145deg, #35a2ff, #0875e1); color: white; box-shadow: 0 5px 18px rgba(10, 132, 255, .2); }
.brand-name { font-size: 15px; font-weight: 650; letter-spacing: -.03em; }
.account-menu { display: flex; align-items: center; gap: 9px; }
.account-avatar { display: grid; width: 34px; height: 34px; place-items: center; border: 1px solid rgba(255, 255, 255, .14); border-radius: 50%; background: linear-gradient(145deg, #48484a, #242426); color: #f5f5f7; font-size: 14px; }
.account-name { max-width: 140px; overflow: hidden; color: #dedfe5; font-size: 12px; font-weight: 550; text-overflow: ellipsis; white-space: nowrap; }
.logout-btn { display: grid; width: 36px; height: 36px; margin-left: 3px; place-items: center; border: 1px solid var(--line); border-radius: 12px; background: rgba(255, 255, 255, .035); color: #aaa6ba; }
.logout-btn :deep(.app-icon) { width: 17px; height: 17px; }

.home-content { width: min(100%, 620px); flex: 1 0 auto; align-self: center; padding: clamp(32px, 8vh, 70px) 0 42px; }
.section-kicker { color: #aaa2cd; font-size: 11px; font-weight: 650; letter-spacing: .12em; }
.home-intro h1 { margin: 9px 0 0; font-size: clamp(28px, 4vw, 36px); font-weight: 600; letter-spacing: -.045em; }
.join-card { width: min(100%, 600px); margin-top: 26px; padding: clamp(22px, 3vw, 30px); border: 1px solid rgba(255, 255, 255, .1); border-radius: 26px; background: rgba(28, 28, 30, .84); box-shadow: 0 26px 72px rgba(0, 0, 0, .28), inset 0 1px rgba(255, 255, 255, .04); backdrop-filter: blur(24px); }
.card-heading { display: flex; align-items: center; gap: 12px; margin-bottom: 22px; }
.heading-icon { display: grid; width: 42px; height: 42px; flex: 0 0 auto; place-items: center; border: 1px solid rgba(10, 132, 255, .22); border-radius: 13px; background: rgba(10, 132, 255, .12); color: #64b5ff; }
.card-heading h2 { margin: 0; font-size: 17px; font-weight: 580; letter-spacing: -.02em; }
.heading-icon :deep(.app-icon) { width: 20px; height: 20px; }

.field { display: grid; gap: 7px; margin-bottom: 16px; }
.field > span { color: #c2c4cc; font-size: 12px; }
.field small { color: #858997; font-size: 11px; }
.field input { width: 100%; height: 49px; padding: 0 14px; border: 1px solid rgba(255, 255, 255, .09); border-radius: 13px; outline: none; background: rgba(10, 10, 12, .54); color: #f5f5f7; font-size: 14px; transition: border-color .18s, box-shadow .18s, background .18s; }
.field input:focus { border-color: rgba(10, 132, 255, .72); background: rgba(10, 10, 12, .78); box-shadow: 0 0 0 3px rgba(10, 132, 255, .14); }
.field input::placeholder { color: #737784; }
.input-row { display: flex; gap: 8px; }
.mini-btn { display: inline-flex; flex: 0 0 auto; align-items: center; justify-content: center; gap: 6px; padding: 0 13px; border: 1px solid rgba(255, 255, 255, .1); border-radius: 13px; background: rgba(58, 58, 60, .64); color: #f5f5f7; font-size: 12px; transition: background .18s, transform .15s; }
.mini-btn:hover { background: rgba(78, 78, 80, .82); }
.mini-btn:active { transform: scale(.97); }
.mini-btn :deep(.app-icon) { width: 15px; height: 15px; }
.error-text { margin: -2px 0 12px; padding: 10px 12px; border: 1px solid rgba(255, 92, 119, .24); border-radius: 12px; background: rgba(255, 77, 109, .08); }
.primary-btn { display: flex; width: 100%; height: 49px; align-items: center; justify-content: space-between; padding: 0 15px; border: 1px solid rgba(255, 255, 255, .12); border-radius: 13px; background: #0a84ff; color: white; font-size: 14px; font-weight: 650; box-shadow: 0 7px 18px rgba(10, 132, 255, .18); transition: background .18s, transform .15s, box-shadow .18s; }
.primary-btn:hover:not(:disabled) { background: #2997ff; box-shadow: 0 9px 22px rgba(10, 132, 255, .24); }
.primary-btn:active:not(:disabled) { transform: scale(.985); }
.primary-btn:disabled { opacity: .65; cursor: wait; }
.primary-btn :deep(.app-icon) { width: 18px; height: 18px; }
.permission-note { display: flex; align-items: center; gap: 8px; margin-top: 17px; padding-top: 14px; border-top: 1px solid rgba(255, 255, 255, .07); color: #8d909b; font-size: 11px; }
.permission-note :deep(.app-icon) { width: 16px; height: 16px; color: #64b5ff; }

@media (max-width: 640px) {
  .home-shell { height: 100dvh; min-height: 0; overflow: hidden; padding: 0 18px; }
  .app-bar { height: 58px; }
  .home-content { min-height: 0; display: flex; flex-direction: column; justify-content: center; padding: 20px 0; }
  .home-intro h1 { font-size: 30px; }
  .join-card { margin-top: 20px; padding: 20px 18px; }
}

@media (max-height: 640px) and (max-width: 640px) {
  .home-content { padding: 12px 0; }
  .home-intro h1 { font-size: 26px; }
  .join-card { margin-top: 14px; padding: 16px; }
  .card-heading { margin-bottom: 13px; }
  .field { gap: 5px; margin-bottom: 10px; }
  .field input { height: 40px; }
  .field small { font-size: 10px; }
  .permission-note { margin-top: 11px; padding-top: 9px; }
}

@media (max-width: 370px) { .account-name { display: none; }.input-row { flex-wrap: wrap; }.mini-btn { min-height: 40px; } }
</style>
