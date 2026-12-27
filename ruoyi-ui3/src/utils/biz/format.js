/** 食材配送业务格式化与幂等请求号（金额2位，数量3位，HALF_UP 由后端保证） */
export function formatAmount(value) {
  const num = Number(value ?? 0)
  return '¥' + num.toFixed(2)
}

export function formatQty(value) {
  const num = Number(value ?? 0)
  return num.toFixed(3).replace(/\.?0+$/, '') || '0'
}

export function requestNo(prefix = 'BIZ') {
  const random = Math.random().toString(36).slice(2, 10)
  return `${prefix}-${Date.now()}-${random}`
}
