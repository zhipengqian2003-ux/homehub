<template>
  <div ref="callPage" class="call-page" :class="{ fullscreen, 'chrome-hidden': !controlsVisible, 'pip-mode': pipMode, 'remote-portrait': remotePortrait, 'self-promoted': selfPromoted }" @pointermove="revealChrome" @pointerdown="revealChrome" @touchstart.passive="revealChrome" @keydown="revealChrome">
    <header class="call-header">
      <router-link class="call-brand" to="/" aria-label="HomeHub 视频首页">
        <span class="call-brand-mark"><AppIcon name="video" /></span>
        <span>homehub <b>video</b></span>
      </router-link>
      <span class="header-divider"></span>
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
      </div>
    </header>

    <main class="call-stage">
      <section v-if="activeRemote" class="remote-stage" aria-label="对方视频画面">
        <MediaVideo
          :key="selfPromoted ? 'local-main-video' : activeRemote.id"
          :stream="selfPromoted ? localStream : activeRemote.stream"
          :muted="selfPromoted"
          :class="{ 'self-main-video': selfPromoted, 'rear-camera': selfPromoted && cameraFacingMode === 'environment' }"
          @loadedmetadata="onRemoteVideoMetadata"
        />
        <div class="stage-topline">
          <div class="stage-person">
            <span class="live-indicator"></span>
            <span class="stage-name">{{ activeRemote.name }}</span>
            <span v-if="remotes.length > 1" class="stage-count">{{ activeRemoteIndex + 1 }} / {{ remotes.length }}</span>
          </div>
          <div class="stage-actions">
            <button v-if="fullscreen" class="icon-btn orientation-floating" :aria-label="orientationActionLabel" @click="toggleOrientation">
              <span aria-hidden="true">↻</span>
              <span>{{ orientationActionLabel }}</span>
            </button>
            <button class="icon-btn stage-fullscreen-btn" :aria-label="fullscreen ? '退出全屏' : '全屏显示'" @click="toggleFullscreen">
              <span aria-hidden="true">⛶</span>
              <span class="fullscreen-label">{{ fullscreen ? '退出全屏' : '全屏' }}</span>
            </button>
          </div>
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

        <div
          class="self-preview"
          :class="{ 'camera-disabled': !selfPromoted && !cameraEnabled, 'rear-camera': !selfPromoted && cameraFacingMode === 'environment', 'remote-preview': selfPromoted, dragging: previewDragging }"
          :style="previewPositionStyle"
          @pointerdown="startPreviewDrag"
          @pointermove="movePreviewDrag"
          @pointerup="endPreviewDrag"
          @pointercancel="endPreviewDrag"
          @click.stop="onPreviewClick"
          @dblclick.stop.prevent
        >
          <MediaVideo :key="selfPromoted ? activeRemote.id : 'local-preview'" :stream="selfPromoted ? activeRemote.stream : localStream" muted :recover-stalled="!selfPromoted" />
          <div v-if="!selfPromoted && !cameraEnabled" class="self-camera-off">摄像头已关闭</div>
          <span class="self-name">{{ selfPromoted ? activeRemote.name : `我 · ${displayName}` }}</span>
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
        <div
          class="waiting-self"
          :class="{ 'rear-camera': cameraFacingMode === 'environment', dragging: previewDragging }"
          :style="previewPositionStyle"
          @pointerdown="startPreviewDrag"
          @pointermove="movePreviewDrag"
          @pointerup="endPreviewDrag"
          @pointercancel="endPreviewDrag"
          @click.stop="openSelfViewer"
          @dblclick.stop.prevent
        >
          <MediaVideo :stream="localStream" muted recover-stalled />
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
        <span class="control-icon"><AppIcon :name="micEnabled ? 'mic' : 'mic-off'" /></span>
        <span class="control-label">{{ micEnabled ? '静音' : '取消静音' }}</span>
      </button>
      <button class="control" :class="{ off: !cameraEnabled }" @click="toggleCamera">
        <span class="control-icon"><AppIcon :name="cameraEnabled ? 'camera' : 'camera-off'" /></span>
        <span class="control-label">{{ cameraEnabled ? '关闭摄像头' : '开启摄像头' }}</span>
      </button>
      <button class="control switch-camera-control" :disabled="!localStream || cameraSwitching" aria-label="切换前后摄像头" @click="switchCameraView">
        <span class="control-icon"><AppIcon name="switch" /></span>
        <span class="control-label">{{ cameraSwitching ? '切换中' : '切换镜头' }}</span>
      </button>
      <button class="control hangup" @click="leave">
        <span class="control-icon"><AppIcon name="phone" /></span>
        <span class="control-label">挂断</span>
      </button>
    </footer>

    <teleport to="body">
      <div v-if="selfViewerOpen" class="self-viewer" role="dialog" aria-modal="true" aria-label="我的视频预览" @click.self="closeSelfViewer">
        <button class="self-viewer-close" aria-label="关闭放大预览" @click="closeSelfViewer">×</button>
        <div class="self-viewer-video" :class="{ 'rear-camera': cameraFacingMode === 'environment' }">
          <MediaVideo :stream="localStream" muted />
          <div v-if="!cameraEnabled" class="self-viewer-off">摄像头已关闭</div>
          <span class="self-viewer-name">我 · {{ displayName }}</span>
        </div>
      </div>
    </teleport>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import AppIcon from '../components/AppIcon.vue'
import MediaVideo from '../components/MediaVideo.vue'
import { useVideoCall } from '../composables/useVideoCall'
import { setCallPipEnabled } from '../native/callPip'
import { lockWebLandscape, unlockWebOrientation } from '../utils/webFullscreen'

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
  cameraFacingMode,
  cameraSwitching,
  start,
  hangUp,
  toggleMic,
  toggleCamera,
  switchCamera
} = useVideoCall()

const user = (() => {
  try {
    return JSON.parse(localStorage.getItem('videoUser') || 'null')
  } catch {
    return null
  }
})()

const displayName = (localStorage.getItem('videoName') || user?.username || '访客').slice(0, 32)

const notice = ref('')
const callPage = ref(null)
const fullscreen = ref(false)
const controlsVisible = ref(true)
const pipMode = ref(false)
const selectedRemoteId = ref('')
const previewPosition = ref(null)
const previewDragging = ref(false)
const selfViewerOpen = ref(false)
const remotePortrait = ref(false)
const selfPromoted = ref(false)
const isLandscape = ref(window.screen?.orientation?.type?.startsWith('landscape') || false)
const orientationActionLabel = computed(() => isLandscape.value ? '切换竖屏' : '切换横屏')
const activeRemote = computed(() =>
  remotes.value.find(remote => remote.id === selectedRemoteId.value) || remotes.value[0] || null
)
const activeRemoteIndex = computed(() =>
  Math.max(0, remotes.value.findIndex(remote => remote.id === activeRemote.value?.id))
)
watch(() => activeRemote.value?.id, () => {
  remotePortrait.value = false
  selfPromoted.value = false
})
const previewPositionStyle = computed(() => previewPosition.value
  ? { left: `${previewPosition.value.left}px`, top: `${previewPosition.value.top}px`, right: 'auto', bottom: 'auto' }
  : undefined
)
let noticeTimer = null
let chromeTimer = null
let previewDragState = null

function syncFullscreen() {
  fullscreen.value = document.fullscreenElement === callPage.value
    || document.fullscreenElement === document.documentElement
}

function syncOrientation() {
  isLandscape.value = Boolean(window.screen?.orientation?.type?.startsWith('landscape'))
}

onMounted(() => {
  document.addEventListener('fullscreenchange', syncFullscreen)
  window.screen?.orientation?.addEventListener?.('change', syncOrientation)
  syncFullscreen()
  window.addEventListener('homehub-pip-change', onPipChange)
  window.addEventListener('pointermove', revealChrome)
  window.addEventListener('keydown', revealChrome)
  window.addEventListener('keydown', handleSelfViewerKey)
  scheduleChromeHide()
  start(props.room, displayName)
})

onBeforeUnmount(() => {
  document.removeEventListener('fullscreenchange', syncFullscreen)
  window.screen?.orientation?.removeEventListener?.('change', syncOrientation)
  window.removeEventListener('pointermove', revealChrome)
  window.removeEventListener('keydown', revealChrome)
  window.removeEventListener('keydown', handleSelfViewerKey)
  window.removeEventListener('homehub-pip-change', onPipChange)
  window.clearTimeout(chromeTimer)
  window.clearTimeout(noticeTimer)
  setCallPipEnabled(false)
  unlockWebOrientation()
  exitCallFullscreen()
  hangUp()
})

watch(status, (value) => {
  setCallPipEnabled(value === 'connected')
  if (value === 'connected') scheduleChromeHide()
  else {
    controlsVisible.value = true
    window.clearTimeout(chromeTimer)
  }
})

function onPipChange(event) {
  pipMode.value = Boolean(event.detail?.active)
}

function scheduleChromeHide() {
  window.clearTimeout(chromeTimer)
  chromeTimer = window.setTimeout(() => {
    if (status.value === 'connected') controlsVisible.value = false
  }, 2800)
}

function revealChrome() {
  controlsVisible.value = true
  if (status.value === 'connected') scheduleChromeHide()
}

function startPreviewDrag(event) {
  if (event.pointerType === 'touch' || window.innerWidth <= 640) return
  const preview = event.currentTarget
  const stage = preview.closest('.remote-stage, .waiting-stage')
  if (!stage) return

  const stageRect = stage.getBoundingClientRect()
  const previewRect = preview.getBoundingClientRect()
  previewDragState = {
    pointerId: event.pointerId,
    stageRect,
    width: previewRect.width,
    height: previewRect.height,
    offsetX: event.clientX - previewRect.left,
    offsetY: event.clientY - previewRect.top,
    moved: false
  }
  preview.setPointerCapture(event.pointerId)
  previewDragging.value = true
}

function movePreviewDrag(event) {
  if (!previewDragState || event.pointerId !== previewDragState.pointerId) return
  const drag = previewDragState
  const left = Math.max(0, Math.min(
    event.clientX - drag.stageRect.left - drag.offsetX,
    drag.stageRect.width - drag.width
  ))
  const top = Math.max(0, Math.min(
    event.clientY - drag.stageRect.top - drag.offsetY,
    drag.stageRect.height - drag.height
  ))
  if (Math.abs(left - (previewPosition.value?.left ?? drag.stageRect.width - drag.width - 22)) > 3
      || Math.abs(top - (previewPosition.value?.top ?? drag.stageRect.height - drag.height - 22)) > 3) {
    drag.moved = true
  }
  previewPosition.value = { left, top }
}

function endPreviewDrag(event) {
  if (!previewDragState || (event && event.pointerId !== previewDragState.pointerId)) return
  try {
    if (event?.currentTarget?.hasPointerCapture(event.pointerId)) {
      event.currentTarget.releasePointerCapture(event.pointerId)
    }
  } catch {
    // The browser may release capture automatically when the pointer leaves.
  }
  previewDragState = null
  previewDragging.value = false
}

function openSelfViewer() {
  if (window.innerWidth <= 640 || window.matchMedia('(pointer: coarse)').matches) {
    selfViewerOpen.value = true
  }
}

function closeSelfViewer() {
  selfViewerOpen.value = false
}

function onPreviewClick() {
  if (activeRemote.value) {
    selfPromoted.value = !selfPromoted.value
  }
}

function handleSelfViewerKey(event) {
  if (event.key === 'Escape' && selfViewerOpen.value) closeSelfViewer()
}

function onRemoteVideoMetadata({ width, height }) {
  remotePortrait.value = height > width
}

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
      lockWebLandscape()
    } else {
      showNotice('当前浏览器不支持全屏显示')
    }
  } catch {
    showNotice('无法切换全屏，请检查浏览器权限')
  }
}

async function switchCameraView() {
  try {
    await switchCamera()
    showNotice(cameraFacingMode.value === 'environment' ? '已切换到后置摄像头' : '已切换到前置摄像头')
  } catch (error) {
    showNotice(error?.message || '切换摄像头失败，请检查摄像头权限')
  }
}

async function toggleOrientation() {
  const orientation = window.screen?.orientation
  if (typeof orientation?.lock !== 'function') {
    showNotice('当前浏览器不支持切换屏幕方向')
    return
  }

  try {
    if (!document.fullscreenElement) {
      if (!callPage.value?.requestFullscreen) {
        showNotice('请先进入全屏，再切换屏幕方向')
        return
      }
      await callPage.value.requestFullscreen()
    }
    const target = isLandscape.value ? 'portrait' : 'landscape'
    await orientation.lock(target)
    isLandscape.value = target === 'landscape'
  } catch {
    showNotice('切换失败，请保持全屏并允许屏幕旋转')
  }
}

function exitCallFullscreen() {
  if (!document.fullscreenElement) return
  document.exitFullscreen().catch(() => {})
}

function leave() {
  hangUp()
  unlockWebOrientation()
  exitCallFullscreen()
  router.replace('/')
}
</script>

<style scoped>
.call-page {
  --stage-bg: #050506;
  height: 100%;
  height: 100dvh;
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

.call-page.pip-mode {
  width: 100%;
  height: 100%;
  min-height: 100%;
  padding: 0;
  background: #050609;
}

.pip-mode .call-header,
.pip-mode .controls,
.pip-mode .stage-topline,
.pip-mode .participant-list,
.pip-mode .self-preview {
  display: none !important;
}

.pip-mode .call-stage {
  padding: 0;
}

.pip-mode .remote-stage,
.pip-mode .waiting-stage {
  border: 0;
  border-radius: 0;
  box-shadow: none;
}

.pip-mode .remote-stage :deep(.media-video) {
  object-fit: contain;
}

.pip-mode.remote-portrait .remote-stage :deep(.media-video) {
  object-fit: cover;
}

.call-header {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  background: rgba(18, 18, 20, 0.76);
  backdrop-filter: blur(24px) saturate(150%);
  transition: max-height .28s ease, padding .28s ease, opacity .22s ease, transform .28s ease;
  max-height: 72px;
  overflow: hidden;
}

.room-block {
  display: flex;
  align-items: baseline;
  gap: 8px;
  min-width: 0;
}

.call-brand {
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  gap: 8px;
  color: #e7e4ef;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: -0.02em;
  text-decoration: none;
}

.call-brand b {
  color: #a9a2c9;
  font-weight: 450;
}

.call-brand-mark {
  display: grid;
  width: 27px;
  height: 27px;
  place-items: center;
  border: 1px solid rgba(198, 180, 255, 0.32);
  border-radius: 10px;
  background: linear-gradient(145deg, #7966cb, #4c407f);
  color: white;
  font-size: 13px;
  font-weight: 800;
}

.call-brand-mark :deep(.app-icon) {
  width: 16px;
  height: 16px;
}

.header-divider {
  width: 1px;
  height: 22px;
  flex: 0 0 auto;
  background: rgba(255, 255, 255, 0.12);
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
  border-radius: 12px;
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
  transition: opacity .22s ease, transform .22s ease;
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
  cursor: grab;
  user-select: none;
}

.waiting-self {
  cursor: grab;
  user-select: none;
}

.self-preview.dragging,
.waiting-self.dragging {
  cursor: grabbing;
  transition: none;
}

.self-preview :deep(.media-video),
.waiting-self :deep(.media-video) {
  pointer-events: none;
}

@media (min-width: 641px) {
  .self-preview,
  .waiting-self {
    touch-action: none;
  }
}

.self-preview :deep(.media-video),
.waiting-self :deep(.media-video) {
  transform: scaleX(-1);
}

.self-preview.rear-camera :deep(.media-video),
.waiting-self.rear-camera :deep(.media-video) {
  transform: none;
}

.self-preview.remote-preview :deep(.media-video) {
  transform: none;
}

.self-promoted .remote-stage :deep(.media-video.self-main-video) {
  object-fit: contain;
}

.self-promoted .remote-stage :deep(.media-video.self-main-video:not(.rear-camera)) {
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
  transition: opacity .22s ease, transform .22s ease;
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
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  background: rgba(18, 18, 20, 0.78);
  backdrop-filter: blur(24px) saturate(150%);
  max-height: 110px;
  overflow: hidden;
  transition: max-height .28s ease, padding .28s ease, opacity .22s ease, transform .28s ease;
}

.chrome-hidden .call-header {
  max-height: 0;
  padding-top: 0;
  padding-bottom: 0;
  border-color: transparent;
  opacity: 0;
  transform: translateY(-100%);
  pointer-events: none;
}

.chrome-hidden .controls {
  max-height: 0;
  padding-top: 0;
  padding-bottom: 0;
  border-color: transparent;
  opacity: 0;
  transform: translateY(100%);
  pointer-events: none;
}

.chrome-hidden .stage-topline,
.chrome-hidden .participant-list {
  opacity: 0;
  transform: translateY(-6px);
  pointer-events: none;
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

.control-icon :deep(.app-icon) {
  width: 23px;
  height: 23px;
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

.switch-camera-control {
  display: flex;
}

.orientation-control {
  display: none;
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

.self-viewer {
  position: fixed;
  z-index: 100;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #030405;
}

.self-viewer-video {
  position: relative;
  width: 100vw;
  height: 100dvh;
  overflow: hidden;
  background: #030405;
}

.self-viewer-video :deep(.media-video) {
  object-fit: contain;
  transform: scaleX(-1);
}

.self-viewer-video.rear-camera :deep(.media-video) {
  transform: none;
}

.self-viewer-name {
  position: absolute;
  right: 18px;
  bottom: calc(20px + env(safe-area-inset-bottom));
  left: 18px;
  color: rgba(255, 255, 255, 0.84);
  font-size: 13px;
  text-align: center;
  pointer-events: none;
}

.self-viewer-off {
  position: absolute;
  inset: 0;
  display: grid;
  place-items: center;
  background: rgba(5, 7, 11, 0.84);
  color: #e2e4e9;
}

.self-viewer-close {
  position: absolute;
  z-index: 2;
  top: calc(14px + env(safe-area-inset-top));
  right: 16px;
  display: grid;
  width: 42px;
  height: 42px;
  place-items: center;
  border: 1px solid rgba(255, 255, 255, 0.22);
  border-radius: 50%;
  background: rgba(20, 22, 28, 0.7);
  color: white;
  font-size: 28px;
  line-height: 1;
}

@media (max-width: 640px) {
  .call-page {
    position: relative;
    height: 100dvh;
    min-height: 100dvh;
    background: #050609;
  }

  .call-header {
    position: absolute;
    z-index: 6;
    inset: env(safe-area-inset-top) 0 auto;
    max-height: 62px;
    padding: 10px 12px;
    gap: 8px;
    border: 0;
    background: linear-gradient(180deg, rgba(5, 6, 9, 0.78), transparent);
  }

  .room-id {
    font-size: 14px;
  }

  .call-brand {
    font-size: 0;
  }

  .call-brand-mark {
    font-size: 13px;
  }

  .header-divider {
    height: 18px;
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

  .call-stage {
    padding: 0;
  }

  .remote-stage {
    border: 0;
    border-radius: 0;
    background: #050609;
  }

  .remote-stage :deep(.media-video) {
    object-fit: contain;
  }

  .remote-portrait .remote-stage :deep(.media-video) {
    object-fit: cover;
  }

  .waiting-stage {
    border: 0;
    border-radius: 0;
  }

  .stage-topline {
    padding: calc(58px + env(safe-area-inset-top)) 12px 12px;
  }

  .self-preview {
    right: 14px;
    bottom: calc(92px + env(safe-area-inset-bottom));
    width: clamp(92px, 27vw, 124px);
    aspect-ratio: 9 / 16;
    border-radius: 11px;
  }

  .participant-list {
    left: 12px;
    bottom: calc(96px + env(safe-area-inset-bottom));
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
    padding: calc(15vh + env(safe-area-inset-top)) 16px 170px;
  }

  .waiting-copy {
    padding: 24px 16px;
    background: transparent;
    border: none;
  }

  .waiting-self {
    right: 14px;
    bottom: calc(92px + env(safe-area-inset-bottom));
    width: clamp(92px, 27vw, 124px);
    aspect-ratio: 9 / 16;
    border-radius: 11px;
  }

  .controls {
    position: absolute;
    z-index: 6;
    inset: auto 0 env(safe-area-inset-bottom);
    gap: clamp(8px, 3vw, 16px);
    max-height: 100px;
    padding: 10px 16px 12px;
    border: 1px solid rgba(255, 255, 255, 0.07);
    border-right: 0;
    border-bottom: 0;
    border-left: 0;
    border-radius: 18px 18px 0 0;
    background: linear-gradient(180deg, rgba(17, 19, 25, 0.82), rgba(10, 11, 15, 0.96));
    backdrop-filter: blur(18px);
  }

  .switch-camera-control {
    display: flex;
  }

  .control-icon {
    width: 46px;
    height: 46px;
  }

  .switch-camera-control:disabled {
    opacity: 0.45;
  }

  .chrome-hidden .call-header {
    transform: translateY(-115%);
  }

  .chrome-hidden .controls {
    transform: translateY(115%);
  }
}

.stage-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  pointer-events: auto;
}

.orientation-floating {
  display: none;
}

.call-page.fullscreen .orientation-floating {
  display: inline-flex;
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

  .call-stage {
    padding: 0;
  }

  .call-header {
    padding: 5px 12px;
  }

  .controls {
    padding: 5px 16px 7px;
  }

  .self-preview,
  .waiting-self {
    bottom: calc(62px + env(safe-area-inset-bottom));
    width: clamp(112px, 23vw, 160px);
    aspect-ratio: 16 / 10;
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
