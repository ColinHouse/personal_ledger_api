<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ChevronDown, Trash2, X } from '@lucide/vue'
import { api, today, yen, type Account, type Category, type Direction, type Row } from './api'
import { direction, errorText, label, tr } from './language'

const props = defineProps<{accounts: Account[]; categories: Category[]; entry: Row | 'new'; month: string}>()
const emit = defineEmits<{saved: [date?: string]; close: []}>()
const modal = ref<HTMLDialogElement>()
const deleting = ref(false)
const busy = ref(false)
const error = ref('')
const row = props.entry !== 'new' ? props.entry : null
const initialDate = props.month === today().slice(0, 7) ? today() : props.month + '-01'
const types: Direction[] = ['EXPENSE', 'INCOME']
const data = reactive({
  type: row?.type || 'EXPENSE' as Direction,
  accountId: row?.accountId ?? props.accounts[0]?.id,
  categoryId: row?.categoryId ?? props.categories.find(c => c.type === 'EXPENSE')?.id,
  transactionDate: row?.transactionDate ?? initialDate,
  description: row?.description ?? '',
  amount: row?.amount.toString() ?? '',
})
const choices = computed(() => props.categories.filter(c => c.type === data.type))
function selectType(type: Direction) {
  if (type === data.type) return
  data.type = type
  data.categoryId = choices.value[0]?.id
  if (!row) {
    data.accountId = (props.accounts.find(a => a.type === (type === 'INCOME' ? 'BANK' : 'CASH')) || props.accounts[0]).id
  }
}
async function save() {
  if (busy.value) return
  busy.value = true
  error.value = ''
  try {
    const base = 'ledger/transactions/'
    if (row && deleting.value) {
      await api(base + 'delete/' + row.id, {})
      emit('saved')
    } else {
      await api(base + (row ? 'update/' + row.id : 'add'), { ...data, amount: Number(data.amount) })
      emit('saved', data.transactionDate)
    }
  } catch (cause) {
    error.value = errorText(cause)
  } finally {
    busy.value = false
  }
}
onMounted(() => modal.value?.showModal())
</script>

<template>
  <dialog ref="modal" aria-labelledby="edit-title" @cancel.prevent="!busy && emit('close')">
    <form @submit.prevent="save">
      <header>
        <h2 id="edit-title">{{ deleting ? tr('記録を削除しますか？','确认删除这笔记录？') : row ? tr('記録を編集','编辑记录') : tr('手入力','手动记账') }}</h2>
        <button type="button" class="icon" :disabled="busy" :aria-label="tr('閉じる','关闭')" @click="emit('close')"><X /></button>
      </header>
      <fieldset :disabled="busy">
        <p v-if="row && deleting">{{ row.transactionDate }}　{{ row.description }}　{{ yen(row.amount) }}</p>
        <template v-else>
          <div class="toggle">
            <button v-for="type of types" :key="type" type="button" :aria-pressed="data.type === type" @click="selectType(type)">{{ direction(type) }}</button>
          </div>
          <label>{{ tr('金額（円）','金额（日元）') }}
            <input v-model="data.amount" name="amount" type="number" step="1" min="1" max="999999999" inputmode="numeric" required autofocus />
          </label>
          <label>{{ tr('内容','备注') }}
            <input v-model="data.description" name="description" maxlength="120" :placeholder="tr('例）駅前でランチ','例如，车站附近的午饭')" />
          </label>
          <div class="pair">
            <label>{{ tr('カテゴリ','分类') }}
              <span class="select-control">
                <select v-model="data.categoryId" name="category" required>
                  <option v-for="c of choices" :key="c.id" :value="c.id">{{ label(c.name) }}</option>
                </select>
                <ChevronDown aria-hidden="true" />
              </span>
            </label>
            <label>{{ tr('口座','账户') }}
              <span class="select-control">
                <select v-model="data.accountId" name="account" required>
                  <option v-for="a of accounts" :key="a.id" :value="a.id">{{ label(a.name) }}</option>
                </select>
                <ChevronDown aria-hidden="true" />
              </span>
            </label>
          </div>
          <label>{{ tr('日付','日期') }}
            <span class="date-control">
              <input v-model="data.transactionDate" name="date" type="date" min="1900-01-01" max="2100-12-31" required />
            </span>
          </label>
        </template>
        <div v-if="error" class="error" role="alert">{{ error }}</div>
        <div class="actions">
          <button v-if="row && !deleting" class="icon trash" type="button" :aria-label="tr('削除','删除')" @click="deleting = true"><Trash2 /></button>
          <button type="button" class="secondary" @click="deleting ? deleting = false : emit('close')">{{ tr('キャンセル','取消') }}</button>
          <button class="main-action" :class="{danger:deleting}">{{ deleting ? tr('削除する','确认删除') : row ? tr('保存する','保存') : tr('記録する','记账') }}</button>
        </div>
      </fieldset>
    </form>
  </dialog>
</template>
