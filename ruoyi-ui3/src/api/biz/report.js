import request from '@/utils/request'

// 报表、欠款台账、对账单、首页待办、导出：/api/pc/**
export function purchaseReport(query) { return request({ url: '/api/pc/report/purchase', method: 'get', params: query }) }
export function salesReport(query) { return request({ url: '/api/pc/report/sales', method: 'get', params: query }) }
export function lossReport(query) { return request({ url: '/api/pc/report/loss', method: 'get', params: query }) }
export function debtReport(query) { return request({ url: '/api/pc/report/debt', method: 'get', params: query }) }
export function generateStatement(data) { return request({ url: '/api/pc/statement/generate', method: 'post', data }) }
export function listStatement(query) { return request({ url: '/api/pc/statement', method: 'get', params: query }) }
export function getStatement(id) { return request({ url: '/api/pc/statement/' + id, method: 'get' }) }
export function homeTodo() { return request({ url: '/api/pc/home/todo', method: 'get' }) }
export function exportBiz(type, query) {
  return request({ url: '/api/pc/export/' + type, method: 'get', params: query, responseType: 'blob' })
}

// 后端返回 Excel Blob（超限时为 JSON Blob，交由调用方提示）
export async function downloadExport(type, query, filename) {
  const blob = await exportBiz(type, query)
  if (blob && blob.type && blob.type.indexOf('application/json') >= 0) {
    const text = await blob.text()
    let msg = '导出失败'
    try { msg = JSON.parse(text).msg || msg } catch (e) { /* ignore */ }
    throw new Error(msg)
  }
  const url = window.URL.createObjectURL(new Blob([blob]))
  const link = document.createElement('a')
  link.href = url
  link.download = filename || `${type}_${new Date().toISOString().slice(0, 10)}.xlsx`
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(url)
}
