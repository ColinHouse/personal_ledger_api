import { ref, watchEffect } from 'vue'
import { ApiError } from './api'

function prefersChinese() {
  try { return localStorage.getItem('hibicho.lang') === 'zh' }
  catch { return false }
}
export const zh = ref(prefersChinese())
export const tr = (ja: string, cn: string) => zh.value ? cn : ja

const words: Record<string, string> = {
  '現金': '现金', '銀行': '银行', '食費': '餐饮', '交通費': '交通', '日用品': '日用品',
  '家賃': '房租', '娯楽': '娱乐', 'その他': '其他', '給与': '工资', '臨時収入': '额外收入',
  '給与振込': '工资到账', '通勤定期': '通勤月票', 'スーパー': '超市', 'ランチ': '午餐',
}
export function label(value: string) {
  return zh.value ? words[value] || value : value
}
export function direction(value: string) {
  return value === 'INCOME' ? tr('収入', '收入') : '支出'
}
export function errorText(error: unknown) {
  if (error instanceof ApiError) {
    if (error.status === 429) return tr('アクセスが集中しています。1分後にお試しください。', '请求较多，请 1 分钟后重试。')
    if (error.status === 400) return tr('入力内容をご確認ください。', '请检查输入内容。')
    if (error.status === 401) return tr('ユーザー名かパスワードが違います。', '用户名或密码错误。')
    if (error.status === 409) return tr('データが変更されました。再読み込みしてください。', '数据已更改，请刷新。')
  }
  return tr('通信できませんでした。記録の有無を履歴でご確認ください。', '连接失败，请先查流水确认是否已入账。')
}
watchEffect(() => {
  const language = zh.value ? 'zh' : 'ja'
  try { localStorage.setItem('hibicho.lang', language) }
  catch { /* Language changes still work for the current page. */ }
  document.documentElement.lang = zh.value ? 'zh-CN' : 'ja'
  document.title = tr('日々帳 | 家計簿', '日々帳 | 记账本')
})
