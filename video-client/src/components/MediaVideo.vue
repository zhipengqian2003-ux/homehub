<template>
  <video ref="videoEl" class="media-video" autoplay playsinline :muted="muted" @loadedmetadata="onLoadedMetadata"></video>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'

const props = defineProps({
  stream: {
    type: Object,
    default: null
  },
  muted: {
    type: Boolean,
    default: false
  }
})
const emit = defineEmits(['loadedmetadata'])

const videoEl = ref(null)

function onLoadedMetadata() {
  const el = videoEl.value
  if (el) emit('loadedmetadata', { width: el.videoWidth, height: el.videoHeight })
}

function attach(stream) {
  const el = videoEl.value
  if (!el) return
  if (el.srcObject !== stream) {
    el.srcObject = stream || null
  }
  if (stream) {
    el.play().catch(() => {})
  }
}

onMounted(() => attach(props.stream))
watch(() => props.stream, attach)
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
