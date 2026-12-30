<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import { BookOpen, Globe, LogOut } from '@lucide/vue'
import { api, demoLink, remember, session, type Session } from './api'
import { tr, zh } from './language'
import Login from './Login.vue'
import Ledger from './Ledger.vue'

const user = ref(session())
const openSample = ref(demoLink && !user.value)
const expired = ref(false)
const aiConfigured = ref(false)

function login(next: Session) {
  remember(next)
  user.value = next
  expired.value = false
}
function logout(timedOut = false) {
  openSample.value = false
  remember(null)
  user.value = null
  expired.value = timedOut
}
const onExpiry = () => logout(true)

onMounted(async () => {
  window.addEventListener('hibicho:expired', onExpiry)
  try {
    aiConfigured.value = (await api<{aiConfigured: boolean}>('health')).aiConfigured
  } catch {
    aiConfigured.value = false
  }
})
onUnmounted(() => window.removeEventListener('hibicho:expired', onExpiry))
</script>

<template>
  <header class="topbar">
    <div class="bar-inner">
      <div class="brand"><BookOpen :stroke-width="2.4" aria-hidden="true" />日々帳</div>
      <div class="user">
        <button class="lang" @click="zh = !zh" :lang="zh ? 'ja' : 'zh-CN'">
          <Globe aria-hidden="true" />{{ zh ? '日本語' : '中文' }}
        </button>
        <template v-if="user">
          <i class="divider"></i>
          <span class="avatar" aria-hidden="true">{{ Array.from(user.name)[0]?.toUpperCase() }}</span>
          <span class="username">{{ user.name }}</span>
          <button class="icon" :aria-label="tr('ログアウト','退出登录')" :title="tr('ログアウト','退出登录')" @click="logout()"><LogOut /></button>
        </template>
      </div>
    </div>
  </header>
  <Ledger v-if="user" :demo="user.demo" :ai-configured="aiConfigured" />
  <Login v-else :expired="expired" :open-sample="openSample" @login="login" />
</template>
