import { defineStore } from 'pinia'

const STORAGE_KEY = 'cf_table_id'

export const useTableStore = defineStore('table', {
  state: () => ({
    tableId: null,
    tableName: null
  }),
  getters: {
    ready: (state) => state.tableId != null && !Number.isNaN(state.tableId)
  },
  actions: {
    /**
     * 小程序启动时解析桌号:
     * 1. 扫码进入 — scene 参数(需 decodeURIComponent,形如 "table=1")
     * 2. 普通进入 — 页面 onLoad options.query.table
     * 3. 回退 — 本地存储
     */
    resolveFromLaunch(launchOptions) {
      // scene 优先(扫码进入)
      if (launchOptions && launchOptions.query && launchOptions.query.scene) {
        const scene = decodeURIComponent(launchOptions.query.scene)
        const m = scene.match(/table=(\d+)/)
        if (m) {
          this.applyTable(Number(m[1]))
          return
        }
      }

      // 从 query 取(分享或内部跳转带参数)
      if (launchOptions && launchOptions.query && launchOptions.query.table) {
        this.applyTable(Number(launchOptions.query.table))
        return
      }

      // 本地存储兜底
      try {
        const saved = uni.getStorageSync(STORAGE_KEY)
        if (saved) {
          const data = JSON.parse(saved)
          if (data.tableId > 0) {
            this.tableId = data.tableId
            this.tableName = data.tableName || null
            return
          }
        }
      } catch {}
    },

    applyTable(id, name) {
      this.tableId = Number(id)
      this.tableName = name || null
      uni.setStorageSync(STORAGE_KEY, JSON.stringify({
        tableId: this.tableId,
        tableName: this.tableName
      }))
    },

    ensureTable() {
      if (!this.ready) {
        uni.showModal({
          title: '未识别到桌号',
          content: '请扫描桌面二维码重新进入点餐',
          showCancel: false
        })
        return false
      }
      return true
    }
  }
})
