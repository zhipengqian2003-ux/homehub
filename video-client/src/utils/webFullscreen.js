import { Capacitor } from '@capacitor/core'

/** Lock a mobile browser to landscape while a call is open. */
export function lockWebLandscape() {
  if (Capacitor.isNativePlatform()) return
  if (!window.matchMedia?.('(pointer: coarse)').matches) return
  const orientation = window.screen?.orientation
  if (typeof orientation?.lock !== 'function') return
  orientation.lock('landscape').catch(() => {
    // Orientation locking is optional and is only supported in some browsers
    // while fullscreen is active. The responsive layout remains the fallback.
  })
}

export function unlockWebOrientation() {
  if (Capacitor.isNativePlatform()) return
  if (!window.matchMedia?.('(pointer: coarse)').matches) return
  try {
    window.screen?.orientation?.unlock?.()
  } catch {
    // Ignore browsers that do not implement orientation unlock.
  }
}

/** Request browser fullscreen while a trusted user gesture is still active. */
export function requestWebFullscreen() {
  if (Capacitor.isNativePlatform() || document.fullscreenElement) return
  const root = document.documentElement
  if (!document.fullscreenEnabled || typeof root.requestFullscreen !== 'function') return

  try {
    const result = root.requestFullscreen({ navigationUI: 'hide' })
    result?.then(lockWebLandscape).catch(() => {})
  } catch {
    try {
      root.requestFullscreen().then(lockWebLandscape).catch(() => {})
    } catch {
      // Browser blocks fullscreen unless this is called from a user gesture.
    }
  }
}
