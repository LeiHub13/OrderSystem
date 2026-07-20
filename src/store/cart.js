import { defineStore } from 'pinia'

const STORAGE_KEY = 'cf_cart'

function load() {
  try {
    const raw = uni.getStorageSync(STORAGE_KEY)
    if (!raw) return []
    const arr = JSON.parse(raw)
    return Array.isArray(arr) ? arr : []
  } catch {
    return []
  }
}

export const useCartStore = defineStore('cart', {
  state: () => ({ items: load() }),
  getters: {
    count: (state) => state.items.reduce((s, i) => s + i.quantity, 0),
    isEmpty: (state) => state.items.length === 0,
    totalAmount: (state) =>
      state.items.reduce((s, i) => s + Number(i.price) * i.quantity, 0),
    payload: (state) =>
      state.items.map((i) => ({ dishId: i.dishId, quantity: i.quantity }))
  },
  actions: {
    persist() {
      uni.setStorageSync(STORAGE_KEY, JSON.stringify(this.items))
    },
    add(dish) {
      const found = this.items.find((i) => i.dishId === dish.id)
      if (found) {
        found.quantity += 1
      } else {
        this.items.push({
          dishId: dish.id,
          name: dish.name,
          price: Number(dish.price),
          image: dish.image,
          description: dish.description,
          quantity: 1
        })
      }
      this.persist()
    },
    increase(dishId) {
      const found = this.items.find((i) => i.dishId === dishId)
      if (found) {
        found.quantity += 1
        this.persist()
      }
    },
    decrease(dishId) {
      const idx = this.items.findIndex((i) => i.dishId === dishId)
      if (idx === -1) return
      const item = this.items[idx]
      item.quantity -= 1
      if (item.quantity <= 0) this.items.splice(idx, 1)
      this.persist()
    },
    getQuantity(dishId) {
      return this.items.find((i) => i.dishId === dishId)?.quantity || 0
    },
    clear() {
      this.items.splice(0, this.items.length)
      this.persist()
    }
  }
})
