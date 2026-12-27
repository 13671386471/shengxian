import { defineStore } from 'pinia'

export const useCartStore = defineStore('cart', {
  state: () => ({ items: {} }),
  getters: {
    list: (state) => Object.values(state.items),
    count: (state) => Object.keys(state.items).length,
    amount: (state) => Object.values(state.items)
      .reduce((sum, item) => sum + Number(item.price) * Number(item.qty), 0)
  },
  actions: {
    add(product, qty = 1) {
      const cur = this.items[product.id]
      this.items[product.id] = {
        productId: product.id,
        name: product.name,
        spec: product.spec,
        unit: product.baseUnit,
        price: product.salePrice,
        qty: Number(cur?.qty || 0) + Number(qty)
      }
    },
    setQty(productId, qty) {
      if (!this.items[productId]) return
      if (qty <= 0) delete this.items[productId]
      else this.items[productId].qty = Number(qty)
    },
    clear() { this.items = {} }
  }
})
