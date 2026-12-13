<template>
  <div class="home-shell">
    <header class="app-bar">
      <router-link class="brand-lockup" to="/" aria-label="HomeHub 视频首页">
        <span class="brand-mark">H</span>
        <span class="brand-name">homehub <b>video</b></span>
      </router-link>
      <div class="account-menu">
        <div class="account-avatar">{{ initial }}</div>
        <div class="account-copy"><strong>{{ username }}</strong><span>已登录</span></div>
        <button class="logout-btn" aria-label="退出登录" title="退出登录" @click="logout">↗</button>
      </div>
    </header>

    <main class="home-content">
      <section class="home-intro">
        <span class="section-kicker">视频通话</span>
        <h1>和重要的人，<em>见一面。</em></h1>
        <p>输入房间号，开始一场面对面通话。</p>
      </section>

      <section class="join-card">
        <div class="card-heading">
          <div class="heading-icon">⌘</div>
          <div><span class="section-kicker">通话空间</span><h2>进入视频房间</h2></div>
        </div>

        <label class="field">
          <span>房间号</span>
          <div class="input-row">
            <input
              v-model="room"
              maxlength="64"
              placeholder="例如 family 或 team-room"
              autocomplete="off"
              @keyup.enter="join"
            />
            <button class="mini-btn" type="button" @click="randomRoom">随机生成</button>
          </div>
          <small>邀请对方输入相同的房间号即可加入</small>
        </label>

        <label class="field">
          <span>你的昵称</span>
          <input v-model="name" maxlength="32" placeholder="对方在通话中看到的名字" />
        </label>

        <p v-if="error" class="error-text" role="alert">{{ error }}</p>

        <button class="primary-btn" :disabled="joining" @click="join">
          <span>{{ joining ? '正在准备房间…' : '进入房间' }}</span>
          <span class="button-arrow">→</span>
        </button>

        <div class="permission-note"><span class="permission-icon">◉</span><p>首次通话时，浏览器会询问摄像头和麦克风权限。</p></div>
      </section>

    </main>

    <footer class="app-footer"><span>HOMEHUB VIDEO</span><span>准备好了，就开始吧。</span></footer>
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
.home-shell { --line: rgba(255,255,255,.085); display: flex; min-height: 100%; flex-direction: column; padding: 0 clamp(20px, 5vw, 74px); background: radial-gradient(ellipse at 50% 25%, rgba(84, 67, 143, 0.13), transparent 50%), #0c0e13; }
.app-bar { display: flex; height: 72px; flex: 0 0 auto; align-items: center; justify-content: space-between; border-bottom: 1px solid var(--line); }
.brand-lockup { display: inline-flex; align-items: center; gap: 10px; color: inherit; text-decoration: none; }.brand-mark { display: grid; width: 32px; height: 32px; place-items: center; border: 1px solid rgba(198,180,255,.38); border-radius: 10px; background: linear-gradient(145deg,#8d78ea,#51418e); font-size: 16px; font-weight: 800; box-shadow: 0 5px 18px rgba(105,83,191,.25); }.brand-name { font-size: 15px; font-weight: 650; letter-spacing: -.03em; }.brand-name b { color: #aaa0d9; font-weight: 450; }
.account-menu { display: flex; align-items: center; gap: 10px; }.account-avatar { display: grid; width: 34px; height: 34px; place-items: center; border: 1px solid rgba(255,255,255,.15); border-radius: 11px; background: linear-gradient(145deg,#5e5878,#343340); color: #f0edfa; font-size: 14px; }.account-copy { display: flex; min-width: 80px; flex-direction: column; gap: 2px; }.account-copy strong { max-width: 140px; overflow: hidden; color: #dedfe5; font-size: 12px; font-weight: 550; text-overflow: ellipsis; white-space: nowrap; }.account-copy span { color: #818590; font-size: 10px; }.logout-btn { display: grid; width: 32px; height: 32px; margin-left: 4px; place-items: center; border: 1px solid var(--line); border-radius: 9px; background: rgba(255,255,255,.035); color: #989ca7; font-size: 17px; cursor: pointer; transition: color .18s, background .18s; }.logout-btn:hover { background: rgba(255,255,255,.08); color: white; }
.home-content { width: min(100%, 640px); flex: 1 0 auto; align-self: center; padding: clamp(30px, 7vh, 66px) 0 44px; }.home-intro { max-width: 650px; }.section-kicker { color: #a9a2c9; font-size: 10px; font-weight: 700; letter-spacing: .18em; }.home-intro h1 { margin: 13px 0 9px; font-size: clamp(30px, 4vw, 40px); font-weight: 570; letter-spacing: -.045em; }.home-intro h1 em { color: #b6a4ff; font-style: normal; }.home-intro > p { max-width: 520px; margin: 0; color: #969aa6; font-size: 13px; line-height: 1.7; }
.join-card { width: min(100%, 610px); margin-top: 34px; padding: clamp(22px, 3vw, 32px); border: 1px solid rgba(255,255,255,.1); border-radius: 18px; background: linear-gradient(145deg,rgba(27,29,38,.95),rgba(19,21,28,.97)); box-shadow: 0 28px 80px rgba(0,0,0,.28),inset 0 1px rgba(255,255,255,.035); }.card-heading { display: flex; align-items: center; gap: 13px; margin-bottom: 24px; }.heading-icon { display: grid; width: 42px; height: 42px; flex: 0 0 auto; place-items: center; border: 1px solid rgba(182,164,255,.22); border-radius: 13px; background: rgba(124,92,255,.11); color: #c3b4ff; font-size: 19px; }.card-heading h2 { margin: 5px 0 0; font-size: 18px; font-weight: 580; letter-spacing: -.02em; }
.field { display: grid; gap: 8px; margin-bottom: 18px; }.field > span { color: #c2c4cc; font-size: 12px; }.field small { color: #797e8a; font-size: 10px; }.field input { width: 100%; height: 46px; padding: 0 13px; border: 1px solid rgba(255,255,255,.1); border-radius: 10px; outline: none; background: rgba(8,9,13,.56); color: #f2f0f7; font-size: 13px; transition: border .18s,box-shadow .18s; }.field input:focus { border-color: rgba(173,151,255,.68); box-shadow: 0 0 0 3px rgba(124,92,255,.12); }.field input::placeholder { color: #656a77; }.input-row { display: flex; gap: 8px; }.mini-btn { flex: 0 0 auto; padding: 0 14px; border: 1px solid rgba(255,255,255,.12); border-radius: 10px; background: rgba(255,255,255,.055); color: #d1cedb; font-size: 11px; transition: background .18s; }.mini-btn:hover { background: rgba(255,255,255,.1); }
.error-text { margin: -4px 0 14px; padding: 10px 12px; border: 1px solid rgba(255,92,119,.24); border-radius: 9px; background: rgba(255,77,109,.08); }.primary-btn { display: flex; width: 100%; height: 48px; align-items: center; justify-content: space-between; padding: 0 15px; border: 1px solid rgba(221,213,255,.22); border-radius: 10px; background: linear-gradient(105deg,#705ac1,#6251a3 55%,#55478c); color: white; font-size: 13px; font-weight: 650; box-shadow: 0 8px 20px rgba(83,65,153,.2); transition: filter .18s,transform .18s; }.primary-btn:hover { filter: brightness(1.12); }.primary-btn:active { transform: translateY(1px); }.primary-btn:disabled { opacity: .65; cursor: wait; }.button-arrow { font-size: 18px; font-weight: 400; }
.permission-note { display: flex; align-items: center; gap: 9px; margin-top: 18px; padding-top: 15px; border-top: 1px solid rgba(255,255,255,.07); color: #878b97; }.permission-icon { color: #afa1e8; font-size: 16px; }.permission-note p { margin: 0; font-size: 10px; line-height: 1.6; }
.feature-row { display: grid; grid-template-columns: repeat(3,1fr); gap: 24px; margin-top: 32px; }.feature-item { display: flex; gap: 12px; padding-top: 14px; border-top: 1px solid rgba(255,255,255,.08); }.feature-number { color: #8e83b3; font-size: 10px; letter-spacing: .08em; }.feature-item strong { color: #d1d2d9; font-size: 11px; font-weight: 550; }.feature-item p { margin: 5px 0 0; color: #777c88; font-size: 10px; line-height: 1.6; }
.app-footer { display: flex; min-height: 48px; align-items: center; justify-content: space-between; border-top: 1px solid var(--line); color: #6e727e; font-size: 9px; letter-spacing: .12em; }.app-footer span:last-child { letter-spacing: 0; }
@media (max-width: 640px) { .home-shell { width: 100%; height: 100dvh; min-height: 0; overflow: hidden; padding: 0 18px; }.app-bar { height: 62px; }.account-copy { min-width: 0; }.home-content { min-height: 0; justify-content: center; overflow: hidden; padding: 20px 0; }.home-intro h1 { margin-top: 11px; font-size: clamp(30px,8vw,38px); }.home-intro > p { font-size: 12px; }.join-card { margin-top: 19px; padding: 20px 18px; }.feature-row { display: none; }.app-footer { min-height: 42px; font-size: 8px; } }
@media (max-height: 740px) and (max-width: 640px) { .home-content { padding-top: 18px; padding-bottom: 16px; }.home-intro > p { display: none; }.connection-note { margin-top: 10px; }.join-card { margin-top: 16px; padding: 17px 16px; }.card-heading { margin-bottom: 16px; }.field { gap: 6px; margin-bottom: 13px; }.permission-note { margin-top: 13px; padding-top: 10px; }.feature-row { display: none; } }
@media (max-width: 370px) { .account-copy { display: none; }.input-row { flex-direction: column; }.mini-btn { height: 38px; } }
@media (max-height: 600px) and (pointer: coarse) { .home-shell { height: 100dvh; min-height: 0; padding-inline: 18px; }.app-bar { height: 50px; }.home-content { min-height: 0; justify-content: center; padding: 10px 0; }.home-intro h1 { margin: 7px 0; font-size: 30px; }.home-intro > p,.connection-note,.feature-row { display: none; }.join-card { margin-top: 8px; padding: 14px 16px; }.card-heading { margin-bottom: 12px; }.field { gap: 5px; margin-bottom: 9px; }.field input { height: 38px; }.permission-note { margin-top: 9px; padding-top: 8px; }.app-footer { min-height: 32px; } }

</style>
