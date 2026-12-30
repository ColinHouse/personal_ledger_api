<script setup lang="ts">
import { computed, ref } from 'vue'
import { api, ApiError, type Session } from './api'
import { errorText, tr } from './language'

defineProps<{ expired: boolean }>()
const emit = defineEmits<{login: [user: Session]}>()
const username = ref('')
const password = ref('')
const registered = ref(false)
const busy = ref<'demo' | 'account' | null>(null)
const error = ref('')
const title = computed(() => registered.value ? tr('新規登録', '注册账号') : tr('ログイン', '登录'))

function changeMode() {
  registered.value = !registered.value
  password.value = ''
  error.value = ''
}
async function enter(demo = false) {
  if (busy.value) return
  error.value = ''
  busy.value = demo ? 'demo' : 'account'
  try {
    const credentials = { username: username.value.trim(), password: password.value }
    if (!demo && registered.value) {
      if (new TextEncoder().encode(password.value).length > 72) {
        error.value = tr('パスワードは72バイト以内にしてください。', '密码最多 72 个字节。')
        return
      }
      await api('auth/register', { ...credentials, initializeLedger: true })
      registered.value = false
    }
    const { token } = await api<{token: string}>(demo ? 'auth/demo' : 'auth/login', demo ? {} : credentials)
    emit('login', { token, name: demo ? 'demo' : credentials.username, demo })
  } catch (cause) {
    error.value = cause instanceof ApiError && cause.status === 409
      ? tr('このユーザー名は使用済みです。', '此用户名已被使用。') : errorText(cause)
  } finally {
    busy.value = null
  }
}
</script>

<template>
  <main class="entry-screen">
    <form class="card login" @submit.prevent="enter()">
      <h1>{{ title }}</h1>
      <p v-if="expired" class="hint">{{ tr('有効期限が切れました。再度ログインしてください。', '登录已过期，请重新登录。') }}</p>
      <label>{{ tr('ユーザー名','用户名') }}
        <input v-model="username" name="username" autocomplete="username" required maxlength="64" autocapitalize="off" />
      </label>
      <label>{{ tr('パスワード','密码') }}
        <input v-model="password" type="password" name="password" :autocomplete="registered ? 'new-password' : 'current-password'"
               required :minlength="registered ? 8 : 1" maxlength="64" />
      </label>
      <p v-if="registered" class="hint">{{ tr('8文字以上。テスト用の名前とパスワードを使ってください。','密码至少 8 位。请使用专门的测试账号和密码。') }}</p>
      <p v-if="error" role="alert" class="error">{{ error }}</p>
      <button class="main-action" :disabled="!!busy">{{ busy === 'account' ? tr('処理中…', '请稍候…') : title }}</button>
      <template v-if="!registered">
        <button type="button" class="secondary" :disabled="!!busy" @click="enter(true)">
          {{ busy === 'demo' ? tr('準備中…','准备中…') : tr('デモを試す','体验演示') }}
        </button>
        <p class="hint">{{ tr('自分専用のサンプルで2時間お試しいただけます','使用独立的示例账本，体验 2 小时') }}</p>
      </template>
      <button type="button" class="link" :disabled="!!busy" @click="changeMode">
        {{ registered ? tr('ログインに戻る','返回登录') : tr('新規登録','注册账号') }}
      </button>
    </form>
  </main>
</template>
