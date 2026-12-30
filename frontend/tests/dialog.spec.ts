import { expect, test } from '@playwright/test'
import { join } from 'node:path'

test('mobile entry fields and action buttons stay within the form on add and edit', async ({page}) => {
  await page.setViewportSize({width:393,height:690})
  await page.goto('/?demo=1')
  await page.getByRole('button',{name:'手入力'}).click()
  const dialog = page.getByRole('dialog')
  const date = dialog.locator('[name=date]')
  await expect(date).toBeVisible()

  async function checkGeometry() {
    const result = await dialog.evaluate(root => {
      const bounds = (s: string) => root.querySelector(s)!.getBoundingClientRect()
      const form = bounds('form')
      const dateBox = bounds('.date-control')
      const amount = bounds('[name=amount]')
      const fieldset = root.querySelector('fieldset')!
      const outside = [...fieldset.querySelectorAll('input, select, button')].filter(control => {
        const r = control.getBoundingClientRect()
        const label = control.closest('label')?.getBoundingClientRect() ?? form
        return r.width <= 0 || r.left < label.left-1 || r.right > label.right+1 || r.left < form.left-1 || r.right > form.right+1
      })
      return {
        border: getComputedStyle(fieldset).borderTopWidth,
        outside: outside.map(el => el.getAttribute('name') ?? el.textContent),
        targets: [dateBox,amount,bounds('[name=category]'),bounds('[name=account]')].every(r => r.height >= 44),
        dateUsable: bounds('[name=date]').width >= dateBox.width-32,
        aligned: Math.abs(dateBox.right-amount.right) < 1 && Math.abs(dateBox.left-amount.left) < 1,
        fits: root.scrollWidth <= root.clientWidth && root.getBoundingClientRect().width <= innerWidth,
      }
    })
    expect(result).toEqual({border:'0px', outside:[], targets:true, dateUsable:true, aligned:true, fits:true})
  }
  // Exercise the padding-sensitive sizing seen in mobile WebKit, even on a Chrome runner.
  const contentBox = await page.addStyleTag({content:'dialog input[type=date]{box-sizing:content-box!important}'})
  await checkGeometry()
  await contentBox.evaluate(node => { node.parentNode?.removeChild(node) })
  for (const width of [320, 375, 390, 393, 414, 430]) {
    await page.setViewportSize({width,height:690})
    await checkGeometry()
    if (width===393 && process.env.LEDGER_EVIDENCE) {
      await page.screenshot({path:join(process.env.LEDGER_EVIDENCE,'mobile-form.png')})
    }
  }
  await date.fill('2024-02-29')
  await expect(date).toHaveValue('2024-02-29')
  await dialog.locator('[name=category]').selectOption({label:'交通費'})
  await dialog.locator('[name=account]').selectOption({label:'銀行'})
  await checkGeometry()
  await dialog.getByRole('button',{name:'キャンセル'}).click()
  await page.getByRole('button',{name:'中文'}).click()
  await page.getByRole('button',{name:'收支明细'}).click()
  await page.locator('.row').first().click()
  for(const width of [393, 320]){
    await page.setViewportSize({width,height:590})
    await checkGeometry()
    await expect(dialog.locator('[name=date]')).toBeVisible()
  }
  await dialog.getByRole('button',{name:'取消'}).click()
  await expect(dialog).not.toBeVisible()
})
