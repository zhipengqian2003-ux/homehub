import { computed, markRaw, ref, shallowRef } from 'vue'

/** 默认 STUN；公网部署（尤其是跨运营商/跨 NAT）建议通过 VITE_ICE_SERVERS 配置 TURN */
const DEFAULT_ICE_SERVERS = [
  { urls: 'stun:stun.l.google.com:19302' },
  { urls: 'stun:stun1.l.google.com:19302' }
]

function resolveIceServers() {
  const raw = import.meta.env.VITE_ICE_SERVERS
  if (!raw) return DEFAULT_ICE_SERVERS
  try {
    const parsed = JSON.parse(raw)
    return Array.isArray(parsed) && parsed.length ? parsed : DEFAULT_ICE_SERVERS
  } catch {
    return DEFAULT_ICE_SERVERS
  }
}

const ICE_SERVERS = resolveIceServers()

// 统一前缀（dev / prod 默认都是 /homehub）
const API_PREFIX = (import.meta.env.API_PREFIX || '').replace(/\/+$/, '')

function signalingUrl(token) {
  const explicit = import.meta.env.VITE_WS_BASE_URL
  let base
  if (!explicit) {
    // 默认同源：<API_PREFIX>/api/ws
    base = `${location.protocol === 'https:' ? 'wss' : 'ws'}://${location.host}${API_PREFIX}`
  } else if (/^wss?:\/\//i.test(explicit)) {
    // 完整的 ws:// 或 wss:// 基址（代码会再拼 /api/ws）
    base = explicit.replace(/\/$/, '')
  } else {
    // 相对基址（如 /homehub），拼到当前站点的 ws(s) 地址上
    const path = explicit.startsWith('/') ? explicit : `/${explicit}`
    base = `${location.protocol === 'https:' ? 'wss' : 'ws'}://${location.host}${path.replace(/\/$/, '')}`
  }
  return `${base}/api/ws?token=${encodeURIComponent(token)}`
}

/**
 * 音频处理开关：默认全开。
 * 仅开发环境支持用 URL 参数做 A/B 排查（生产构建会忽略）：
 *   ?aec=0  关闭回声消除
 *   ?ns=0   关闭降噪
 *   ?agc=0  关闭自动增益
 * 例如 /video/call/123?aec=0&ns=0&agc=0 可以听到麦克风原始声音。
 */
function audioConstraints() {
  const constraints = {
    echoCancellation: true,
    noiseSuppression: true,
    autoGainControl: true,
    // 固定为语音常用的 48kHz 单声道，减少重采样和立体声噪声
    sampleRate: 48000,
    channelCount: 1
  }
  if (import.meta.env.DEV) {
    const params = new URLSearchParams(location.search)
    if (params.get('aec') === '0') constraints.echoCancellation = false
    if (params.get('ns') === '0') constraints.noiseSuppression = false
    if (params.get('agc') === '0') constraints.autoGainControl = false
  }
  return constraints
}

function mediaErrorMessage(error) {
  if (error?.name === 'NotAllowedError') {
    return '需要摄像头和麦克风权限，请在浏览器地址栏允许后重试'
  }
  if (error?.name === 'NotFoundError') {
    return '没有找到摄像头或麦克风设备'
  }
  if (error?.name === 'NotReadableError') {
    return '摄像头或麦克风被其他应用占用了'
  }
  return '无法打开摄像头和麦克风：' + (error?.message || '未知错误')
}

function videoCaptureConstraints(facingMode = 'user') {
  // Ask for 2K/60 everywhere, but keep these as ideals so cameras that cannot
  // provide them can still start at their best supported mode.
  const target = { width: 2560, height: 1440, frameRate: 60 }
  return {
    width: { ideal: target.width },
    height: { ideal: target.height },
    frameRate: { ideal: target.frameRate, max: target.frameRate },
    facingMode
  }
}

/**
 * 房间制 WebRTC mesh：
 * - 新人加入后，向房间里已有成员逐个发起 offer
 * - 已有成员收到 offer 后回 answer，与新人建立 P2P 连接
 * - 服务端只转发 offer / answer / ice，不接触媒体流
 */
export function useVideoCall() {
  // MediaStream 是浏览器原生对象，不能套 Vue 的响应式代理，
  // 否则 video.srcObject 赋值和原生方法调用都会出问题。
  // 本地流用 shallowRef，远端流在写入前 markRaw。
  const localStream = shallowRef(null)
  const remotes = ref([])
  const status = ref('idle')
  const errorMessage = ref('')
  const micEnabled = ref(true)
  const cameraEnabled = ref(true)
  const cameraFacingMode = ref('user')
  const cameraSwitching = ref(false)

  let socket = null
  let pingTimer = null
  let qualityTimer = null
  let adjustingQuality = false
  const peerConnections = new Map()
  const pendingCandidates = new Map()

  const statusText = computed(() => {
    switch (status.value) {
      case 'connecting': return '正在打开摄像头…'
      case 'waiting': return '等待对方加入…'
      case 'negotiating': return '正在建立连接…'
      case 'connected': return '通话中'
      case 'disconnected': return '连接已断开'
      case 'error': return '连接出错'
      case 'closed': return '已挂断'
      default: return '未连接'
    }
  })

  function setStatus(next) {
    status.value = next
  }

  function syncPeerStatus() {
    const peers = [...peerConnections.values()]
    const hasActiveMedia = peers.some(pc => {
      if (pc.connectionState === 'connected') return true
      return pc.getReceivers().some(({ track }) =>
        track && track.readyState === 'live' && !track.muted
      )
    })

    if (hasActiveMedia) {
      errorMessage.value = ''
      setStatus('connected')
    } else if (peers.length || remotes.value.length) {
      setStatus('negotiating')
    } else if (socket?.readyState === WebSocket.OPEN) {
      setStatus('waiting')
    }
  }

  function send(payload) {
    if (socket && socket.readyState === WebSocket.OPEN) {
      socket.send(JSON.stringify(payload))
    }
  }

  function upsertRemote(peerId, name) {
    const existing = remotes.value.find(remote => remote.id === peerId)
    if (existing) {
      if (name) existing.name = name
      return
    }
    remotes.value = [
      ...remotes.value,
      { id: peerId, name: name || '对方', stream: null }
    ]
  }

  function setRemoteStream(peerId, stream) {
    remotes.value = remotes.value.map(remote =>
      remote.id === peerId ? { ...remote, stream: markRaw(stream) } : remote
    )
  }

  function createPeer(peerId, name, initiator) {
    const existing = peerConnections.get(peerId)
    if (existing) return existing

    const pc = new RTCPeerConnection({ iceServers: ICE_SERVERS })
    peerConnections.set(peerId, pc)
    upsertRemote(peerId, name)

    const stream = localStream.value
    if (stream) {
      for (const track of stream.getTracks()) {
        const sender = pc.addTrack(track, stream)
        if (track.kind === 'video') {
          track.contentHint = 'motion'
          setVideoSenderQuality(sender, 20_000_000, 1, track.getSettings().frameRate || 60)
        }
      }
    }

    pc.onicecandidate = (event) => {
      if (event.candidate) {
        send({ type: 'ice', target: peerId, candidate: event.candidate })
      }
    }

    pc.ontrack = (event) => {
      // 收到远端轨道不代表媒体已经连通（此时可能还在打洞），
      // 真正的"通话中"以 connectionState === 'connected' 为准。
      const remoteStream = event.streams[0] || new MediaStream([event.track])
      setRemoteStream(peerId, remoteStream)
      event.track.addEventListener('unmute', syncPeerStatus, { once: true })
      syncPeerStatus()
    }

    pc.oniceconnectionstatechange = () => {
      if (pc.iceConnectionState === 'failed') {
        errorMessage.value =
          'P2P 媒体连接失败：两端可能不在同一网段（例如手机连热点、电脑连 WLAN），' +
          '需要两端都配置 TURN 中继（VITE_ICE_SERVERS），或让两台设备接入同一 Wi-Fi。'
      }
    }

    pc.onconnectionstatechange = () => {
      if (pc.connectionState === 'failed') {
        errorMessage.value =
          errorMessage.value ||
          'P2P 媒体连接失败：请检查两端网络（同一子网直连，或都配置 TURN 中继）。'
        closePeer(peerId)
        if (!remotes.value.length) {
          setStatus('error')
          return
        }
      } else if (pc.connectionState === 'closed') {
        closePeer(peerId)
      }
      syncPeerStatus()
    }

    if (initiator) {
      negotiate(pc, peerId)
    }

    return pc
  }

  async function negotiate(pc, peerId) {
    try {
      const offer = await pc.createOffer()
      await pc.setLocalDescription(offer)
      send({
        type: 'offer',
        target: peerId,
        sdp: { type: offer.type, sdp: offer.sdp }
      })
    } catch {
      errorMessage.value = '建立视频连接失败'
    }
  }

  async function handleOffer(message) {
    const pc = createPeer(message.from, message.fromName, false)
    try {
      await pc.setRemoteDescription(new RTCSessionDescription(message.sdp))
      await flushCandidates(message.from)
      const answer = await pc.createAnswer()
      await pc.setLocalDescription(answer)
      send({
        type: 'answer',
        target: message.from,
        sdp: { type: answer.type, sdp: answer.sdp }
      })
      syncPeerStatus()
    } catch {
      errorMessage.value = '无法接受对方的视频连接'
      closePeer(message.from)
    }
  }

  async function handleAnswer(message) {
    const pc = peerConnections.get(message.from)
    if (!pc) return
    try {
      await pc.setRemoteDescription(new RTCSessionDescription(message.sdp))
      await flushCandidates(message.from)
      syncPeerStatus()
    } catch {
      errorMessage.value = '建立视频连接失败'
    }
  }

  async function handleCandidate(message) {
    const candidate = new RTCIceCandidate(message.candidate)
    const pc = peerConnections.get(message.from)
    if (!pc || !pc.remoteDescription) {
      const list = pendingCandidates.get(message.from) || []
      list.push(candidate)
      pendingCandidates.set(message.from, list)
      return
    }
    try {
      await pc.addIceCandidate(candidate)
    } catch {
      // 连接已关闭时忽略
    }
  }

  async function flushCandidates(peerId) {
    const pc = peerConnections.get(peerId)
    const candidates = pendingCandidates.get(peerId) || []
    pendingCandidates.delete(peerId)
    if (!pc) return
    for (const candidate of candidates) {
      try {
        await pc.addIceCandidate(candidate)
      } catch {
        // 忽略过期 candidate
      }
    }
  }

  function closePeer(peerId) {
    const pc = peerConnections.get(peerId)
    if (pc) {
      pc.onicecandidate = null
      pc.ontrack = null
      pc.onconnectionstatechange = null
      try {
        pc.close()
      } catch {
        // ignore
      }
      peerConnections.delete(peerId)
    }
    pendingCandidates.delete(peerId)
    remotes.value = remotes.value.filter(remote => remote.id !== peerId)
  }

  async function handleMessage(message) {
    switch (message.type) {
      case 'joined': {
        const peers = message.peers || []
        // 新人主动向已有成员发起连接
        for (const peer of peers) {
          createPeer(peer.id, peer.name, true)
        }
        syncPeerStatus()
        break
      }
      case 'peer-joined':
        upsertRemote(message.peer.id, message.peer.name)
        syncPeerStatus()
        break
      case 'offer':
        await handleOffer(message)
        break
      case 'answer':
        await handleAnswer(message)
        break
      case 'ice':
        await handleCandidate(message)
        break
      case 'peer-left':
        closePeer(message.peerId)
        syncPeerStatus()
        break
      case 'error':
        errorMessage.value = message.message || '信令服务器返回错误'
        break
      default:
        break
    }
  }

  function startPing() {
    stopPing()
    pingTimer = window.setInterval(() => send({ type: 'ping' }), 25000)
  }

  async function setVideoSenderQuality(sender, maxBitrate, scale, frameRate = 30) {
    try {
      const parameters = sender.getParameters()
      if (!parameters.encodings?.length) return
      const encoding = parameters.encodings[0]
      const targetScale = Math.max(1, scale)
      if (encoding.maxBitrate === maxBitrate
          && Math.abs((encoding.scaleResolutionDownBy || 1) - targetScale) < 0.05
          && encoding.maxFramerate === frameRate) return
      encoding.maxBitrate = maxBitrate
      encoding.maxFramerate = frameRate
      encoding.scaleResolutionDownBy = targetScale
      await sender.setParameters(parameters)
    } catch {
      // Encoders that do not expose these controls still use WebRTC congestion control.
    }
  }

  function startQualityMonitor() {
    stopQualityMonitor()
    qualityTimer = window.setInterval(adjustVideoQuality, 3000)
  }

  function stopQualityMonitor() {
    if (qualityTimer) {
      window.clearInterval(qualityTimer)
      qualityTimer = null
    }
  }

  async function adjustVideoQuality() {
    if (adjustingQuality) return
    adjustingQuality = true
    try {
      for (const pc of peerConnections.values()) {
        const sender = pc.getSenders().find(item => item.track?.kind === 'video')
        if (!sender || pc.connectionState === 'closed') continue
        const stats = await pc.getStats()
        const transport = [...stats.values()].find(report =>
          report.type === 'transport' && report.selectedCandidatePairId
        )
        const pair = (transport && stats.get(transport.selectedCandidatePairId))
          || [...stats.values()].find(report =>
            report.type === 'candidate-pair' && report.state === 'succeeded' && report.nominated
          )
        const availableBitrate = pair?.availableOutgoingBitrate
        if (!Number.isFinite(availableBitrate) || availableBitrate <= 0) continue

        let scale = 1
        let networkFrameRate = 60
        if (availableBitrate < 450_000) {
          scale = 3
          networkFrameRate = 15
        } else if (availableBitrate < 800_000) {
          scale = 2.2
          networkFrameRate = 20
        } else if (availableBitrate < 1_400_000) {
          scale = 1.7
          networkFrameRate = 24
        } else if (availableBitrate < 2_400_000) {
          scale = 1.35
          networkFrameRate = 30
        } else if (availableBitrate < 4_500_000) {
          scale = 1.12
          networkFrameRate = 45
        }
        const maxBitrate = Math.max(350_000, Math.min(20_000_000, Math.floor(availableBitrate * 0.92)))
        const sourceFrameRate = sender.track?.getSettings?.().frameRate || 60
        await setVideoSenderQuality(sender, maxBitrate, scale, Math.min(networkFrameRate, sourceFrameRate, 60))
      }
    } catch {
      // A stats sample may disappear while a peer is disconnecting.
    } finally {
      adjustingQuality = false
    }
  }

  function stopPing() {
    if (pingTimer) {
      window.clearInterval(pingTimer)
      pingTimer = null
    }
  }

  function connect(room, name) {
    const token = localStorage.getItem('videoToken')
    if (!token) {
      errorMessage.value = '登录已失效，请重新登录'
      setStatus('error')
      return
    }

    socket = new WebSocket(signalingUrl(token))
    startQualityMonitor()

    socket.onopen = () => {
      setStatus('waiting')
      send({ type: 'join', room, name })
    }

    socket.onmessage = async (event) => {
      let message
      try {
        message = JSON.parse(event.data)
      } catch {
        return
      }
      await handleMessage(message)
    }

    socket.onerror = () => {
      if (status.value !== 'closed') {
        errorMessage.value = '无法连接信令服务器'
        setStatus('error')
      }
    }

    socket.onclose = () => {
      if (status.value !== 'closed' && status.value !== 'error') {
        setStatus('disconnected')
      }
      stopPing()
    }

    startPing()
  }

  async function start(room, name) {
    if (['connecting', 'waiting', 'negotiating', 'connected'].includes(status.value)) return
    errorMessage.value = ''
    setStatus('connecting')

    // 浏览器只在安全上下文（HTTPS 或 localhost/127.0.0.1）暴露 mediaDevices。
    // 通过局域网 IP 以 http:// 访问时 navigator.mediaDevices 为 undefined。
    if (!window.isSecureContext || !navigator.mediaDevices?.getUserMedia) {
      errorMessage.value =
        '当前地址不是安全上下文，浏览器禁止访问摄像头和麦克风。请使用 https:// 或 localhost 访问；局域网 IP 调试可参考 README 的 HTTPS 说明。'
      setStatus('error')
      return
    }

    try {
      const stream = await navigator.mediaDevices.getUserMedia({
        video: videoCaptureConstraints('user'),
        audio: audioConstraints()
      })
      stream.getVideoTracks().forEach(track => { track.contentHint = 'motion' })
      // 提示编码器按语音优化（Opus 会更积极地压低背景噪声）
      stream.getAudioTracks().forEach(track => {
        track.contentHint = 'speech'
      })
      if (import.meta.env.DEV) {
        // 用来确认浏览器实际启用了哪些音频处理（不同设备/驱动可能强制关闭某项）
        console.debug('[video-call] 音频实际参数', stream.getAudioTracks()[0]?.getSettings())
      }
      localStream.value = stream
      connect(room, name)
    } catch (error) {
      errorMessage.value = mediaErrorMessage(error)
      setStatus('error')
    }
  }

  function toggleMic() {
    micEnabled.value = !micEnabled.value
    localStream.value?.getAudioTracks().forEach(track => {
      track.enabled = micEnabled.value
    })
  }

  function toggleCamera() {
    cameraEnabled.value = !cameraEnabled.value
    localStream.value?.getVideoTracks().forEach(track => {
      track.enabled = cameraEnabled.value
    })
  }

  async function switchCamera() {
    const currentTrack = localStream.value?.getVideoTracks()[0]
    if (!currentTrack) throw new Error('摄像头还没有准备好')
    if (cameraSwitching.value) return

    const cameras = (await navigator.mediaDevices.enumerateDevices())
      .filter(device => device.kind === 'videoinput' && device.deviceId)
    if (cameras.length < 2) throw new Error('当前设备只检测到一个摄像头，无法切换')

    const currentDeviceId = currentTrack.getSettings().deviceId
    const currentIndex = cameras.findIndex(device => device.deviceId === currentDeviceId)
    const nextIndex = currentIndex >= 0 ? (currentIndex + 1) % cameras.length : 1
    const nextCamera = cameras[nextIndex]

    cameraSwitching.value = true
    const previousStream = localStream.value
    const audioTracks = previousStream.getAudioTracks()
    const previousFacingMode = cameraFacingMode.value
    const nextFacingMode = /back|rear|environment/i.test(nextCamera.label) ? 'environment' : 'user'
    let replacementStream = null
    let restored = false

    async function acquireCamera(deviceId) {
      const video = videoCaptureConstraints(previousFacingMode)
      delete video.facingMode
      return navigator.mediaDevices.getUserMedia({
        video: { ...video, deviceId: { exact: deviceId } },
        audio: false
      })
    }

    async function replaceVideoSenders(track) {
      const replacements = []
      for (const pc of peerConnections.values()) {
        const sender = pc.getSenders().find(item => item.track?.kind === 'video')
        if (sender) replacements.push(sender.replaceTrack(track))
      }
      await Promise.all(replacements)
    }

    // Many phones expose only one active camera at a time. Release the old
    // capture before opening the requested facing mode.
    currentTrack.stop()
    try {
      replacementStream = await acquireCamera(nextCamera.deviceId)
      const replacementTrack = replacementStream.getVideoTracks()[0]
      if (!replacementTrack) throw new Error('没有找到可切换的摄像头')

      replacementTrack.contentHint = 'motion'
      replacementTrack.enabled = cameraEnabled.value
      await replaceVideoSenders(replacementTrack)
      localStream.value = new MediaStream([...audioTracks, replacementTrack])
      cameraFacingMode.value = nextFacingMode
    } catch (error) {
      replacementStream?.getTracks().forEach(track => track.stop())
      try {
        const restoreStream = await acquireCamera(currentDeviceId)
        const restoreTrack = restoreStream.getVideoTracks()[0]
        if (!restoreTrack) throw new Error('原摄像头不可用')
        restoreTrack.enabled = cameraEnabled.value
        await replaceVideoSenders(restoreTrack)
        localStream.value = new MediaStream([...audioTracks, restoreTrack])
        cameraFacingMode.value = previousFacingMode
        restored = true
      } catch {
        await replaceVideoSenders(null).catch(() => {})
        localStream.value = new MediaStream(audioTracks)
        cameraEnabled.value = false
      }
      throw new Error(restored
        ? '切换失败，已恢复原摄像头。请确认另一颗摄像头可用后重试。'
        : '切换失败，原摄像头也无法恢复。请重新开启摄像头或重进房间。')
    } finally {
      cameraSwitching.value = false
    }
  }

  function hangUp() {
    if (status.value === 'closed' || status.value === 'idle') return

    if (socket?.readyState === WebSocket.OPEN) {
      send({ type: 'leave' })
    }
    stopPing()
    stopQualityMonitor()

    if (socket) {
      socket.onopen = null
      socket.onmessage = null
      socket.onerror = null
      socket.onclose = null
      socket.close()
      socket = null
    }

    for (const peerId of [...peerConnections.keys()]) {
      closePeer(peerId)
    }
    pendingCandidates.clear()

    localStream.value?.getTracks().forEach(track => track.stop())
    localStream.value = null
    remotes.value = []
    setStatus('closed')
  }

  return {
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
  }
}
