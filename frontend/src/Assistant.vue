<script setup lang="ts">
import { computed, nextTick, ref, watch } from 'vue'
import { ArrowUpRight, Check, LoaderCircle, Mic, Pencil, Send, Sparkle, Square } from '@lucide/vue'
import { api, ApiError, demoLink, yen, type AgentReply } from './api'
import { direction, errorText, label, tr, zh } from './language'
import { useSpeech } from './speech'

const props = defineProps<{ month: string; demo: boolean; aiConfigured: boolean }>()
const emit = defineEmits<{ saved: [date: string] }>()
const text = ref('')
const input = ref<HTMLInputElement>()
const question = ref('')
const result = ref<AgentReply | null>(null)
const pending = computed(() => result.value?.draft)
const notice = ref('')
const error = ref('')
const thinking = ref(false)
const deciding = ref(false)
const useAi = ref(props.demo && props.aiConfigured)
const requestedAi = ref(false)
watch(() => props.aiConfigured, enabled => useAi.value = props.demo && enabled)
const examples = computed(() => [
  tr('今日のランチ、850円', '今天午餐 850 日元'),
  tr('今月の収支を教えて', '本月收支怎么样？'),
  tr('今月の予算はあといくら？', '本月预算还剩多少？'),
  tr('支出の内訳を見せて', '看看分类支出'),
])
const { listening, voiceError, toggle } = useSpeech(value => {
  text.value = value
  input.value?.focus()
})
async function ask(message: string) {
  if (thinking.value || deciding.value || pending.value || listening.value || !message.trim()) return
  const request = message.trim()
  question.value = request
  requestedAi.value = useAi.value
  result.value = null
  notice.value = error.value = voiceError.value = text.value = ''
  thinking.value = true
  try {
    result.value = await api<AgentReply>('agent/chat', {
      message: request, month: props.month, locale: zh.value ? 'zh' : 'ja', useAi: requestedAi.value,
    })
  } catch (cause) {
    error.value = errorText(cause)
    text.value = request
  } finally {
    thinking.value = false
  }
}
async function decide(action: 'confirm' | 'cancel' | 'edit') {
  const draft = pending.value
  if (!draft || deciding.value) return
  deciding.value = true
  error.value = ''
  try {
    await api(action === 'confirm' ? 'agent/confirm' : 'agent/cancel', {draftId: draft.id})
    if (action === 'confirm') {
      notice.value = tr('記録しました。', '已入账。') + ' ' + label(draft.description) + '  ' + yen(draft.amount)
      emit('saved', draft.transactionDate)
    } else if (action === 'edit') {
      text.value = question.value
      question.value = ''
    } else {
      notice.value = tr('キャンセルしました。記録はありません。','已取消，没有新增流水。')
    }
    result.value = null
    await nextTick()
    if (action === 'edit') input.value?.focus()
  } catch (cause) {
    if (cause instanceof ApiError && [404, 409].includes(cause.status)) {
      result.value = null
      error.value = tr('この下書きは無効です。履歴をご確認ください。','草稿已失效或已处理，请检查流水。')
      emit('saved', draft.transactionDate)
    } else {
      error.value = errorText(cause)
    }
  } finally {
    deciding.value = false
  }
}
function clear() {
  result.value = null
  question.value = notice.value = error.value = voiceError.value = ''
}
watch(() => props.month, () => {
  if (!pending.value && !thinking.value && !notice.value) clear()
})
function localizedReport(message: string) {
  if (!zh.value) return message
  return message.replace(/銀行|現金|食費|交通費|家賃|娯楽|その他|給与|臨時収入/g, label)
}
</script>

<template>
  <section class="assistant card">
    <div class="panel-head">
      <h2><Sparkle aria-hidden="true" />{{ tr('家計簿アシスタント','记账助手') }}</h2>
      <button v-if="aiConfigured" type="button" role="switch" class="ai" :aria-checked="useAi"
        :aria-label="tr('Azure AI を使う','使用 Azure AI')" :disabled="thinking || deciding || !!pending"
        @click="useAi = !useAi">AI <i></i></button>
    </div>
    <div class="chat-body">
      <div v-if="!question" class="welcome">
        <div v-if="demoLink" class="bubble">{{ tr('2時間使えるサンプル家計簿です。下の例を選んでお試しください。','这是可体验 2 小时的示例账本。点击下方示例试试看。') }}</div>
        <div v-else class="bubble">{{ tr('何を記録しましょうか？','今天想记点什么？') }}</div>
        <button v-for="example in examples" :key="example" class="example" :disabled="listening" @click="ask(example)">
          {{ example }}<ArrowUpRight :size="18" aria-hidden="true" />
        </button>
      </div>
      <div v-else class="messages" aria-live="polite">
        <div class="my-question">
          <button v-if="pending" class="icon" :aria-label="tr('入力を修正','修改原句')" :disabled="deciding" @click="decide('edit')"><Pencil :size="17"/></button>
          <div class="bubble mine">{{ question }}</div>
        </div>
        <div v-if="thinking" class="bubble waiting"><LoaderCircle class="spin" :size="18" />{{ tr('確認しています…','处理中…') }}</div>
        <template v-if="result">
          <div class="bubble">{{ pending ? tr('この内容で記録しますか？','按以下内容记账吗？') : localizedReport(result.message) }}</div>
          <details class="explain">
            <summary>
              <span class="source">{{ result.source === 'azure' ? 'Azure AI' : tr('ローカルルール','本地规则') }}</span>
              · {{ tr('処理の詳細','查看处理过程') }}
            </summary>
            <div>
              <code>{{ result.tool }}</code>
              <p v-if="requestedAi && result.source === 'rules'">
                {{ tr('AI を利用できなかったため、Java のルールを使いました。','本次 AI 不可用，已改用 Java 规则。') }}
              </p>
              <p v-if="pending">{{ tr('Java が入力金額と本人の口座を照合。未記録の下書きです。10分以内に確認してください。','Java 已核对原句中的金额和本人账户。这是草稿，尚未入账，请在 10 分钟内确认。') }}</p>
              <p v-else-if="result.kind === 'report'">{{ tr('Java が本人の明細から集計しました。記録の変更はありません。','Java 根据你账本里的数据计算了结果，没有增删或修改流水。') }}</p>
              <p v-else>{{ tr('記録の変更はありません。入力内容をご確認ください。','未修改账本，请确认输入内容。') }}</p>
            </div>
          </details>
          <template v-if="pending">
            <dl class="draft" data-testid="draft">
              <div><dt>{{ direction(pending.type) }}</dt><dd>{{ yen(pending.amount) }}</dd></div>
              <div><dt>{{ tr('内容','备注') }}</dt><dd>{{ label(pending.description) }}</dd></div>
              <div><dt>{{ tr('カテゴリ','分类') }}</dt><dd>{{ label(pending.categoryName) }}</dd></div>
              <div><dt>{{ tr('口座','账户') }}</dt><dd>{{ label(pending.accountName) }}</dd></div>
              <div><dt>{{ tr('日付','日期') }}</dt><dd>{{ pending.transactionDate.replaceAll('-', '/') }}</dd></div>
            </dl>
            <div class="decisions">
              <button class="main-action" :disabled="deciding" @click="decide('confirm')">{{ tr('記録する','确认入账') }}</button>
              <button class="secondary" :disabled="deciding" @click="decide('cancel')">{{ tr('キャンセル','取消') }}</button>
            </div>
          </template>
        </template>
        <div v-if="notice" class="bubble receipt"><Check :size="19"/>{{ notice }}</div>
        <button v-if="!pending && !thinking" class="link reset" @click="clear">{{ tr('入力例を見る','查看示例') }}</button>
      </div>
      <div v-if="error || voiceError" role="alert" class="error">{{ error || voiceError }}</div>
      <div class="composer">
        <form class="send" @submit.prevent="ask(text)">
          <input ref="input" v-model="text" maxlength="180" :disabled="!!pending || thinking || listening"
            :aria-label="tr('メッセージ','消息')" autocomplete="off"
            :placeholder="listening ? tr('お話しください…','请讲话…') : pending ? tr('下書きを確認してください','请先确认或取消草稿') : tr('記帳や質問をどうぞ','输入收支或查询账本')" />
          <button type="button" class="icon" :class="{listening}" :disabled="!!pending || thinking" :title="tr('ブラウザの音声入力','浏览器语音输入')"
            :aria-label="listening ? tr('音声入力を中止','停止语音') : tr('音声入力','语音输入')" @click="toggle">
            <Square v-if="listening" :size="17"/><Mic v-else />
          </button>
          <button class="main-action" :disabled="!text.trim() || !!pending || thinking || listening" :aria-label="tr('送信','发送')"><Send /></button>
        </form>
        <p class="privacy" v-if="aiConfigured && useAi">{{ tr('入力文を Azure AI に送ります。サンプルでお試しください。','输入会发给 Azure AI，请使用示例数据。') }}</p>
        <p class="privacy" v-else>{{ tr('ルールで処理します。音声入力はブラウザの機能です。','使用本地规则，语音识别由浏览器提供。') }}</p>
      </div>
    </div>
  </section>
</template>
