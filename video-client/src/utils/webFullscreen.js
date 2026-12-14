import { Capacitor } from '@capacitor/core'

/** Request browser fullscreen while a trusted user gesture is still active. */
export function requestWebFullscreen() {
  if (Capacitor.isNativePlatform() || document.fullscreenElement) return
  const root = document.documentElement
  if (!document.fullscreenEnabled || typeof root.requestFullscreen !== 'function') return

  try {
    const result = root.requestFullscreen({ navigationUI: 'hide' })
    result?.catch(() => {})
  } catch {
    try {
      root.requestFullscreen().catch(() => {})
    } catch {
      // Browser blocks fullscreen unless this is called from a user gesture.
    }
  }
}
