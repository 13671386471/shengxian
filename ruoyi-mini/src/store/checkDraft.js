import { defineStore } from 'pinia'
import { getDraft, addScan, clearDraft } from '@/utils/scanCache'

/** 扫码盘点草稿（同步持久化到 uni.setStorageSync） */
export const useCheckDraftStore = defineStore('checkDraft', {
  state: () => ({ checkId: null, requestNo: null, items: {}, updatedAt: null }),
  actions: {
    load(checkId) {
      const draft = getDraft(checkId)
      this.checkId = checkId
      this.requestNo = draft.requestNo
      this.items = draft.items
      this.updatedAt = draft.updatedAt
    },
    scan(productId, areaId, qty = 1) {
      if (!this.checkId) return
      const draft = addScan(this.checkId, productId, areaId, qty)
      this.requestNo = draft.requestNo
      this.items = draft.items
      this.updatedAt = draft.updatedAt
    },
    clear() {
      if (this.checkId) clearDraft(this.checkId)
      this.checkId = null
      this.requestNo = null
      this.items = {}
      this.updatedAt = null
    }
  }
})
