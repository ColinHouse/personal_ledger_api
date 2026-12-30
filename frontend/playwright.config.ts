import { defineConfig } from '@playwright/test'

export default defineConfig({
  testDir: './tests', workers: 1, timeout: 70000,
  expect: { timeout: 18000 },
  use: {
    baseURL: process.env.LEDGER_URL || 'http://127.0.0.1:9091',
    channel: process.env.PW_CHANNEL || 'chrome',
    viewport: { width: 1518, height: 1036 }, locale: 'ja-JP',
    timezoneId: 'Asia/Tokyo', trace: 'off', screenshot: 'off',
  },
})
