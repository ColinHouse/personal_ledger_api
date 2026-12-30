// Node 22+, no package dependencies. Runs only against fresh, independent demo users.
import assert from 'node:assert/strict'

const base = new URL(process.argv[2] || 'http://127.0.0.1:9091')
const azure = process.argv.includes('--azure')
const apiOnly = process.argv.includes('--api-only')
const month = new Intl.DateTimeFormat('sv-SE', { year: 'numeric', month: '2-digit', timeZone: 'Asia/Tokyo' }).format(new Date())
const yearMonth = 'year=' + month.slice(0, 4) + '&month=' + month.slice(5)
const health = await fetch(new URL('/api/health', base), { signal: AbortSignal.timeout(60000) })
assert.equal(health.status, 200, 'Health endpoint')
const status = await health.json()
assert.equal(status.status, 'UP')
if (process.env.EXPECT_REVISION) assert.equal(status.revision, process.env.EXPECT_REVISION)
if (azure) assert.equal(status.aiConfigured, true, 'Azure configuration')
if (!apiOnly) {
  const home = await fetch(base)
  assert.equal(home.status, 200)
  const html = await home.text()
  assert.match(html, /日々帳/)
  const script = html.match(/src="(\/assets\/[^"]+\.js)"/)
  assert.ok(script, 'built Vue bundle')
  const bundle = await fetch(new URL(script[1], base))
  assert.equal(bundle.status, 200)
  assert.ok((await bundle.text()).length > 5000)
}
console.log('Health and build OK:', status.revision)

async function send(path, jwt, body) {
  const headers = jwt ? {Authorization: 'Bearer ' + jwt} : {}
  if (body) headers['Content-Type'] = 'application/json'
  const result = await fetch(new URL('/api/' + path, base), {
    method: body ? 'POST' : 'GET', headers, redirect: 'error',
    body: body ? JSON.stringify(body) : undefined, signal: AbortSignal.timeout(26000)
  })
  if (!result.ok) await result.body?.cancel()
  return result
}
async function ok(path, token, body) {
  const result = await send(path, token, body)
  assert.equal(result.status, 200, path)
  return (await result.json()).data
}
async function guest() {
  const login = await ok('auth/demo', null, {})
  assert.ok(login.token.length > 40)
  return login.token
}
async function chat(token, message, useAi = false) {
  const reply = await ok('agent/chat', token, {message, locale: 'ja', month, useAi})
  console.log('Tool:', reply.tool, '/', reply.source)
  assert.equal(reply.source, useAi ? 'azure' : 'rules')
  return reply
}
const summary = jwt => ok('ledger/statistics/monthly-summary?' + yearMonth, jwt)
const alice = await guest()
const bob = await guest()
assert.equal((await send('agent/chat', null, {})).status, 401)
assert.equal((await summary(alice)).balance, 188950)
assert.equal((await summary(bob)).balance, 188950)

const report = await chat(alice, '今月の収支を教えて', azure)
assert.equal(report.tool, 'monthly_summary')
assert.match(report.message, /188,950/)
const {draft} = await chat(alice, '今日のランチ 850円、現金で払った', azure)
assert.equal(draft.categoryName, '食費')
assert.equal(draft.amount, 850)
assert.equal((await summary(alice)).balance, 188950, 'no unapproved write')
const decision = {draftId: draft.id}
assert.equal((await send('agent/confirm', bob, decision)).status, 404)
assert.equal((await send('agent/cancel', bob, decision)).status, 404)
const pair = await Promise.all([send('agent/confirm', alice, decision), send('agent/confirm', alice, decision)])
assert.deepEqual(pair.map(x => x.status).sort(), [200,404], 'exactly one successful confirmation')
const entry = (await pair.find(x => x.ok).json()).data
assert.equal((await send('ledger/transactions/detail/' + entry, bob)).status, 404)
assert.equal((await summary(alice)).balance, 188100)
assert.equal((await summary(bob)).balance, 188950, 'unauthorized user unchanged')
const budget = await chat(alice, '今月の予算は？')
assert.match(budget.message, /47,100/)
const second = await chat(alice, '今天咖啡 450 日元')
await ok('agent/cancel', alice, {draftId: second.draft.id})
assert.equal((await send('agent/confirm', alice, {draftId: second.draft.id})).status, 404)
assert.equal((await summary(alice)).balance, 188100)
console.log('PASS – signed-in reports, draft, owner check, concurrent submit, budget, cancellation, isolation')
