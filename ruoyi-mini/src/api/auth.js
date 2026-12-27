import { request } from './request'

// 公共认证接口（/api/mini/auth/** 放行）
export function wxLogin() {
  return new Promise((resolve, reject) => {
    uni.login({
      success: ({ code }) => request({ url: '/api/mini/auth/wxLogin', method: 'POST', data: { code } })
        .then(resolve).catch(reject),
      fail: reject
    })
  })
}

export function staffLogin(username, password, code, uuid) {
  return request({ url: '/api/mini/auth/staffLogin', method: 'POST', data: { username, password, code, uuid } })
}

export function bindCustomer(data) {
  return request({ url: '/api/mini/customer/bind', method: 'POST', data })
}
