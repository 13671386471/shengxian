/**
 * 小程序统一请求封装
 * /api/mini/** 双认证：customerToken 仅可访问 /api/mini/customer/**；staffToken 使用 RuoYi Token
 */
export const BASE_URL = 'http://localhost:8080'

function getToken(url) {
  if (url.startsWith('/api/mini/staff/')) {
    return uni.getStorageSync('staffToken') || ''
  }
  if (url.startsWith('/api/mini/customer/')) {
    return url === '/api/mini/customer/bind' ? '' : (uni.getStorageSync('customerToken') || '')
  }
  return ''
}

export function request(options = {}) {
  const { url, method = 'GET', data, header = {}, timeout = 15000 } = options
  const token = getToken(url)
  return new Promise((resolve, reject) => {
    uni.request({
      url: url.startsWith('http') ? url : BASE_URL + url,
      method,
      data,
      timeout,
      header: {
        'Content-Type': 'application/json;charset=utf-8',
        ...(token ? { Authorization: token } : {}),
        ...header
      },
      success: (res) => {
        const body = res.data || {}
        if (res.statusCode === 200 && body.code === 200) {
          resolve(body.data)
        } else {
          if (res.statusCode === 401) {
            uni.removeStorageSync('customerToken')
            uni.removeStorageSync('staffToken')
          }
          uni.showToast({ icon: 'none', title: body.msg || '请求失败' })
          reject(body)
        }
      },
      fail: () => {
        uni.showToast({ icon: 'none', title: '网络异常，请稍后重试' })
        reject(new Error('network error'))
      }
    })
  })
}
