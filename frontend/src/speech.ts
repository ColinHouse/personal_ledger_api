import { onBeforeUnmount, ref } from 'vue'
import { tr, zh } from './language'

interface Recognizer {
  lang: string
  continuous: boolean
  interimResults: boolean
  start(): void
  abort(): void
  onresult(event: {results: ArrayLike<ArrayLike<{transcript: string}>>}): void
  onerror(event: {error: string}): void
  onend(): void
}
type Constructor = new () => Recognizer
const browser = window as Window & {SpeechRecognition?: Constructor; webkitSpeechRecognition?: Constructor}

export function useSpeech(receive: (message: string) => void) {
  const listening = ref(false)
  const voiceError = ref('')
  let current: Recognizer | undefined
  function stop() {
    const active = current
    current = undefined
    listening.value = false
    active?.abort()
  }
  function toggle() {
    voiceError.value = ''
    if (listening.value) return stop()
    const Recognition = browser.SpeechRecognition || browser.webkitSpeechRecognition
    if (!Recognition) {
      voiceError.value = tr('このブラウザでは音声入力が利用できません。文字で入力してください。','此浏览器不支持语音识别，请改用文字。')
      return
    }
    try {
      const mic = new Recognition()
      current = mic
      mic.lang = zh.value ? 'zh-CN' : 'ja-JP'
      mic.continuous = false
      mic.interimResults = false
      mic.onresult = event => {
        if (mic === current) receive(event.results[0][0].transcript.slice(0, 180))
      }
      mic.onerror = event => {
        if (mic !== current) return
        voiceError.value = event.error === 'not-allowed'
          ? tr('マイクのアクセスが許可されていません。','未获得麦克风权限，请用文字输入。')
          : tr('音声を認識できませんでした。もう一度お試しください。','未能识别语音，请重试。')
        stop()
      }
      mic.onend = () => {
        if (mic === current) {
          current = undefined
          listening.value = false
        }
      }
      listening.value = true
      mic.start()
    } catch {
      stop()
      voiceError.value = tr('音声入力を開始できませんでした。','无法启动语音输入。')
    }
  }
  onBeforeUnmount(stop)
  return { listening, voiceError, toggle }
}
