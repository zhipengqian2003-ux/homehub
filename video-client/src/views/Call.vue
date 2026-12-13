<template>
  <div ref="callPage" class="call-page" :class="{ fullscreen }">
    <header class="call-header">
      <div class="room-block">
        <span class="room-label">房间</span>
        <strong class="room-id">{{ room }}</strong>
      </div>

      <div class="status" :class="{ live: status === 'connected', error: status === 'error' }">
        <span class="dot"></span>
        {{ statusText }}
      </div>

      <div class="header-actions">
        <button class="ghost-btn" @click="copyInvite">复制邀请</button>
        <button class="ghost-btn fullscreen-header-btn" @click="toggleFullscreen">
          {{ fullscreen ? '退出全屏' : '全屏显示' }}
        </button>
      </div>
    </header>

    <main class="call-stage">
      <section v-if="activeRemote" class="remote-stage" aria-label="对方视频画面">
        <MediaVideo :key="activeRemote.id" :stream="activeRemote.stream" />
        <div class="stage-topline">
          <div class="stage-person">
            <span class="live-indicator"></span>
            <span class="stage-name">{{ activeRemote.name }}</span>
            <span v-if="remotes.length > 1" class="stage-count">{{ activeRemoteIndex + 1 }} / {{ remotes.length }}</span>
          </div>
          <button class="icon-btn stage-fullscreen-btn" :aria-label="fullscreen ? '退出全屏' : '全屏显示'" @click="toggleFullscreen">
            <span aria-hidden="true">⛶</span>
            <span class="fullscreen-label">{{ fullscreen ? '退出全屏' : '全屏' }}</span>
          </button>
        </div>
        <div v-if="!activeRemote.stream" class="stage-loading">
          <span class="loading-orb"></span>
          <strong>正在连接 {{ activeRemote.name }}…</strong>
          <span>连接建立后会自动显示对方画面</span>
        </div>

        <div v-if="remotes.length > 1" class="participant-list" aria-label="选择通话对象">
          <button
            v-for="(remote, index) in remotes"
            :key="remote.id"
            class="participant-chip"
            :class="{ selected: remote.id === activeRemote.id }"
            @click="selectedRemoteId = remote.id"
          >
            <span class="participant-avatar">{{ (remote.name || '对').slice(0, 1) }}</span>
            <span class="participant-name">{{ remote.name }}</span>
            <span class="participant-index">{{ index + 1 }}</span>
          </button>
        </div>

        <div class="self-preview" :class="{ 'camera-disabled': !cameraEnabled }">
          <MediaVideo :stream="localStream" muted />
          <div v-if="!cameraEnabled" class="self-camera-off">摄像头已关闭</div>
          <span class="self-name">我 · {{ displayName }}</span>
        </div>
      </section>

      <section v-else class="waiting-stage" aria-label="等待对方加入">
        <div class="waiting-copy">
          <div class="waiting-icon">✦</div>
          <span class="eyebrow">房间 {{ room }}</span>
          <h1>正在等对方加入</h1>
          <p>把邀请链接发给对方，加入后视频会显示在这里</p>
          <button class="invite-cta" @click="copyInvite">复制邀请链接 <span>↗</span></button>
        </div>
        <div class="waiting-self">
          <MediaVideo :stream="localStream" muted />
          <span>我 · {{ displayName }}</span>
          <small v-if="!cameraEnabled">摄像头已关闭</small>
        </div>
      </section>
    </main>

    <transition name="toast">
      <div v-if="notice" class="toast">{{ notice }}</div>
    </transition>

    <div v-if="status === 'error'" class="error-overlay">
      <div class="error-card">
        <span class="error-emoji">⚠️</span>
        <h2>无法开始通话</h2>
        <p>{{ errorMessage }}</p>
        <button class="primary-btn" @click="leave">返回首页</button>
      </div>
    </div>

    <footer v-if="status !== 'error'" class="controls">
      <button class="control" :class="{ off: !micEnabled }" @click="toggleMic">
        <span class="control-icon">{{ micEnabled ? '🎤' : '🔇' }}</span>
        <span class="control-label">{{ micEnabled ? '静音' : '取消静音' }}</span>
      </button>
      <button class="control" :class="{ off: !cameraEnabled }" @click="toggleCamera">
        <span class="control-icon">{{ cameraEnabled ? '📷' : '🚫' }}</span>
        <span class="control-label">{{ cameraEnabled ? '关闭摄像头' : '开启摄像头' }}</span>
      </button>
      <button class="control hangup" @click="leave">
        <span class="control-icon">📞</span>
        <span class="control-label">挂断</span>
      </button>
    </footer>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import MediaVideo from '../components/MediaVideo.vue'
import { useVideoCall } from '../composables/useVideoCall'

const props = defineProps({
  room: {
    type: String,
    required: true
  }
})

const router = useRouter()

const {
  localStream,
  remotes,
  status,
  statusText,
  errorMessage,
  micEnabled,
  cameraEnabled,
  start,
  hangUp,
  toggleMic,
  toggleCamera
} = useVideoCall()

const user = (() => {
  try {
    return JSON.parse(localStorage.getItem('user') || 'null')
  } catch {
    return null
  }
})()

const displayName = (localStorage.getItem('videoName') || user?.username || '访客').slice(0, 32)

const notice = ref('')
const callPage = ref(null)
const fullscreen = ref(false)
const selectedRemoteId = ref('')
const activeRemote = computed(() =>
  remotes.value.find(remote => remote.id === selectedRemoteId.value) || remotes.value[0] || null
)
const activeRemoteIndex = computed(() =>
  Math.max(0, remotes.value.findIndex(remote => remote.id === activeRemote.value?.id))
)
let noticeTimer = null

function syncFullscreen() {
  fullscreen.value = document.fullscreenElement === callPage.value
}

onMounted(() => {
  document.addEventListener('fullscreenchange', syncFullscreen)
  start(props.room, displayName)
})

onBeforeUnmount(() => {
  document.removeEventListener('fullscreenchange', syncFullscreen)
  window.clearTimeout(noticeTimer)
  hangUp()
})

function showNotice(text) {
  notice.value = text
  window.clearTimeout(noticeTimer)
  noticeTimer = window.setTimeout(() => {
    notice.value = ''
  }, 2200)
}

async function copyInvite() {
  const href = router.resolve({ name: 'Call', params: { room: props.room } }).href
  const url = `${location.origin}${href}`
  try {
    await navigator.clipboard.writeText(url)
    showNotice('邀请链接已复制')
  } catch {
    showNotice(url)
  }
}

async function toggleFullscreen() {
  try {
    if (document.fullscreenElement) {
      await document.exitFullscreen()
    } else if (callPage.value?.requestFullscreen) {
      await callPage.value.requestFullscreen()
    } else {
      showNotice('当前浏览器不支持全屏显示')
    }
  } catch {
    showNotice('无法切换全屏，请检查浏览器权限')
  }
}

function leave() {
  hangUp()
  router.replace('/')
}
</script>

<style scoped>
.call-page {
  --stage-bg: #080a0e;
  height: 100%;
  min-height: 0;
  display: flex;
  flex-direction: column;
  background: var(--stage-bg);
  overflow: hidden;
}

.call-page:fullscreen {
  width: 100vw;
  height: 100dvh;
  background: var(--stage-bg);
}

.call-header {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.07);
  background: #0b0d12;
}

.room-block {
  display: flex;
  align-items: baseline;
  gap: 8px;
  min-width: 0;
}

.room-label {
  font-size: 12px;
  color: var(--muted);
  flex-shrink: 0;
}

.room-id {
  font-size: 16px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.header-actions {
  display: flex;
  gap: 8px;
  margin-left: auto;
}

.status {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-left: 0;
  padding: 6px 12px;
  border-radius: 999px;
  border: 1px solid var(--border);
  background: var(--panel);
  font-size: 12px;
  color: var(--muted);
  white-space: nowrap;
}

.status .dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #fbbf24;
}

.status.live {
  color: #a7f3d0;
  border-color: rgba(52, 211, 153, 0.35);
}

.status.live .dot {
  background: var(--success);
  box-shadow: 0 0 8px rgba(52, 211, 153, 0.8);
}

.status.error {
  color: #fecdd3;
  border-color: rgba(255, 77, 109, 0.4);
}

.status.error .dot {
  background: var(--danger);
}

.ghost-btn {
  flex-shrink: 0;
  padding: 8px 14px;
  border-radius: 10px;
  border: 1px solid var(--border);
  background: rgba(255, 255, 255, 0.05);
  color: #c6cad2;
  font-size: 12px;
}

.ghost-btn:hover {
  color: var(--text);
}

.call-stage {
  flex: 1;
  min-height: 0;
  position: relative;
  display: flex;
  padding: 16px 20px;
  overflow: hidden;
}

.remote-stage,
.waiting-stage {
  position: relative;
  flex: 1;
  min-width: 0;
  min-height: 0;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 20px;
  background: radial-gradient(ellipse at 50% 42%, #161b24 0%, #0d1016 62%, #090b0f 100%);
  box-shadow: 0 24px 70px rgba(0, 0, 0, 0.28);
}

.remote-stage :deep(.media-video) {
  object-fit: contain;
}

.stage-topline {
  position: absolute;
  z-index: 2;
  inset: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 18px;
  background: linear-gradient(180deg, rgba(0, 0, 0, 0.55), transparent);
  pointer-events: none;
}

.stage-person,
.icon-btn {
  display: inline-flex;
  align-items: center;
}

.stage-person {
  min-width: 0;
  gap: 9px;
  color: white;
  font-size: 14px;
  font-weight: 600;
}

.live-indicator {
  width: 8px;
  height: 8px;
  flex: 0 0 auto;
  border-radius: 50%;
  background: #34d399;
  box-shadow: 0 0 12px rgba(52, 211, 153, 0.7);
}

.stage-name {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.stage-count {
  padding-left: 6px;
  color: rgba(255, 255, 255, 0.58);
  font-size: 12px;
  font-weight: 400;
}

.icon-btn {
  pointer-events: auto;
  justify-content: center;
  gap: 8px;
  min-height: 38px;
  padding: 0 12px;
  border: 1px solid rgba(255, 255, 255, 0.22);
  border-radius: 11px;
  background: rgba(16, 19, 26, 0.58);
  color: white;
  font-size: 13px;
  backdrop-filter: blur(10px);
  cursor: pointer;
}

.icon-btn > span:first-child {
  font-size: 20px;
  line-height: 1;
}

.stage-loading {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #f4f5f7;
  background: rgba(8, 10, 14, 0.38);
  text-align: center;
}

.stage-loading > span:last-child {
  color: #969eab;
  font-size: 13px;
}

.loading-orb {
  width: 28px;
  height: 28px;
  margin-bottom: 4px;
  border: 2px solid rgba(255, 255, 255, 0.18);
  border-top-color: #a78bfa;
  border-radius: 50%;
  animation: spin 0.9s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.self-preview {
  position: absolute;
  z-index: 3;
  right: 22px;
  bottom: 22px;
  width: clamp(150px, 20vw, 250px);
  aspect-ratio: 16 / 10;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 14px;
  background: #171b22;
  box-shadow: 0 10px 32px rgba(0, 0, 0, 0.42);
}

.self-preview :deep(.media-video),
.waiting-self :deep(.media-video) {
  transform: scaleX(-1);
}

.self-name,
.waiting-self > span {
  position: absolute;
  left: 12px;
  bottom: 9px;
  max-width: calc(100% - 24px);
  padding: 5px 9px;
  border-radius: 999px;
  background: rgba(4, 6, 10, 0.66);
  font-size: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.self-camera-off {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  color: #d6dae1;
  background: rgba(5, 7, 11, 0.78);
}

.participant-list {
  position: absolute;
  z-index: 4;
  left: 18px;
  bottom: 20px;
  display: flex;
  max-width: calc(100% - 310px);
  gap: 8px;
  overflow-x: auto;
  scrollbar-width: none;
}

.participant-list::-webkit-scrollbar {
  display: none;
}

.participant-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
  max-width: 190px;
  padding: 7px 10px 7px 7px;
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: 12px;
  background: rgba(13, 16, 22, 0.78);
  color: #d4d8e0;
  cursor: pointer;
  backdrop-filter: blur(12px);
}

.participant-chip.selected {
  border-color: rgba(167, 139, 250, 0.8);
  background: rgba(45, 37, 70, 0.84);
}

.participant-avatar {
  width: 28px;
  height: 28px;
  flex: 0 0 auto;
  display: grid;
  place-items: center;
  border-radius: 9px;
  background: linear-gradient(135deg, #7061d9, #4c86ce);
  color: white;
  font-size: 13px;
}

.participant-name {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 12px;
}

.participant-index {
  color: #9299a5;
  font-size: 11px;
}

.waiting-stage {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.waiting-copy {
  width: min(100%, 440px);
  padding: 36px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.035);
  text-align: center;
}

.waiting-icon {
  display: grid;
  width: 58px;
  height: 58px;
  margin: 0 auto 22px;
  place-items: center;
  border: 1px solid rgba(167, 139, 250, 0.25);
  border-radius: 19px;
  background: rgba(124, 92, 255, 0.14);
  color: #c4b5fd;
  font-size: 28px;
}

.eyebrow {
  color: #a7aebb;
  font-size: 12px;
  letter-spacing: 0.08em;
}

.waiting-copy h1 {
  margin: 10px 0;
  font-size: clamp(22px, 3vw, 30px);
}

.waiting-copy p {
  margin: 0 auto 22px;
  max-width: 320px;
  color: #9ba2af;
  font-size: 14px;
  line-height: 1.65;
}

.invite-cta {
  padding: 11px 16px;
  border: 1px solid rgba(167, 139, 250, 0.4);
  border-radius: 12px;
  background: rgba(124, 92, 255, 0.16);
  color: #ded6ff;
  font-size: 13px;
  cursor: pointer;
}

.invite-cta span {
  margin-left: 8px;
}

.waiting-self {
  position: absolute;
  right: 22px;
  bottom: 22px;
  width: clamp(140px, 18vw, 210px);
  aspect-ratio: 16 / 10;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 14px;
  background: #171b22;
  box-shadow: 0 10px 32px rgba(0, 0, 0, 0.42);
}

.waiting-self > small {
  position: absolute;
  inset: 0;
  display: grid;
  place-items: center;
  background: rgba(5, 7, 11, 0.72);
  color: #d6dae1;
}

.controls {
  flex-shrink: 0;
  display: flex;
  justify-content: center;
  gap: 26px;
  padding: 12px 16px calc(14px + env(safe-area-inset-bottom));
  border-top: 1px solid rgba(255, 255, 255, 0.07);
  background: #0b0d12;
}

.control {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  border: none;
  background: transparent;
  color: var(--muted);
}

.control-icon {
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  font-size: 22px;
  background: var(--panel-strong);
  border: 1px solid var(--border);
  transition: all 0.2s;
}

.control:hover .control-icon {
  border-color: rgba(255, 255, 255, 0.26);
}

.control.off .control-icon {
  background: rgba(255, 77, 109, 0.18);
  border-color: rgba(255, 77, 109, 0.45);
}

.control.hangup .control-icon {
  background: var(--danger);
  border-color: transparent;
}

.control-label {
  font-size: 11px;
}

.error-overlay {
  position: fixed;
  inset: 0;
  z-index: 20;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background: rgba(5, 7, 11, 0.85);
  backdrop-filter: blur(6px);
}

.error-card {
  width: 100%;
  max-width: 380px;
  padding: 28px 24px;
  text-align: center;
  border-radius: 20px;
  background: #111521;
  border: 1px solid var(--border);
}

.error-emoji {
  font-size: 40px;
}

.error-card h2 {
  margin: 10px 0 8px;
  font-size: 19px;
}

.error-card p {
  margin: 0 0 20px;
  font-size: 13px;
  line-height: 1.7;
  color: var(--muted);
}

.primary-btn {
  width: 100%;
  height: 46px;
  border: none;
  border-radius: 13px;
  background: linear-gradient(135deg, var(--accent), var(--accent-2));
  color: #fff;
  font-size: 15px;
  font-weight: 700;
}

.toast {
  position: fixed;
  top: 24px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 30;
  max-width: calc(100vw - 40px);
  padding: 10px 18px;
  border-radius: 999px;
  background: rgba(17, 21, 33, 0.95);
  border: 1px solid var(--border);
  font-size: 13px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.toast-enter-active,
.toast-leave-active {
  transition: opacity 0.2s, transform 0.2s;
}

.toast-enter-from,
.toast-leave-to {
  opacity: 0;
  transform: translate(-50%, -10px);
}

@media (max-width: 640px) {
  .call-header {
    gap: 8px;
    padding: 10px 12px;
  }

  .room-id {
    font-size: 14px;
  }

  .status {
    margin-left: auto;
    padding: 5px 9px;
    font-size: 11px;
  }

  .header-actions {
    margin-left: 0;
  }

  .header-actions .ghost-btn {
    padding: 7px 9px;
    font-size: 11px;
  }

  .fullscreen-header-btn {
    display: none;
  }

  .call-stage {
    padding: 8px;
  }

  .remote-stage,
  .waiting-stage {
    border-radius: 14px;
  }

  .stage-topline {
    padding: 12px;
  }

  .self-preview {
    right: 12px;
    bottom: 14px;
    width: clamp(116px, 31vw, 160px);
    border-radius: 11px;
  }

  .participant-list {
    left: 10px;
    bottom: 12px;
    max-width: calc(100% - 145px);
  }

  .participant-chip {
    gap: 6px;
    padding: 5px 7px;
  }

  .participant-avatar {
    width: 24px;
    height: 24px;
  }

  .participant-name {
    max-width: 70px;
  }

  .waiting-stage {
    align-items: flex-start;
    padding: 12vh 16px 140px;
  }

  .waiting-copy {
    padding: 24px 16px;
    background: transparent;
    border: none;
  }

  .waiting-self {
    right: 12px;
    bottom: 14px;
    width: clamp(116px, 31vw, 160px);
    border-radius: 11px;
  }

  .controls {
    gap: clamp(18px, 7vw, 32px);
    padding-top: 10px;
  }

  .control-icon {
    width: 50px;
    height: 50px;
  }
}

@media (max-width: 390px) {
  .room-label {
    display: none;
  }

  .header-actions .ghost-btn {
    padding-inline: 7px;
  }

  .status {
    padding-inline: 7px;
  }
}

@media (orientation: landscape) and (max-height: 520px) {
  .call-header {
    padding: 6px 12px;
  }

  .call-stage {
    padding: 6px 10px;
  }

  .controls {
    padding-top: 6px;
    padding-bottom: calc(6px + env(safe-area-inset-bottom));
  }

  .control-icon {
    width: 42px;
    height: 42px;
  }

  .control-label {
    display: none;
  }
}
</style>
