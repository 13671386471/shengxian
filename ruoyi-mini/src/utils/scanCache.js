/**
 * 扫码盘点弱网草稿（设计文档 11.2）
 * 同一 (checkId, productId, areaId) 多次扫码累加；失败重试沿用原 requestNo。
 */
const KEY_PREFIX = 'checkDraft:'

export function getDraft(checkId) {
  return uni.getStorageSync(KEY_PREFIX + checkId) || { requestNo: null, items: {}, updatedAt: null }
}

export function addScan(checkId, productId, areaId, qty = 1) {
  const draft = getDraft(checkId)
  if (!draft.requestNo) {
    draft.requestNo = `SCAN-${checkId}-${Date.now()}`
  }
  const key = `${productId}:${areaId}`
  draft.items[key] = {
    productId,
    areaId,
    qty: Number(draft.items[key]?.qty || 0) + Number(qty)
  }
  draft.updatedAt = new Date().toISOString()
  uni.setStorageSync(KEY_PREFIX + checkId, draft)
  return draft
}

export function clearDraft(checkId) {
  uni.removeStorageSync(KEY_PREFIX + checkId)
}
