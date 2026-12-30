<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { Banknote, ChevronLeft, ChevronRight, House, Plus, Popcorn, ReceiptText, ShoppingBasket, TrainFront, Utensils } from '@lucide/vue'
import { api, changeMonth, list, monthLabel, shortDate, today, yen,
  type Account, type Category, type History, type Row, type Share, type Summary } from './api'
import { errorText, label, tr } from './language'
import Assistant from './Assistant.vue'
import EntryDialog from './EntryDialog.vue'

defineProps<{ demo: boolean; aiConfigured: boolean }>()
const month = ref(today().slice(0, 7))
const accounts = ref<Account[]>([])
const categories = ref<Category[]>([])
const summary = ref<Summary>({balance: 0, totalIncome: 0, totalExpense: 0})
const expenses = ref<Share[]>([])
const history = ref<History>({records: [], total: 0})
const page = ref(1)
const pageSize = 4
const error = ref('')
const loading = ref(true)
const tab = ref<'history' | 'chat'>('chat')
const editor = ref<Row | 'new' | null>(null)
const canWrite = computed(() => accounts.value.length && categories.value.length && !loading.value && !error.value)
const colors = ['#93f1d6', '#ffdd89', '#b9c7ff']
const chart = computed(() => {
  const rows = expenses.value.slice(0, 3)
  if (expenses.value.length > 3) {
    rows[2] = {categoryName: tr('ほか', '其余'), totalAmount: expenses.value.slice(2).reduce((s, x) => s + x.totalAmount, 0)}
  }
  let end = 0
  return rows.map((row, index) => {
    const start = end
    end += row.totalAmount / summary.value.totalExpense * 100
    const percent = Math.round(end) - Math.round(start)
    return { name: label(row.categoryName), color: colors[index], percent,
      stop: colors[index] + ' ' + start + '% ' + end + '%', amount: yen(row.totalAmount) }
  })
})
function symbol(row: Row) {
  if (row.type === 'INCOME') return {icon: Banknote, tone: 'green'}
  if (row.categoryName === '交通費') return {icon: TrainFront, tone: 'cyan'}
  if (row.categoryName === '家賃') return {icon: House, tone: 'blue'}
  if (row.categoryName === '娯楽') return {icon: Popcorn, tone: 'pink'}
  if (row.categoryName === '日用品' || /スーパー|超市|买菜/.test(row.description)) return {icon: ShoppingBasket, tone: 'gold'}
  if (row.categoryName === '食費') return {icon: Utensils, tone: 'pink'}
  return {icon: ReceiptText, tone: 'blue'}
}

let sequence = 0
async function load(next = month.value, nextPage = 1) {
  const requestId = ++sequence
  loading.value = true
  error.value = ''
  const [year, num] = next.split('-').map(Number)
  const lastDay = new Date(Date.UTC(year, num, 0)).getUTCDate()
  const params = '?year=' + year + '&month=' + num
  const filter = '?startDate=' + next + '-01&endDate=' + next + '-' + lastDay
    + '&pageNum=' + nextPage + '&pageSize=' + pageSize
  try {
    const [totals, breakdown, rows, wallets, types] = await Promise.all([
      api<Summary>('ledger/statistics/monthly-summary' + params),
      api<Share[]>('ledger/statistics/category-expenses' + params),
      api<History>('ledger/transactions/list' + filter),
      list<Account>('accounts'), list<Category>('categories'),
    ])
    if (requestId !== sequence) return
    if (wallets.some(item => item.currency !== 'JPY')) {
      error.value = tr('この画面では日本円の口座のみ表示できます。','当前页面只支持日元账本。')
      return
    }
    month.value = next
    page.value = nextPage
    summary.value = totals
    expenses.value = breakdown
    history.value = rows
    accounts.value = wallets
    categories.value = types
  } catch (cause) {
    if (requestId === sequence) error.value = errorText(cause)
  } finally {
    if (requestId === sequence) loading.value = false
  }
}

async function setup() {
  try {
    loading.value = true
    await api('ledger/setup', {})
    await load()
  } catch (cause) {
    error.value = errorText(cause)
    loading.value = false
  }
}
function refresh(date?: string) {
  editor.value = null
  void load(date?.slice(0, 7))
}
onMounted(() => load())
</script>

<template>
  <main class="ledger">
    <div class="toolbar">
      <h1>{{ tr('家計簿','记账本') }}</h1>
      <div class="month">
        <button class="icon" :aria-label="tr('前の月','上个月')" :disabled="loading || month <= '1900-01'" @click="load(changeMonth(month, -1))"><ChevronLeft /></button>
        <span aria-live="polite">{{ monthLabel(month) }}</span>
        <button class="icon" :aria-label="tr('次の月','下个月')" :disabled="loading || month >= '2100-12'" @click="load(changeMonth(month, 1))"><ChevronRight /></button>
      </div>
      <button class="main-action add" :disabled="!canWrite" @click="editor = 'new'"><Plus aria-hidden="true" />{{ tr('手入力','手动记账') }}</button>
    </div>

    <div v-if="error" role="alert" class="card notice">
      {{ error }} <button class="link" @click="load()">{{ tr('再読み込み','重新加载') }}</button>
    </div>
    <div v-else-if="!loading && !accounts.length && !categories.length" class="card notice">
      <p>{{ tr('最初に口座とカテゴリを用意しましょう。','先为这本账创建账户和分类。') }}</p>
      <button class="main-action" @click="setup">{{ tr('初期設定を作成','创建默认账户和分类') }}</button>
    </div>
    <div v-else class="columns">
      <section class="summary" :aria-busy="loading" data-testid="summary">
        <div class="totals">
          <h2>{{ month === today().slice(0,7) ? tr('今月の収支','本月结余') : tr('月間収支', '当月结余') }}</h2>
          <div class="balance" :class="{large: yen(summary.balance).length > 10}">{{ loading && !accounts.length ? '—' : yen(summary.balance) }}</div>
          <div class="split">
            <div>{{ tr('収入','收入') }} <b>{{ yen(summary.totalIncome) }}</b></div>
            <div>支出 <b>{{ yen(summary.totalExpense) }}</b></div>
          </div>
        </div>
        <div v-if="chart.length" class="chart" :aria-label="tr('支出内訳','支出占比')">
          <div class="ring" aria-hidden="true" :style="{background: 'conic-gradient(' + chart.map(x => x.stop).join(', ') + ')'}">
            <span>{{ chart[0].percent }}%</span>
          </div>
          <ul>
            <li v-for="(item,i) of chart" :key="i" :title="item.name + ' ' + item.amount">
              <i :style="{backgroundColor:item.color}"></i><span>{{ item.name }}</span><b>{{ item.percent }}%</b>
            </li>
          </ul>
        </div>
        <div v-else-if="!loading" class="no-share">{{ tr('支出の記録はありません','暂无支出记录') }}</div>
      </section>

      <div class="tabs">
        <button :aria-pressed="tab === 'chat'" @click="tab = 'chat'">{{ tr('アシスタント','记账助手') }}</button>
        <button :aria-pressed="tab === 'history'" @click="tab = 'history'">{{ tr('取引履歴','收支明细') }}</button>
      </div>
      <section class="history card" :class="{hideSmall:tab !== 'history'}" :aria-busy="loading">
        <div class="panel-head">
          <h2>{{ tr('取引履歴','收支明细') }}</h2>
          <div class="pagination">
            <span>{{ history.total }}{{ tr('件','笔') }}</span>
            <template v-if="history.total > pageSize">
              <button class="icon" :aria-label="tr('前のページ','上一页')" :disabled="page <= 1 || loading" @click="load(month, page - 1)"><ChevronLeft /></button>
              <span>{{ page }} / {{ Math.ceil(history.total / pageSize) }}</span>
              <button class="icon" :aria-label="tr('次のページ','下一页')" :disabled="page * pageSize >= history.total || loading" @click="load(month, page + 1)"><ChevronRight /></button>
            </template>
          </div>
        </div>
        <div v-if="!history.records.length" class="empty">
          <ReceiptText :size="34" />
          <p>{{ loading ? tr('読み込み中…','加载中…') : tr('この月の記録はありません','这个月还没有记录') }}</p>
        </div>
        <button v-for="row of history.records" :key="row.id" class="row" :disabled="loading" @click="editor=row">
          <span class="category-icon" :class="symbol(row).tone"><component :is="symbol(row).icon" aria-hidden="true"/></span>
          <time :datetime="row.transactionDate">{{ shortDate(row.transactionDate) }}</time>
          <span class="subject">
            <strong>{{ label(row.description || row.categoryName) }}</strong>
            <small>{{ label(row.accountName) }}</small>
          </span>
          <span class="tag">{{ label(row.categoryName) }}</span>
          <b class="amount">{{ row.type === 'INCOME' ? '+' : '−' }}{{ yen(row.amount) }}</b>
        </button>
      </section>

      <Assistant :month="month" :ai-configured="aiConfigured" :demo="demo" :class="{hideSmall:tab !== 'chat'}" @saved="refresh"/>
    </div>
    <EntryDialog v-if="editor" :entry="editor" :accounts="accounts" :categories="categories" :month="month"
      @saved="refresh" @close="editor=null"/>
  </main>
</template>
