import request from '@/utils/request'

// 采购与到货入库：/api/pc/**（开发设计文档 7.2，阶段 2 / WBS B5）
export function listPurchase(query) { return request({ url: '/api/pc/purchase', method: 'get', params: query }) }
export function getPurchase(id) { return request({ url: '/api/pc/purchase/' + id, method: 'get' }) }
export function purchaseItems(id) { return request({ url: `/api/pc/purchase/${id}/items`, method: 'get' }) }
export function addPurchase(data) { return request({ url: '/api/pc/purchase', method: 'post', data }) }
export function updatePurchase(data) { return request({ url: '/api/pc/purchase', method: 'put', data }) }
export function delPurchase(id) { return request({ url: '/api/pc/purchase/' + id, method: 'delete' }) }
export function closePurchase(id, data) { return request({ url: `/api/pc/purchase/${id}/close`, method: 'post', data }) }
export function purchaseArrivals(id) { return request({ url: `/api/pc/purchase/${id}/arrivals`, method: 'get' }) }

export function submitArrival(data) { return request({ url: '/api/pc/arrival', method: 'post', data }) }
export function listArrival(query) { return request({ url: '/api/pc/arrival', method: 'get', params: query }) }
export function getArrival(id) { return request({ url: '/api/pc/arrival/' + id, method: 'get' }) }

export function listStockIn(query) { return request({ url: '/api/pc/stockIn', method: 'get', params: query }) }
export function getStockIn(id) { return request({ url: '/api/pc/stockIn/' + id, method: 'get' }) }
