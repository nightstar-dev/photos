import { chromium } from 'playwright'
import assert from 'node:assert/strict'
const browser = await chromium.launch({ headless: true })
try {
  const page = await browser.newPage({ acceptDownloads: true })
  const errors = []
  page.on('pageerror', err => errors.push(err.message))
  await page.goto('http://127.0.0.1:8080/PhotoUpload.html')
  await page.locator('#token').fill(process.env.PHOTO_TOKENS.split(':')[1])
  const base64 = await page.evaluate(() => {
    const canvas = document.createElement('canvas')
    canvas.width = canvas.height = 2
    const ctx = canvas.getContext('2d')
    ctx.fillStyle = '#008080'; ctx.fillRect(0,0,2,2)
    return canvas.toDataURL('image/png').split(',')[1]
  })
  await page.locator('#file').setInputFiles({ name: 'synthetic-smoke.png', mimeType: 'image/png', buffer: Buffer.from(base64,'base64') })
  await page.getByRole('button', { name: 'Upload', exact: true }).click()
  const item = page.locator('#list li').filter({ hasText: 'synthetic-smoke.png' })
  await item.waitFor()
  const downloadPromise = page.waitForEvent('download')
  await item.getByRole('button', { name: 'Download' }).click()
  const download = await downloadPromise
  assert.equal(download.suggestedFilename(), 'synthetic-smoke.png')
  assert.equal(await download.failure(), null)
  page.once('dialog', dialog => dialog.accept())
  await item.getByRole('button', { name: 'Delete' }).click()
  await page.getByText('Loaded 0 photos.', { exact: true }).waitFor()
  assert.equal(await item.count(), 0)
  assert.deepEqual(errors, [])
  console.log('Photos browser upload/download/delete smoke test passed.')
} finally { await browser.close() }
