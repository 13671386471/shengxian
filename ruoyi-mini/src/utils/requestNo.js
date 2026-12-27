/** 幂等请求号：点击后立即生成并冻结，重试沿用同一个值 */
export function requestNo(prefix = 'MINI') {
  const rand = Math.random().toString(36).slice(2, 10)
  return `${prefix}-${Date.now()}-${rand}`
}
