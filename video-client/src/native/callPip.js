import { Capacitor, registerPlugin } from '@capacitor/core'

const CallPip = registerPlugin('CallPip')

export async function setCallPipEnabled(enabled) {
  if (Capacitor.getPlatform() !== 'android') return
  try {
    await CallPip.setEnabled({ enabled })
  } catch {
    // The web client has no native PiP host; regular browser behavior is unchanged.
  }
}
