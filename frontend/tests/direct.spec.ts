import { expect, test } from '@playwright/test'
import { join } from 'node:path'

const evidence = process.env.LEDGER_EVIDENCE

test('demo link starts an isolated sample without signup or a model call, and refresh preserves it', async ({page}) => {
  let starts = 0
  let messages = 0
  const issues: string[] = []
  page.on('pageerror', error => issues.push(error.message))
  page.on('console', m => { if (m.type() === 'error') issues.push(m.text().slice(0, 120)) })
  page.on('request', request => {
    const path = new URL(request.url()).pathname
    if (path === '/api/auth/demo') starts++
    if (path === '/api/agent/chat') messages++
  })
  await page.goto('/?demo=1')
  const summary = page.getByTestId('summary')
  await expect(summary).toContainText('188,950')
  await expect(page.getByRole('button', {name:'今日のランチ、850円'})).toBeVisible()
  await expect(page.getByText(/2時間/)).toBeVisible()
  await expect(page.locator('[name=username]')).toHaveCount(0)
  expect(starts).toBe(1)
  expect(messages).toBe(0)
  if (evidence) await page.screenshot({path:join(evidence,'interview.png'),fullPage:true})
  await page.setViewportSize({width:390,height:844})
  await expect(page.getByRole('button', {name:'今日のランチ、850円'})).toBeInViewport()
  if (evidence) await page.screenshot({path:join(evidence,'interview-mobile.png'),fullPage:true})
  const toggle = page.getByRole('switch')
  if (await toggle.isVisible()) {
    await toggle.click()
    await expect(toggle).toHaveAttribute('aria-checked','false')
  }
  await page.getByRole('button', {name:'今日のランチ、850円'}).click()
  await expect(page.locator('.source')).toHaveText('ローカルルール')
  await expect(summary).toContainText('188,950')
  await page.getByRole('button', {name:'記録する'}).click()
  await expect(summary).toContainText('188,100')
  await page.reload()
  await expect(summary).toContainText('188,100')
  expect(starts).toBe(1)
  await page.goto('/')
  await page.getByRole('button', {name:'デモを試す'}).click()
  await expect(summary).toContainText('188,950')
  await page.goto('/?demo=1')
  await expect(summary).toContainText('188,100')
  await page.getByRole('button', {name:'ログアウト'}).click()
  await expect(page.getByRole('button', {name:'デモを試す'})).toBeVisible()
  expect(starts).toBe(2)
  await page.goto('/')
  await expect(summary).toContainText('188,950')
  expect(messages).toBe(1)
  expect(issues).toEqual([])
})

test('demo link recovers from a failed start with storage disabled', async ({page}) => {
  await page.addInitScript(() => {
    for (const key of ['localStorage','sessionStorage']) {
      Object.defineProperty(window, key, {get() {throw new DOMException('Unavailable', 'SecurityError')}})
    }
  })
  await page.route('**/api/auth/demo', route => route.fulfill({status:503,body:''}), {times:1})
  await page.goto('/?demo=1')
  await expect(page.getByRole('alert')).toBeVisible()
  await page.getByRole('button', {name:'デモを試す'}).click()
  await expect(page.getByTestId('summary')).toContainText('188,950')
  await page.getByRole('button',{name:'中文'}).click()
  await expect(page.getByRole('button',{name:'今天午餐 850 日元'})).toBeVisible()
})
