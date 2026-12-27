import request from '@/utils/request'

// 销售订单、分拣、发货出库、收款：/api/pc/**
export function listSalesOrder(query) { return request({ url: '/api/pc/salesOrder', method: 'get', params: query }) }
export function getSalesOrder(id) { return request({ url: '/api/pc/salesOrder/' + id, method: 'get' }) }
export function addSalesOrder(data) { return request({ url: '/api/pc/salesOrder', method: 'post', data }) }
export function updateSalesOrder(data) { return request({ url: '/api/pc/salesOrder', method: 'put', data }) }
export function cancelSalesOrder(id, data) { return request({ url: `/api/pc/salesOrder/${id}/cancel`, method: 'post', data }) }
export function changeSalesPrice(data) { return request({ url: '/api/pc/salesOrder/price', method: 'put', data }) }
export function auditSalesOrder(id, data) { return request({ url: `/api/pc/salesOrder/${id}/audit`, method: 'post', data }) }
export function completeSalesOrder(id, data) { return request({ url: `/api/pc/salesOrder/${id}/complete`, method: 'post', data }) }

export function generateSortTask(data) { return request({ url: '/api/pc/sortTask/generate', method: 'post', data }) }
export function listSortTask(query) { return request({ url: '/api/pc/sortTask', method: 'get', params: query }) }
export function getSortTask(id) { return request({ url: '/api/pc/sortTask/' + id, method: 'get' }) }
export function submitSortTask(id, data) { return request({ url: `/api/pc/sortTask/${id}/submit`, method: 'post', data }) }

export function confirmStockOut(data) { return request({ url: '/api/pc/stockOut/confirm', method: 'post', data }) }
export function getStockOut(id) { return request({ url: '/api/pc/stockOut/' + id, method: 'get' }) }

export function addPayment(data) { return request({ url: '/api/pc/payment', method: 'post', data }) }
export function listPayment(query) { return request({ url: '/api/pc/payment', method: 'get', params: query }) }

// 销售出库单列表（打印中心数据源）
export function listStockOut(query) { return request({ url: '/api/pc/stockOut', method: 'get', params: query }) }
