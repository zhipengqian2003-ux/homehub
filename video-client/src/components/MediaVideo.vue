<template>
  <video ref="videoEl" class="media-video" autoplay playsinline webkit-playsinline :muted="muted" @loadedmetadata="onLoadedMetadata" @canplay="resumePlayback"></video>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'

const props = defineProps({
  stream: {
    type: Object,
    default: null
  },
  muted: {
    type: Boolean,
    default: false
  },
  recoverStalled: {
    type: Boolean,
    default: false
  }
})
const emit = defineEmits(['loadedmetadata'])

const videoEl = ref(null)
let attachedStream = null
let attachedTracks = []
let frameWatchdog = null
let frameCallbackId = null
let frameCallbackElement = null
let lastPresentedFrames = 0
let lastVideoTime = 0
let lastProgressAt = Date.now()
let lastRecoveryAt = 0
let recoveryLevel = 0
let recovering = false

function onLoadedMetadata() {
  const el = videoEl.value
  if (!el) return
  emit('loadedmetadata', { width: el.videoWidth, height: el.videoHeight })
  resumePlayback()
}

function resumePlayback() {
  const el = videoEl.value
  if (!el || !el.srcObject || document.visibilityState === 'hidden') return
  if (el.paused || el.readyState < HTMLMediaElement.HAVE_FUTURE_DATA) {
    el.play().catch(() => {})
  }
}

function onTrackUnmute() {
  resumePlayback()
}

function attach(stream) {
  const el = videoEl.value
  if (!el) return
  if (attachedStream !== stream) {
    attachedTracks.forEach(track => track.removeEventListener('unmute', onTrackUnmute))
    attachedTracks = stream?.getVideoTracks() || []
    attachedTracks.forEach(track => track.addEventListener('unmute', onTrackUnmute))
    attachedStream = stream
    el.srcObject = stream || null
    lastVideoTime = 0
    lastProgressAt = Date.now()
    recoveryLevel = 0
  }
  observePresentedFrames()
  resumePlayback()
}

function observePresentedFrames() {
  const el = videoEl.value
  if (!el || typeof el.requestVideoFrameCallback !== 'function' || frameCallbackElement === el) return
  frameCallbackElement = el
  const onFrame = (_time, metadata) => {
    if (frameCallbackElement !== el) return
    if (metadata.presentedFrames > lastPresentedFrames) {
      lastPresentedFrames = metadata.presentedFrames
      lastProgressAt = Date.now()
    }
    frameCallbackId = el.requestVideoFrameCallback(onFrame)
  }
  frameCallbackId = el.requestVideoFrameCallback(onFrame)
}

function startFrameWatchdog() {
  stopFrameWatchdog()
  if (!props.recoverStalled) return
  frameWatchdog = window.setInterval(checkVideoProgress, 2500)
}

function stopFrameWatchdog() {
  if (frameWatchdog) {
    window.clearInterval(frameWatchdog)
    frameWatchdog = null
  }
}

function checkVideoProgress() {
  const el = videoEl.value
  const stream = props.stream
  const track = stream?.getVideoTracks?.()[0]
  const now = Date.now()
  if (el?.paused && stream && track?.enabled && track.readyState === 'live') {
    resumePlayback()
  }
  if (!el || !stream || !track || document.visibilityState === 'hidden'
      || track.readyState !== 'live' || !track.enabled || track.muted
      || el.paused || el.readyState < HTMLMediaElement.HAVE_CURRENT_DATA) {
    lastVideoTime = el?.currentTime || 0
    lastProgressAt = now
    return
  }

  if (typeof el.requestVideoFrameCallback === 'function') {
    if (now - lastProgressAt < 7000) return
  } else if (el.currentTime > lastVideoTime + 0.03) {
    lastVideoTime = el.currentTime
    lastProgressAt = now
    return
  } else if (now - lastProgressAt < 7000) {
    return
  }

  if (now - lastRecoveryAt < 12000 || recovering) return
  recoverVideoElement(el, stream, track, now)
}

async function recoverVideoElement(el, stream, track, now) {
  recovering = true
  lastRecoveryAt = now
  try {
    // First reset only the WebView's preview element. If it stalls again,
    // lower camera capture load once; WebRTC keeps using the same live track.
    if (recoveryLevel > 0 && recoveryLevel < 2) {
      try {
        await track.applyConstraints({
          width: { max: 960 },
          height: { max: 960 },
          frameRate: { ideal: 24, max: 24 }
        })
        recoveryLevel = 2
      } catch {
        recoveryLevel = 2
      }
    } else {
      recoveryLevel = 1
    }

    el.pause()
    el.srcObject = null
    await new Promise(resolve => window.setTimeout(resolve, 120))
    if (videoEl.value !== el || props.stream !== stream || track.readyState !== 'live') return
    el.srcObject = stream
    await el.play().catch(() => {})
    lastVideoTime = el.currentTime
    lastProgressAt = Date.now()
  } finally {
    recovering = false
  }
}

function onVisibilityChange() {
  if (document.visibilityState === 'visible') attach(props.stream)
}

onMounted(() => {
  attach(props.stream)
  startFrameWatchdog()
  document.addEventListener('visibilitychange', onVisibilityChange)
  window.addEventListener('pageshow', onVisibilityChange)
  window.addEventListener('resume', onVisibilityChange)
})
onBeforeUnmount(() => {
  document.removeEventListener('visibilitychange', onVisibilityChange)
  window.removeEventListener('pageshow', onVisibilityChange)
  window.removeEventListener('resume', onVisibilityChange)
  stopFrameWatchdog()
  if (frameCallbackElement && frameCallbackId !== null
      && typeof frameCallbackElement.cancelVideoFrameCallback === 'function') {
    frameCallbackElement.cancelVideoFrameCallback(frameCallbackId)
  }
  frameCallbackElement = null
  frameCallbackId = null
  attachedTracks.forEach(track => track.removeEventListener('unmute', onTrackUnmute))
  attachedTracks = []
  attachedStream = null
})
watch(() => props.stream, attach)
watch(() => props.recoverStalled, startFrameWatchdog)
watch(() => props.muted, value => {
  if (videoEl.value) videoEl.value.muted = value
})
</script>

<style scoped>
.media-video {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
  background: #05070b;
}
</style>
