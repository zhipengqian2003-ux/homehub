<template>
  <div class="auth-shell">
    <header class="app-bar">
      <router-link class="brand-lockup" to="/" aria-label="HomeHub 视频首页">
        <span class="brand-mark">H</span>
        <span class="brand-name">homehub <b>video</b></span>
      </router-link>
      <div class="bar-caption"><span class="bar-dot"></span> 私人视频空间</div>
    </header>

    <main class="auth-layout">
      <section class="welcome-panel">
        <div class="welcome-copy">
          <span class="section-kicker">HOMEHUB · VIDEO</span>
          <h1>把每一次见面，<br /><em>放进熟悉的房间。</em></h1>
          <p>输入房间号，和家人朋友面对面聊一会儿。</p>
        </div>
        <div class="visual-scene" aria-hidden="true">
          <div class="scene-glow"></div>
          <div class="scene-window">
            <div class="scene-window-top"><i></i><i></i><i></i><span>周末 · 家庭房间</span></div>
            <div class="scene-person person-one"><b>林</b><span>好久不见</span></div>
            <div class="scene-person person-two"><b>安</b></div>
            <div class="scene-self"><b>你</b></div>
            <span class="scene-wave wave-one"></span><span class="scene-wave wave-two"></span>
          </div>
          <div class="scene-caption"><span class="scene-live"></span> 画面只属于你们</div>
        </div>
        <div class="welcome-foot"><span>01</span><span class="foot-rule"></span><span>简单 · 安心 · 即刻开始</span></div>
      </section>

      <section class="login-panel">
        <div class="panel-heading">
          <span class="panel-icon">↗</span>
          <span class="section-kicker">YOUR SPACE</span>
          <h2>{{ mode === 'login' ? '欢迎回来' : '创建账号' }}</h2>
          <p>{{ mode === 'login' ? '登录后继续你的视频通话' : '注册后即可创建或加入房间' }}</p>
        </div>

        <div class="mode-switch" role="tablist" aria-label="登录或注册">
          <button role="tab" :aria-selected="mode === 'login'" :class="{ active: mode === 'login' }" @click="mode = 'login'">登录</button>
          <button role="tab" :aria-selected="mode === 'register'" :class="{ active: mode === 'register' }" @click="mode = 'register'">注册</button>
        </div>

        <form class="auth-form" @submit.prevent="submit">
          <label class="field">
            <span>用户名</span>
            <input
              v-model="form.username"
              autocomplete="username"
              maxlength="50"
              placeholder="输入你的用户名"
              required
            />
          </label>
          <label class="field">
            <span>密码</span>
            <input
              v-model="form.password"
              type="password"
              :autocomplete="mode === 'login' ? 'current-password' : 'new-password'"
              maxlength="100"
              placeholder="输入密码"
              required
            />
          </label>

          <p v-if="error" class="error-text" role="alert">{{ error }}</p>

          <button class="primary-btn" type="submit" :disabled="loading">
            <span>{{ loading ? '正在验证…' : mode === 'login' ? '登录并继续' : '注册并登录' }}</span>
            <span class="button-arrow">{{ loading ? '···' : '→' }}</span>
          </button>
        </form>

        <div class="privacy-note"><span>◇</span><p>账号与 HomeHub 共用，登录状态保存在此设备。</p></div>
      </section>
    </main>

    <footer class="app-footer"><span>HOMEHUB VIDEO</span><span>为重要的人，留一扇窗口</span></footer>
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
.auth-shell {
  --ink: #f4f4f6;
  --soft-ink: #a2a5b0;
  --line: rgba(255, 255, 255, 0.09);
  position: relative;
  display: flex;
  min-height: 100%;
  flex-direction: column;
  overflow: hidden;
  padding: 0 clamp(22px, 5vw, 76px);
  color: var(--ink);
  background: radial-gradient(ellipse at 18% 44%, rgba(103, 76, 194, 0.19), transparent 42%), #0c0e13;
}

.auth-shell::before,
.auth-shell::after {
  position: absolute;
  z-index: 0;
  width: 420px;
  height: 420px;
  border: 1px solid rgba(255, 255, 255, 0.035);
  border-radius: 50%;
  content: '';
  pointer-events: none;
}

.auth-shell::before { top: 16%; left: -310px; }
.auth-shell::after { right: -350px; bottom: -250px; width: 570px; height: 570px; }

.app-bar,
.auth-layout,
.app-footer { position: relative; z-index: 1; }

.app-bar {
  display: flex;
  height: 74px;
  flex: 0 0 auto;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--line);
}

.brand-lockup { display: inline-flex; align-items: center; gap: 10px; color: inherit; text-decoration: none; }
.brand-mark { display: grid; width: 32px; height: 32px; place-items: center; border: 1px solid rgba(198, 180, 255, 0.38); border-radius: 10px; background: linear-gradient(145deg, #8d78ea, #51418e); font-size: 16px; font-weight: 800; box-shadow: 0 5px 18px rgba(105, 83, 191, 0.25); }
.brand-name { font-size: 15px; font-weight: 650; letter-spacing: -0.03em; }
.brand-name b { color: #aaa0d9; font-weight: 450; }
.bar-caption { display: flex; align-items: center; gap: 8px; color: #90939d; font-size: 12px; }
.bar-dot { width: 6px; height: 6px; border-radius: 50%; background: #76d9ae; box-shadow: 0 0 10px rgba(118, 217, 174, 0.6); }

.auth-layout {
  display: grid;
  width: min(100%, 1160px);
  flex: 1 0 auto;
  align-items: center;
  grid-template-columns: minmax(0, 1.1fr) minmax(360px, 0.74fr);
  gap: clamp(56px, 9vw, 140px);
  margin: 0 auto;
  padding: 50px 0 58px;
}

.welcome-panel { min-width: 0; }
.section-kicker { color: #a9a2c9; font-size: 10px; font-weight: 700; letter-spacing: 0.19em; }
.welcome-copy h1 { margin: 20px 0 14px; font-size: clamp(35px, 4.5vw, 58px); font-weight: 570; letter-spacing: -0.055em; line-height: 1.22; }
.welcome-copy h1 em { color: #b6a4ff; font-style: normal; }
.welcome-copy p { margin: 0; color: #989ba7; font-size: 15px; line-height: 1.7; }

.visual-scene { position: relative; width: min(100%, 550px); height: clamp(210px, 25vw, 292px); margin-top: 36px; }
.scene-glow { position: absolute; inset: 14% 7%; border-radius: 50%; background: rgba(122, 93, 217, 0.2); filter: blur(48px); }
.scene-window { position: absolute; inset: 0 8% 0 0; overflow: hidden; border: 1px solid rgba(255, 255, 255, 0.15); border-radius: 18px; background: linear-gradient(145deg, #252631, #171920 58%, #20202a); box-shadow: 0 25px 55px rgba(0, 0, 0, 0.25); }
.scene-window-top { position: absolute; z-index: 2; inset: 0 0 auto; display: flex; height: 35px; align-items: center; gap: 5px; padding: 0 12px; border-bottom: 1px solid rgba(255, 255, 255, 0.07); background: rgba(10, 11, 15, 0.35); }
.scene-window-top i { width: 5px; height: 5px; border-radius: 50%; background: #777786; }
.scene-window-top i:first-child { background: #e88b8b; }.scene-window-top i:nth-child(2) { background: #e3bc76; }.scene-window-top i:nth-child(3) { background: #77c49b; }
.scene-window-top span { margin-left: 8px; color: #aaaab4; font-size: 9px; }
.scene-person { position: absolute; display: flex; align-items: center; justify-content: center; overflow: hidden; border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 13px; background: linear-gradient(150deg, #8275ab, #3b3c52 60%, #302a39); }
.scene-person::before { position: absolute; bottom: -35%; width: 52%; aspect-ratio: 1; border-radius: 50%; background: rgba(14, 15, 22, 0.68); content: ''; }
.scene-person b,.scene-self b { display: grid; z-index: 1; width: 54px; height: 54px; place-items: center; border: 1px solid rgba(255, 255, 255, 0.28); border-radius: 50%; background: rgba(225, 216, 255, 0.2); color: white; font-size: 21px; font-weight: 500; backdrop-filter: blur(8px); }
.person-one { top: 52px; right: 31%; bottom: 18px; left: 14px; }.person-two { top: 52px; right: 14px; bottom: 18px; width: 27%; background: linear-gradient(150deg, #9a7184, #403344 66%, #252431); }
.scene-person span { position: absolute; z-index: 1; bottom: 9px; left: 10px; color: white; font-size: 9px; }
.scene-self { position: absolute; z-index: 3; right: 26%; bottom: 30px; display: grid; width: 74px; height: 50px; place-items: center; border: 1px solid rgba(255, 255, 255, 0.4); border-radius: 9px; background: linear-gradient(145deg, #5b7891, #293443); box-shadow: 0 7px 18px rgba(0, 0, 0, 0.3); }
.scene-self b { width: 26px; height: 26px; font-size: 10px; }
.scene-wave { position: absolute; z-index: 0; right: 26%; bottom: 13%; width: 110px; height: 110px; border: 1px solid rgba(177, 157, 251, 0.2); border-radius: 50%; transform: translate(50%, 50%); }
.wave-two { width: 160px; height: 160px; opacity: 0.6; }
.scene-caption { position: absolute; right: 0; bottom: 16px; display: flex; align-items: center; gap: 7px; padding: 9px 12px; border: 1px solid rgba(255, 255, 255, 0.12); border-radius: 11px; background: rgba(23, 24, 32, 0.92); color: #d2d2da; font-size: 10px; box-shadow: 0 9px 24px rgba(0,0,0,.24); }
.scene-live { width: 6px; height: 6px; border-radius: 50%; background: #80d7ad; }
.welcome-foot { display: flex; align-items: center; gap: 11px; margin-top: 24px; color: #777b87; font-size: 10px; letter-spacing: 0.07em; }
.welcome-foot > span:first-child { color: #b9acee; }.foot-rule { width: 38px; height: 1px; background: #56515f; }

.login-panel { width: 100%; max-width: 430px; justify-self: end; padding: clamp(26px, 3vw, 40px); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 20px; background: linear-gradient(145deg, rgba(27, 29, 38, 0.95), rgba(19, 21, 28, 0.97)); box-shadow: 0 30px 90px rgba(0, 0, 0, 0.32), inset 0 1px rgba(255, 255, 255, 0.04); }
.panel-heading { position: relative; margin-bottom: 24px; }.panel-icon { position: absolute; top: 0; right: 0; display: grid; width: 34px; height: 34px; place-items: center; border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 10px; color: #b7a8ef; font-size: 17px; }
.panel-heading h2 { margin: 10px 0 5px; font-size: 27px; font-weight: 580; letter-spacing: -0.04em; }.panel-heading p { margin: 0; color: #9498a4; font-size: 13px; }
.mode-switch { display: grid; grid-template-columns: 1fr 1fr; gap: 4px; padding: 4px; margin-bottom: 23px; border: 1px solid rgba(255, 255, 255, 0.055); border-radius: 11px; background: rgba(7, 8, 12, 0.55); }
.mode-switch button { height: 36px; border: 0; border-radius: 8px; background: transparent; color: #9296a1; font-size: 12px; transition: color .18s, background .18s, box-shadow .18s; }
.mode-switch button.active { background: #292633; color: #eeeafc; box-shadow: inset 0 0 0 1px rgba(200, 185, 255, 0.14); }
.auth-form { display: grid; gap: 16px; }.field { display: grid; gap: 7px; }.field > span { color: #c2c4cc; font-size: 12px; }
.field input { width: 100%; height: 46px; padding: 0 13px; border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 10px; outline: none; background: rgba(8, 9, 13, 0.56); color: #f2f0f7; font-size: 13px; transition: border .18s, box-shadow .18s; }
.field input:focus { border-color: rgba(173, 151, 255, 0.68); box-shadow: 0 0 0 3px rgba(124, 92, 255, 0.12); }
.field input::placeholder { color: #656a77; }
.error-text { padding: 10px 12px; border: 1px solid rgba(255, 92, 119, 0.24); border-radius: 9px; background: rgba(255, 77, 109, 0.08); }
.primary-btn { display: flex; width: 100%; height: 48px; align-items: center; justify-content: space-between; margin-top: 3px; padding: 0 15px; border: 1px solid rgba(221, 213, 255, 0.22); border-radius: 10px; background: linear-gradient(105deg, #705ac1, #6251a3 55%, #55478c); color: white; font-size: 13px; font-weight: 650; box-shadow: 0 8px 20px rgba(83, 65, 153, 0.2); transition: filter .18s, transform .18s; }
.primary-btn:hover { filter: brightness(1.12); }.primary-btn:active { transform: translateY(1px); }.primary-btn:disabled { opacity: .65; cursor: wait; }.button-arrow { font-size: 18px; font-weight: 400; }
.privacy-note { display: flex; align-items: flex-start; gap: 9px; margin-top: 21px; padding-top: 17px; border-top: 1px solid rgba(255, 255, 255, 0.07); color: #878b97; }.privacy-note > span { color: #afa1e8; font-size: 16px; }.privacy-note p { margin: 1px 0 0; font-size: 11px; line-height: 1.6; }
.app-footer { display: flex; min-height: 48px; align-items: center; justify-content: space-between; border-top: 1px solid var(--line); color: #6e727e; font-size: 9px; letter-spacing: 0.12em; }.app-footer span:last-child { letter-spacing: 0; }

@media (max-width: 850px) {
  .auth-shell { padding: 0 28px; }
  .auth-layout { grid-template-columns: minmax(0, .9fr) minmax(330px, .8fr); gap: 34px; }
  .visual-scene { height: 220px; margin-top: 28px; }
  .welcome-copy h1 { font-size: clamp(32px, 4vw, 43px); }
}

@media (max-width: 680px) {
  .auth-shell { min-height: 100%; padding: 0 18px; }
  .app-bar { height: 62px; }
  .bar-caption { font-size: 10px; }
  .auth-layout { width: 100%; align-content: start; grid-template-columns: 1fr; gap: 16px; padding: 22px 0 24px; }
  .welcome-copy { text-align: center; }.welcome-copy h1 { margin: 13px 0 8px; font-size: clamp(28px, 8vw, 38px); }.welcome-copy p { font-size: 13px; }
  .visual-scene { display: none; }.welcome-foot { justify-content: center; margin-top: 16px; }
  .login-panel { max-width: 460px; justify-self: center; padding: 24px 20px; }
  .app-footer { min-height: 42px; font-size: 8px; }
}

@media (max-height: 740px) and (max-width: 680px) {
  .welcome-foot { display: none; }
  .auth-layout { gap: 12px; padding-top: 16px; padding-bottom: 18px; }
  .login-panel { padding: 19px 18px; }
  .panel-heading { margin-bottom: 17px; }
  .mode-switch { margin-bottom: 16px; }
  .auth-form { gap: 12px; }
  .privacy-note { margin-top: 15px; padding-top: 12px; }
}

@media (max-height: 700px) and (min-width: 681px) {
  .auth-layout { padding-top: 24px; padding-bottom: 28px; }
  .visual-scene { height: 190px; margin-top: 22px; }
}
</style>
