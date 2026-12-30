export type Session = { token: string; name: string; demo: boolean }
export type Account = { id: number; name: string; currency: string; type: string }
export type Direction = 'INCOME' | 'EXPENSE'
export type Category = { id: number; name: string; type: Direction }
export type Entry = {
  amount: number
  type: Direction
  description: string
  transactionDate: string
  accountId: number
  categoryId: number
}
export type Row = Entry & { id: number; accountName: string; categoryName: string }
export type Draft = Omit<Row, 'id'> & { id: string }
export type Summary = { totalIncome: number; totalExpense: number; balance: number }
export type Share = { categoryName: string; totalAmount: number }
export type History = { records: Row[]; total: number }
export type AgentReply = {
  kind: 'draft' | 'report' | 'clarify'
  source: 'azure' | 'rules'
  tool: string
  message: string
  draft: Draft | null
}

// A shared demo link must never display or replace a personal login in the same tab.
export const demoLink = new URLSearchParams(location.search).get('demo') === '1'
const storeKey = demoLink ? 'hibicho.sample' : 'hibicho.session'
function readSession(): Session | null {
  try {
    const parsed = JSON.parse(sessionStorage.getItem(storeKey) || 'null')
    if (demoLink && parsed?.demo !== true) return null
    return typeof parsed?.token === 'string' && typeof parsed?.name === 'string' ? parsed : null
  } catch {
    return null
  }
}
let current = readSession()
export function session(): Session | null {
  return current
}
export function remember(next: Session | null) {
  current = next
  try {
    if (next) sessionStorage.setItem(storeKey, JSON.stringify(next))
    else sessionStorage.removeItem(storeKey)
  } catch {
    // Embedded PDF viewers may deny storage. Keep the session in memory until reload.
  }
}

export class ApiError extends Error {
  constructor(public status: number) {
    super('HTTP ' + status)
  }
}

export async function api<T>(path: string, body?: unknown): Promise<T> {
  const token = path.startsWith('auth/') || path === 'health' ? null : session()?.token
  const headers: Record<string, string> = {}
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  if (token) headers.Authorization = 'Bearer ' + token
  const response = await fetch('/api/' + path, {
    method: body === undefined ? 'GET' : 'POST', headers, redirect: 'error',
    body: body === undefined ? undefined : JSON.stringify(body),
    signal: AbortSignal.timeout(path === 'agent/chat' ? 27000 : 20000),
  })
  if (!response.ok) {
    if (token && response.status === 401 && token === session()?.token) {
      window.dispatchEvent(new Event('hibicho:expired'))
    }
    throw new ApiError(response.status)
  }
  const result = await response.json()
  return path === 'health' ? result : result.data
}

export const list = <T>(kind: string) => api<T[]>('ledger/' + kind + '/list')

export function today() {
  return new Intl.DateTimeFormat('sv-SE', { timeZone: 'Asia/Tokyo' }).format(new Date())
}
export function changeMonth(month: string, by: number) {
  const [year, current] = month.split('-').map(Number)
  return new Date(Date.UTC(year, current - 1 + by, 1)).toISOString().slice(0, 7)
}
export function monthLabel(month: string) {
  return month.slice(0, 4) + '年' + Number(month.slice(5)) + '月'
}
export function shortDate(date: string) {
  return Number(date.slice(5, 7)) + '/' + Number(date.slice(8, 10))
}
export const yen = (n: number) => (n < 0 ? '−' : '') + '¥' + Math.abs(n).toLocaleString('ja-JP')
