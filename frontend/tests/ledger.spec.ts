import { expect, test, type Page } from '@playwright/test'
import { randomUUID } from 'node:crypto'
import { join } from 'node:path'

const target = new URL(process.env.LEDGER_URL || 'http://127.0.0.1:9091')
const local = ['127.0.0.1', 'localhost'].includes(target.hostname)
const evidence = process.env.LEDGER_EVIDENCE
const issues = new WeakMap<Page, string[]>()

async function capture(page: Page, name: string) {
  const widths = await page.locator('html').evaluate(el => [el.scrollWidth, el.clientWidth])
  expect(widths[0], 'no horizontal page overflow').toBeLessThanOrEqual(widths[1])
  if (evidence) await page.screenshot({path: join(evidence, name + '.png'), fullPage: true, animations: 'disabled'})
}
const button = (page: Page, name: string) => page.getByRole('button', {name, exact: true})
async function demo(page: Page) {
  await button(page, 'デモを試す').click()
  await expect(page.getByTestId('summary')).toContainText('188,950')
}
async function ask(page: Page, message: string) {
  const input = page.getByRole('textbox', {name: 'メッセージ'})
  await input.fill(message)
  await input.press('Enter')
}
test.beforeEach(async ({page}) => {
  const errors: string[] = []
  issues.set(page, errors)
  page.on('pageerror', e => errors.push(e.message))
  page.on('console', msg => { if (msg.type() === 'error') errors.push(msg.text().slice(0,120)) })
  await page.goto('/')
  await expect(button(page, 'デモを試す')).toBeVisible()
})
test.afterEach(({page}) => expect(issues.get(page)).toEqual([]))

test('desktop: confirm the exact proposal and inspect the ledger and budget', async ({page}) => {
  await capture(page, 'login')
  await demo(page)
  await expect(page.locator('.row')).toHaveCount(4)
  await expect(page.locator('.chart')).toContainText('81%')
  await capture(page, 'dashboard')
  await button(page, '今日のランチ、850円').click()
  await expect(page.getByTestId('draft')).toContainText('850')
  await expect(page.getByTestId('draft')).toContainText('食費')
  if (local) await expect(page.getByTestId('draft').locator('dd').nth(1)).toHaveText('ランチ')
  await expect(page.getByTestId('summary')).toContainText('188,950')
  await expect(page.locator('.source')).toHaveText(local ? 'ローカルルール' : 'Azure AI')
  await capture(page, 'draft')
  await page.getByText('処理の詳細').click()
  await expect(page.locator('.explain code')).toHaveText('prepare_transaction')
  await expect(page.locator('.explain')).toContainText('未記録')
  await capture(page, 'tool-call')
  await page.getByText('処理の詳細').click()
  await button(page, '記録する').click()
  await expect(page.getByTestId('summary')).toContainText('188,100')
  await expect(page.locator('.pagination')).toContainText('5件')
  await expect(page.locator('.receipt')).toContainText('記録しました')
  await capture(page, 'recorded')
  await button(page, '次のページ').click()
  await expect(page.locator('.row')).toHaveCount(1)
  await button(page, '前のページ').click()
  await expect(page.locator('.row')).toHaveCount(4)
  await ask(page, '今月の予算はあといくら？')
  await expect(page.locator('.messages')).toContainText('47,100')
  await expect(page.locator('.source')).toHaveText(local ? 'ローカルルール' : 'Azure AI')
  await page.getByText('処理の詳細').click()
  await expect(page.locator('.explain code')).toHaveText('budget_status')
  await capture(page, 'budget')
  await button(page, '前の月').click()
  await expect(page.locator('.empty')).toContainText('この月の記録はありません')
  await button(page, '次の月').click()
  await expect(page.getByTestId('summary')).toContainText('188,100')
  await page.reload()
  await expect(page.getByTestId('summary')).toContainText('188,100')
  await button(page, 'ログアウト').click()
  await expect(button(page, 'ログイン')).toBeVisible()
})

test('mobile: edit the prompt, cancel, switch language and check history', async ({page}) => {
  await page.setViewportSize({width: 390, height: 844})
  await capture(page, 'mobile-login')
  await demo(page)
  await button(page, '今日のランチ、850円').click()
  await expect(page.getByTestId('draft')).toContainText('850')
  await capture(page, 'mobile-draft')
  await button(page, '入力を修正').click()
  await expect(page.getByRole('textbox', {name:'メッセージ'})).toHaveValue('今日のランチ、850円')
  await button(page, '中文').click()
  await page.getByRole('textbox', {name: '消息'}).fill('今天午餐 750 日元')
  await button(page, '发送').click()
  await expect(page.getByTestId('draft')).toContainText('750')
  await expect(page.locator('.source')).toHaveText(local ? '本地规则' : 'Azure AI')
  if (local) await expect(page.getByTestId('draft').locator('dd').nth(1)).toHaveText('午餐')
  await capture(page, 'mobile-chinese')
  await button(page, '取消').click()
  await expect(page.locator('.receipt')).toContainText('已取消')
  await button(page, '收支明细').click()
  await expect(page.locator('.row')).toHaveCount(4)
  await capture(page, 'mobile-history')
  for (const width of [320, 375, 680, 768, 950, 951, 1024, 1280, 1440, 1920]) {
    await page.setViewportSize({width, height: 900})
    await capture(page, 'width-' + width)
  }
})

test('temporary local account: register, manual add, edit, sign back in, delete', async ({page}) => {
  test.skip(!local, 'never create a registered account on a remote service')
  const name = 'browser-' + randomUUID()
  const password = randomUUID()
  await button(page, '新規登録').click()
  await page.locator('[name=username]').fill(name)
  await page.locator('[name=password]').fill(password)
  await button(page, '新規登録').click()
  await expect(page.locator('.empty')).toContainText('この月の記録はありません')
  await button(page, '手入力').click()
  const modal = page.getByRole('dialog')
  await modal.locator('[name=amount]').fill('720')
  await modal.locator('[name=description]').fill('コーヒー')
  await modal.getByRole('button', {name: '記録する'}).click()
  await expect(page.locator('.row')).toContainText('コーヒー')
  await page.locator('.row').click()
  await modal.locator('[name=amount]').fill('880')
  await button(page, '保存する').click()
  await expect(page.locator('.row')).toContainText('880')
  await button(page, 'ログアウト').click()
  await page.locator('[name=username]').fill(name)
  await page.locator('[name=password]').fill(password)
  await button(page, 'ログイン').click()
  await expect(page.locator('.row')).toContainText('880')
  await page.locator('.row').click()
  await button(page, '削除').click()
  await button(page, '削除する').click()
  await expect(page.locator('.empty')).toBeVisible()
  await expect(page.getByTestId('summary')).toContainText('¥0')
})

test('simulated browser speech fills text only, with a separate manual send', async ({page}) => {
  test.skip(!local)
  await page.addInitScript(() => {
    class SpeechStub {
      lang = ''
      onresult!: (event: unknown) => void
      onend!: () => void
      start() {
        this.onresult({results: [[{transcript: this.lang === 'ja-JP' ? 'コーヒー 320円' : '咖啡 320 日元'}]]})
        this.onend()
      }
      abort() {}
    }
    Object.defineProperty(window, 'SpeechRecognition', {value:SpeechStub})
  })
  await page.reload()
  await demo(page)
  await button(page, '音声入力').click()
  await expect(page.getByRole('textbox', {name:'メッセージ'})).toHaveValue('コーヒー 320円')
  await expect(page.getByTestId('draft')).toHaveCount(0)
  await button(page, '送信').click()
  await expect(page.getByTestId('draft')).toContainText('320')
  await expect(page.getByTestId('summary')).toContainText('188,950')
})
