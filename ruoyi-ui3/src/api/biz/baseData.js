import request from '@/utils/request'

// 基础资料：/api/pc/**（设计文档 7.2）
export function listSupplier(query) {
  return request({ url: '/api/pc/supplier', method: 'get', params: query })
}
export function addSupplier(data) { return request({ url: '/api/pc/supplier', method: 'post', data }) }
export function updateSupplier(data) { return request({ url: '/api/pc/supplier', method: 'put', data }) }
export function delSupplier(id) { return request({ url: '/api/pc/supplier/' + id, method: 'delete' }) }

export function listCustomer(query) { return request({ url: '/api/pc/customer', method: 'get', params: query }) }
export function addCustomer(data) { return request({ url: '/api/pc/customer', method: 'post', data }) }
export function updateCustomer(data) { return request({ url: '/api/pc/customer', method: 'put', data }) }
export function delCustomer(id) { return request({ url: '/api/pc/customer/' + id, method: 'delete' }) }
export function customerBindCode(id) { return request({ url: '/api/pc/customer/bindCode/' + id, method: 'get' }) }

export function listProduct(query) { return request({ url: '/api/pc/product', method: 'get', params: query }) }
export function addProduct(data) { return request({ url: '/api/pc/product', method: 'post', data }) }
export function updateProduct(data) { return request({ url: '/api/pc/product', method: 'put', data }) }
export function delProduct(id) { return request({ url: '/api/pc/product/' + id, method: 'delete' }) }
export function batchBarcode(data) { return request({ url: '/api/pc/product/barcode/batch', method: 'post', data }) }

export function listPricePlan(query) { return request({ url: '/api/pc/pricePlan', method: 'get', params: query }) }
export function addPricePlan(data) { return request({ url: '/api/pc/pricePlan', method: 'post', data }) }
export function updatePricePlan(data) { return request({ url: '/api/pc/pricePlan', method: 'put', data }) }
export function delPricePlan(id) { return request({ url: '/api/pc/pricePlan/' + id, method: 'delete' }) }
export function matchPrice(customerId, productId) {
  return request({ url: '/api/pc/price/match', method: 'get', params: { customerId, productId } })
}

export function listArea(query) { return request({ url: '/api/pc/area', method: 'get', params: query }) }
export function addArea(data) { return request({ url: '/api/pc/area', method: 'post', data }) }
export function updateArea(data) { return request({ url: '/api/pc/area', method: 'put', data }) }
export function delArea(id) { return request({ url: '/api/pc/area/' + id, method: 'delete' }) }
