import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    role: '', // customer | staff
    customerId: null,
    customerName: '',
    openid: uni.getStorageSync('wxOpenid') || '',
    preToken: uni.getStorageSync('wxPreToken') || '',
    customerToken: uni.getStorageSync('customerToken') || '',
    staffToken: uni.getStorageSync('staffToken') || '',
    userInfo: null
  }),
  actions: {
    setWxUnbound(data) {
      this.openid = data.openid || ''
      this.preToken = data.preToken || ''
      uni.setStorageSync('wxOpenid', this.openid)
      uni.setStorageSync('wxPreToken', this.preToken)
    },
    setCustomer(data) {
      this.role = 'customer'
      this.customerId = data.customerId
      this.customerName = data.customerName || ''
      this.openid = data.openid || this.openid
      this.customerToken = data.token
      this.preToken = ''
      uni.setStorageSync('customerToken', data.token)
      uni.removeStorageSync('wxPreToken')
    },
    setStaff(data) {
      this.role = 'staff'
      this.staffToken = data.token
      this.userInfo = data.user
      uni.setStorageSync('staffToken', data.token)
    },
    logout() {
      this.role = ''
      this.customerId = null
      this.customerName = ''
      this.preToken = ''
      this.customerToken = ''
      this.staffToken = ''
      uni.removeStorageSync('customerToken')
      uni.removeStorageSync('staffToken')
      uni.removeStorageSync('wxPreToken')
    }
  }
})
