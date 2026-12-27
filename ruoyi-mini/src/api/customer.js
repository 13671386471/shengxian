import { request } from './request'

// 客户端接口（仅 customer token，服务端强制 customer_id 过滤）
export const goodsList = (params) => request({ url: '/api/mini/customer/goods', data: params })
export const submitOrder = (data) => request({ url: '/api/mini/customer/order', method: 'POST', data })
export const myOrders = (params) => request({ url: '/api/mini/customer/order', data: params })
export const orderDetail = (id) => request({ url: `/api/mini/customer/order/${id}` })
export const myDebt = () => request({ url: '/api/mini/customer/debt' })
export const myStatements = (params) => request({ url: '/api/mini/customer/statement', data: params })
export const myStatementDetail = (id) => request({ url: `/api/mini/customer/statement/${id}` })
