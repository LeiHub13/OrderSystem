import { defineStore } from 'pinia'
import { listOrders, updateOrderStatus } from '../api/order'
import { orderWs } from '../utils/websocket'
import { ORDER_STATUS } from '../constants/order'

/**
 * 订单 store —— 管理活跃订单列表 + WebSocket 实时更新
 *
 * 活跃订单: 待接单(1) / 制作中(2) / 已上菜(3)
 * 历史订单: 已完成(4) / 已取消(5)
 */
export const useOrderStore = defineStore('order', {
  state: () => ({
    // 活跃订单 flat 列表(待接单/制作中/已上菜)
    activeOrders: [],
    // 历史订单(已完成/已取消)
    historyOrders: [],
    // WebSocket 连接状态: disconnected / connecting / connected
    wsState: 'disconnected',
    // 加载中
    loading: false,
    // 历史标签页加载中
    historyLoading: false,
    // 新订单提醒队列(每次收到新单 push,UI 侧消费后清空)
    newOrderAlerts: []
  }),

  getters: {
    // 待接单(按创建时间升序,先来的排前面)
    pendingOrders: (state) =>
      state.activeOrders
        .filter((o) => o.status === ORDER_STATUS.PENDING)
        .sort((a, b) => new Date(a.createTime) - new Date(b.createTime)),
    // 制作中
    cookingOrders: (state) =>
      state.activeOrders
        .filter((o) => o.status === ORDER_STATUS.COOKING)
        .sort((a, b) => new Date(a.createTime) - new Date(b.createTime)),
    // 已上菜
    servedOrders: (state) =>
      state.activeOrders
        .filter((o) => o.status === ORDER_STATUS.SERVED)
        .sort((a, b) => new Date(a.createTime) - new Date(b.createTime)),

    // 各状态计数
    counts: (state) => {
      const c = { 1: 0, 2: 0, 3: 0, 4: 0, 5: 0 }
      state.activeOrders.forEach((o) => {
        if (c[o.status] != null) c[o.status]++
      })
      state.historyOrders.forEach((o) => {
        if (c[o.status] != null) c[o.status]++
      })
      return c
    },

    // WebSocket 是否已连接
    wsConnected: (state) => state.wsState === 'connected'
  },

  actions: {
    /** 加载活跃订单 */
    async fetchActive() {
      this.loading = true
      try {
        const list = await listOrders()
        this.activeOrders = list || []
      } finally {
        this.loading = false
      }
    },

    /** 加载历史订单(已完成 + 已取消) */
    async fetchHistory() {
      this.historyLoading = true
      try {
        // 分两次查:已完成 + 已取消,合并后按时间倒序
        const [finished, canceled] = await Promise.all([
          listOrders(ORDER_STATUS.FINISHED),
          listOrders(ORDER_STATUS.CANCELED)
        ])
        this.historyOrders = [...(finished || []), ...(canceled || [])].sort(
          (a, b) => new Date(b.createTime) - new Date(a.createTime)
        )
      } finally {
        this.historyLoading = false
      }
    },

    /** 变更订单状态 */
    async changeStatus(orderId, targetStatus) {
      await updateOrderStatus(orderId, targetStatus)
      // 乐观更新:本地立即移动/移除订单
      if (targetStatus === ORDER_STATUS.FINISHED || targetStatus === ORDER_STATUS.CANCELED) {
        // 终态:从活跃列表移除,插入历史列表头部
        const idx = this.activeOrders.findIndex((o) => o.id === orderId)
        if (idx !== -1) {
          const [order] = this.activeOrders.splice(idx, 1)
          order.status = targetStatus
          this.historyOrders.unshift(order)
        }
      } else {
        // 非终态:更新状态,留在活跃列表
        const order = this.activeOrders.find((o) => o.id === orderId)
        if (order) {
          order.status = targetStatus
        }
      }
    },

    /** 连接 WebSocket */
    connectWs() {
      this.wsState = 'connecting'
      orderWs.onMessage((msg) => this.handleWsMessage(msg))
      orderWs.connect()
    },

    /** 断开 WebSocket */
    disconnectWs() {
      orderWs.disconnect()
      this.wsState = 'disconnected'
    },

    /** 处理 WebSocket 消息 */
    handleWsMessage(msg) {
      switch (msg.type) {
        case 'WS_OPEN':
          this.wsState = 'connected'
          break
        case 'WS_CLOSE':
        case 'WS_ERROR':
          this.wsState = 'disconnected'
          break
        case 'WS_RECONNECTING':
          this.wsState = 'connecting'
          break
        case 'NEW_ORDER':
          this._onNewOrder(msg.data)
          break
        case 'STATUS_CHANGE':
          this._onStatusChange(msg.data)
          break
      }
    },

    // 收到新订单推送
    _onNewOrder(order) {
      // 避免重复(幂等)
      const exists = this.activeOrders.some((o) => o.id === order.id)
      if (!exists) {
        this.activeOrders.push(order)
      }
      // 加入提醒队列
      this.newOrderAlerts.push(order)
    },

    // 收到状态变更推送(可能是其他收银端操作的)
    _onStatusChange(data) {
      const { orderId, to } = data
      if (to === ORDER_STATUS.FINISHED || to === ORDER_STATUS.CANCELED) {
        // 终态:从活跃移到历史
        const idx = this.activeOrders.findIndex((o) => o.id === orderId)
        if (idx !== -1) {
          const [order] = this.activeOrders.splice(idx, 1)
          order.status = to
          // 避免历史列表重复
          if (!this.historyOrders.some((o) => o.id === orderId)) {
            this.historyOrders.unshift(order)
          }
        }
      } else {
        // 非终态:更新状态
        const order = this.activeOrders.find((o) => o.id === orderId)
        if (order) {
          order.status = to
        }
      }
    },

    /** 消费新订单提醒 */
    clearNewOrderAlerts() {
      this.newOrderAlerts = []
    }
  }
})
