import { request } from './request'

// 内部作业接口（仅 staff token，复用 PC 业务 Service）
export const arrivalTasks = () => request({ url: '/api/mini/staff/arrivalTasks' })
export const areaOptions = () => request({ url: '/api/mini/staff/areas' })
export const submitArrival = (data) => request({ url: '/api/mini/staff/arrival', method: 'POST', data })
export const sortTasks = () => request({ url: '/api/mini/staff/sortTasks' })
export const submitSort = (id, data) => request({ url: `/api/mini/staff/sort/${id}/submit`, method: 'POST', data })
export const deliverTasks = () => request({ url: '/api/mini/staff/deliverTasks' })
export const confirmDeliver = (data) => request({ url: '/api/mini/staff/deliver/confirm', method: 'POST', data })
export const deliverRemark = (data) => request({ url: '/api/mini/staff/deliver/remark', method: 'POST', data })
export const completeDeliver = (data) => request({ url: '/api/mini/staff/deliver/complete', method: 'POST', data })
export const checkTasks = () => request({ url: '/api/mini/staff/checkTasks' })
export const checkItems = (id) => request({ url: `/api/mini/staff/check/${id}/items` })
export const createCheck = (data) => request({ url: '/api/mini/staff/check/create', method: 'POST', data })
export const checkProduct = (keyword) => request({ url: '/api/mini/staff/check/product', data: { keyword } })
export const submitCheck = (data) => request({ url: '/api/mini/staff/check/submit', method: 'POST', data })
