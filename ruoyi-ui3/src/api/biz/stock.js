import request from '@/utils/request'

// 实时库存、流水、报损、调拨、盘点：/api/pc/**
export function listInventory(query) { return request({ url: '/api/pc/inventory', method: 'get', params: query }) }
export function listInventoryFlow(query) { return request({ url: '/api/pc/inventory/flow', method: 'get', params: query }) }
export function listStockLoss(query) { return request({ url: '/api/pc/stockLoss', method: 'get', params: query }) }
export function addStockLoss(data) { return request({ url: '/api/pc/stockLoss', method: 'post', data }) }
export function listTransfer(query) { return request({ url: '/api/pc/transfer', method: 'get', params: query }) }
export function addTransfer(data) { return request({ url: '/api/pc/transfer', method: 'post', data }) }
export function listStockCheck(query) { return request({ url: '/api/pc/stockCheck', method: 'get', params: query }) }
export function getStockCheck(id) { return request({ url: '/api/pc/stockCheck/' + id, method: 'get' }) }
export function createStockCheck(data) { return request({ url: '/api/pc/stockCheck', method: 'post', data }) }
export function submitStockCheck(id, data) { return request({ url: `/api/pc/stockCheck/${id}/submit`, method: 'post', data }) }
export function recheckStockCheck(id, data) { return request({ url: `/api/pc/stockCheck/${id}/recheck`, method: 'post', data }) }
export function cancelStockCheck(id, data) { return request({ url: `/api/pc/stockCheck/${id}/cancel`, method: 'post', data }) }
