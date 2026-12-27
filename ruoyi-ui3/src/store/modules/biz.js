import { defineStore } from 'pinia'

/** 业务上下文：当前配送日期、默认库区（WBS FE1） */
const useBizStore = defineStore('biz', {
  state: () => ({
    deliveryDate: new Date().toISOString().slice(0, 10),
    defaultAreaId: 1,
    exportMaxRows: 50000
  }),
  actions: {
    setDeliveryDate(date) { this.deliveryDate = date },
    setDefaultArea(id) { this.defaultAreaId = id }
  }
})

export default useBizStore
