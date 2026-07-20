/**
 * 订单 WebSocket 客户端 —— 收银端实时接单通道
 *
 * 连接地址: ws://host:port/ws/orders (dev 环境通过 Vite 代理)
 * 消息格式:
 *   - 新订单:   { type: "NEW_ORDER",     data: OrderVO }
 *   - 状态变更: { type: "STATUS_CHANGE", data: { orderId, from, to, toDesc } }
 *
 * 特性:自动重连(指数退避,最多 5 次)
 */

class OrderWebSocket {
  constructor() {
    this.ws = null
    // dev 环境走 Vite 代理(ws://localhost:5175/ws/orders → 后端 8080)
    const proto = location.protocol === 'https:' ? 'wss:' : 'ws:'
    this.url = `${proto}//${location.host}/ws/orders`
    this.callback = null
    this.reconnectCount = 0
    this.maxReconnect = 5
    this.reconnectTimer = null
    this.manuallyClosed = false
  }

  onMessage(cb) {
    this.callback = cb
  }

  connect() {
    if (
      this.ws &&
      (this.ws.readyState === WebSocket.OPEN ||
        this.ws.readyState === WebSocket.CONNECTING)
    ) {
      return
    }
    this.manuallyClosed = false
    this.ws = new WebSocket(this.url)

    this.ws.onopen = () => {
      this.reconnectCount = 0
      this.callback?.({ type: 'WS_OPEN' })
    }

    this.ws.onmessage = (event) => {
      try {
        const msg = JSON.parse(event.data)
        this.callback?.(msg)
      } catch (e) {
        console.warn('[WS] 消息解析失败:', e)
      }
    }

    this.ws.onerror = () => {
      this.callback?.({ type: 'WS_ERROR' })
    }

    this.ws.onclose = () => {
      this.callback?.({ type: 'WS_CLOSE' })
      if (!this.manuallyClosed) {
        this.scheduleReconnect()
      }
    }
  }

  scheduleReconnect() {
    if (this.reconnectCount >= this.maxReconnect) {
      this.callback?.({ type: 'WS_RECONNECT_FAILED' })
      return
    }
    this.reconnectCount++
    // 指数退避: 1s, 2s, 4s, 8s, 16s
    const delay = Math.pow(2, this.reconnectCount - 1) * 1000
    this.reconnectTimer = setTimeout(() => {
      this.callback?.({ type: 'WS_RECONNECTING', attempt: this.reconnectCount })
      this.connect()
    }, delay)
  }

  disconnect() {
    this.manuallyClosed = true
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
    if (this.ws) {
      this.ws.close()
      this.ws = null
    }
  }

  get readyState() {
    return this.ws ? this.ws.readyState : WebSocket.CLOSED
  }
}

export const orderWs = new OrderWebSocket()
