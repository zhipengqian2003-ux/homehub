<template>
  <div class="call-page">
    <header class="call-header">
      <div class="room-block">
        <span class="room-label">房间</span>
        <strong class="room-id">{{ room }}</strong>
      </div>

      <div class="status" :class="{ live: status === 'connected', error: status === 'error' }">
        <span class="dot"></span>
        {{ statusText }}
      </div>

      <button class="ghost-btn" @click="copyInvite">复制邀请</button>
    </header>

    <main class="video-grid" :class="{ single: remotes.length === 0 }">
      <div class="video-tile local">
        <MediaVideo :stream="localStream" muted />
        <span class="tile-name">我 · {{ displayName }}</span>
        <span v-if="!cameraEnabled" class="camera-off">摄像头已关闭</span>
      </div>

      <div v-for="remote in remotes" :key="remote.id" class="video-tile">
        <MediaVideo :stream="remote.stream" />
        <span class="tile-name">{{ remote.name }}</span>
        <span v-if="!remote.stream" class="connecting-hint">正在连接…</span>
      </div>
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
import { onBeforeUnmount, onMounted, ref } from 'vue'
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
let noticeTimer = null

onMounted(() => {
  start(props.room, displayName)
})

onBeforeUnmount(() => {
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

function leave() {
  hangUp()
  router.replace('/')
}
</script>

<style scoped>
.call-page {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #07090e;
  overflow: hidden;
}

.call-header {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 18px;
  border-bottom: 1px solid var(--border);
  background: rgba(11, 14, 21, 0.9);
  backdrop-filter: blur(14px);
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

.status {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-left: auto;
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
  background: var(--panel);
  color: var(--muted);
  font-size: 12px;
}

.ghost-btn:hover {
  color: var(--text);
}

.video-grid {
  flex: 1;
  min-height: 0;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  align-content: center;
  gap: 14px;
  padding: 18px;
  overflow-y: auto;
}

.video-grid.single {
  grid-template-columns: minmax(0, 860px);
  justify-content: center;
}

.video-tile {
  position: relative;
  aspect-ratio: 16 / 9;
  max-height: 100%;
  border-radius: 18px;
  overflow: hidden;
  background: #10131c;
  border: 1px solid var(--border);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.35);
}

.local :deep(.media-video) {
  transform: scaleX(-1);
}

.tile-name {
  position: absolute;
  left: 12px;
  bottom: 10px;
  max-width: calc(100% - 24px);
  padding: 4px 10px;
  border-radius: 999px;
  background: rgba(4, 6, 10, 0.6);
  backdrop-filter: blur(8px);
  font-size: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.camera-off,
.connecting-hint {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: var(--muted);
  background: rgba(5, 7, 11, 0.72);
}

.controls {
  flex-shrink: 0;
  display: flex;
  justify-content: center;
  gap: 26px;
  padding: 18px 16px calc(18px + env(safe-area-inset-bottom));
  border-top: 1px solid var(--border);
  background: rgba(11, 14, 21, 0.92);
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
    flex-wrap: wrap;
    gap: 10px;
    padding: 12px 14px;
  }

  .video-grid {
    grid-template-columns: 1fr;
    align-content: start;
    padding: 12px;
  }

  .controls {
    gap: 18px;
  }
}
</style>
