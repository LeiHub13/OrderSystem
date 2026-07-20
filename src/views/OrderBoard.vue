<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import { useOrderStore } from '../store/order'
import { BOARD_COLUMNS, STATUS_TEXT, STATUS_TAG_TYPE, ORDER_STATUS } from '../constants/order'
import { formatMoney, priceText, formatTime } from '../utils/format'
import OrderCard from '../components/OrderCard.vue'
import OrderDetail from '../components/OrderDetail.vue'

const store = useOrderStore()

// 当前标签页
const activeTab = ref('board')

// 订单详情弹窗
const detailVisible = ref(false)
const detailOrder = ref(null)

// 新订单 id 集合(用于卡片高亮动画)
const newOrderIds = ref(new Set())

// 历史搜索
const historySearch = ref('')

// 各列的订单列表
const columnOrders = computed(() => ({
  1: store.pendingOrders,
  2: store.cookingOrders,
  3: store.servedOrders
}))

// 过滤后的历史订单
const filteredHistory = computed(() => {
  const kw = historySearch.value.trim()
  if (!kw) return store.historyOrders
  return store.historyOrders.filter(
    (o) =>
      o.orderNo?.includes(kw) ||
      o.tableName?.includes(kw)
  )
})

// 连接状态指示灯
const wsStatusType = computed(() => {
  switch (store.wsState) {
    case 'connected': return 'success'
    case 'connecting': return 'warning'
    default: return 'danger'
  }
})
const wsStatusText = computed(() => {
  switch (store.wsState) {
    case 'connected': return '已连接'
    case 'connecting': return '连接中'
    default: return '已断开'
  }
})

// 监听新订单提醒
watch(
  () => store.newOrderAlerts.length,
  (len) => {
    if (len === 0) return
    const alerts = store.newOrderAlerts
    for (const order of alerts) {
      // 高亮标记
      newOrderIds.value.add(order.id)
      // 5 秒后移除高亮
      setTimeout(() => {
        newOrderIds.value.delete(order.id)
      }, 5000)
      // 桌面通知
      ElNotification({
        title: '新订单来了',
        message: `${order.tableName} · ${priceText(order.totalAmount)} · ${order.orderNo}`,
        type: 'warning',
        duration: 5000,
        position: 'top-right'
      })
    }
    // 播放提示音
    playBeep()
    store.clearNewOrderAlerts()
  }
)

/** 播放提示音(Web Audio API 生成,无需音频文件) */
function playBeep() {
  try {
    const ctx = new (window.AudioContext || window.webkitAudioContext)()
    const osc = ctx.createOscillator()
    const gain = ctx.createGain()
    osc.connect(gain)
    gain.connect(ctx.destination)
    osc.frequency.value = 880
    osc.type = 'sine'
    gain.gain.setValueAtTime(0.3, ctx.currentTime)
    gain.gain.exponentialRampToValueAtTime(0.01, ctx.currentTime + 0.5)
    osc.start(ctx.currentTime)
    osc.stop(ctx.currentTime + 0.5)
  } catch (e) {
    // 浏览器不支持音频则静默
  }
}

/** 刷新订单列表 */
async function handleRefresh() {
  await store.fetchActive()
  if (activeTab.value === 'history') {
    await store.fetchHistory()
  }
  ElMessage.success('已刷新')
}

/** 状态变更操作 */
async function handleAction({ order, target }) {
  // 拒单(取消)需要二次确认
  if (target === ORDER_STATUS.CANCELED) {
    try {
      await ElMessageBox.confirm(
        `确认拒单?订单 ${order.orderNo}(${order.tableName})将被取消。`,
        '拒单确认',
        { type: 'warning', confirmButtonText: '确认拒单', cancelButtonText: '再想想' }
      )
    } catch {
      return // 用户取消
    }
  }

  try {
    await store.changeStatus(order.id, target)
    ElMessage.success(`已${STATUS_TEXT[target]}`)
    // 如果详情弹窗打开的是这个订单,且变为终态,关闭弹窗
    if (detailOrder.value?.id === order.id) {
      const terminal = [ORDER_STATUS.FINISHED, ORDER_STATUS.CANCELED]
      if (terminal.includes(target)) {
        detailVisible.value = false
      } else {
        // 更新弹窗内的订单状态
        detailOrder.value = { ...detailOrder.value, status: target, statusDesc: STATUS_TEXT[target] }
      }
    }
  } catch (e) {
    // 错误已在拦截器提示;失败后刷新列表保证数据一致
    store.fetchActive()
  }
}

/** 打开详情 */
function openDetail(order) {
  detailOrder.value = order
  detailVisible.value = true
}

/** 切换到历史标签页时加载 */
watch(activeTab, (tab) => {
  if (tab === 'history' && store.historyOrders.length === 0) {
    store.fetchHistory()
  }
})

// 生命周期
let refreshTimer = null

onMounted(async () => {
  // 加载活跃订单
  await store.fetchActive()
  // 连接 WebSocket
  store.connectWs()
  // 兜底轮询:每 30 秒刷新一次活跃订单(防止 WS 消息丢失)
  refreshTimer = setInterval(() => {
    if (store.wsState !== 'connected') {
      store.fetchActive()
    }
  }, 30000)
})

onUnmounted(() => {
  if (refreshTimer) clearInterval(refreshTimer)
  store.disconnectWs()
})

// 格式化工具暴露给模板
const _formatTime = formatTime
const _priceText = priceText
</script>

<template>
  <div class="order-board">
    <!-- 顶部工具栏 -->
    <header class="toolbar">
      <div class="toolbar-left">
        <h1 class="title">收银端 · 订单处理台</h1>
        <el-tag :type="wsStatusType" effect="dark" size="small" class="ws-tag">
          <el-icon class="ws-icon"><Connection /></el-icon>
          {{ wsStatusText }}
        </el-tag>
      </div>
      <div class="toolbar-right">
        <!-- 统计数字 -->
        <div class="stats">
          <div class="stat-item stat-pending">
            <span class="stat-num">{{ store.counts[1] }}</span>
            <span class="stat-label">待接单</span>
          </div>
          <div class="stat-item stat-cooking">
            <span class="stat-num">{{ store.counts[2] }}</span>
            <span class="stat-label">制作中</span>
          </div>
          <div class="stat-item stat-served">
            <span class="stat-num">{{ store.counts[3] }}</span>
            <span class="stat-label">已上菜</span>
          </div>
        </div>
        <el-button :icon="'Refresh'" @click="handleRefresh" :loading="store.loading">
          刷新
        </el-button>
      </div>
    </header>

    <!-- 标签页切换 -->
    <el-tabs v-model="activeTab" class="board-tabs">
      <el-tab-pane label="活跃订单" name="board">
        <!-- 看板:三列分栏 -->
        <div v-loading="store.loading" class="kanban">
          <div
            v-for="col in BOARD_COLUMNS"
            :key="col.code"
            class="kanban-column"
          >
            <!-- 列头 -->
            <div class="column-header">
              <div class="column-title">
                <span class="title-text" :class="`status-color-${col.code}`">{{ col.title }}</span>
                <el-badge :value="columnOrders[col.code].length" :max="99" class="column-badge">
                  <el-icon class="count-icon"><Document /></el-icon>
                </el-badge>
              </div>
              <span class="column-desc">{{ col.desc }}</span>
            </div>
            <!-- 列内容 -->
            <div class="column-body">
              <el-empty
                v-if="columnOrders[col.code].length === 0"
                description="暂无订单"
                :image-size="60"
              />
              <OrderCard
                v-for="order in columnOrders[col.code]"
                :key="order.id"
                :order="order"
                :is-new="newOrderIds.has(order.id)"
                @action="handleAction"
                @view-detail="openDetail"
              />
            </div>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="历史订单" name="history">
        <div class="history-wrap">
          <div class="history-toolbar">
            <el-input
              v-model="historySearch"
              placeholder="搜索订单号或桌号"
              :prefix-icon="'Search'"
              clearable
              style="width: 240px"
            />
            <el-button :icon="'Refresh'" @click="store.fetchHistory()" :loading="store.historyLoading">
              刷新历史
            </el-button>
          </div>
          <el-table
            v-loading="store.historyLoading"
            :data="filteredHistory"
            border
            stripe
            height="calc(100vh - 240px)"
            style="width: 100%"
          >
            <el-table-column label="订单号" prop="orderNo" width="200" fixed />
            <el-table-column label="桌号" prop="tableName" width="120" />
            <el-table-column label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="STATUS_TAG_TYPE[row.status]" size="small">
                  {{ row.statusDesc || STATUS_TEXT[row.status] }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="金额" width="120" align="right">
              <template #default="{ row }">
                <span class="amount-text">{{ _priceText(row.totalAmount) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="菜品数" width="100" align="center">
              <template #default="{ row }">
                {{ (row.items || []).length }} 种 / {{
                  (row.items || []).reduce((s, i) => s + i.quantity, 0)
                }} 份
              </template>
            </el-table-column>
            <el-table-column label="下单时间" width="160">
              <template #default="{ row }">{{ _formatTime(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="备注" prop="remark" min-width="150" show-overflow-tooltip />
            <el-table-column label="操作" width="100" fixed="right" align="center">
              <template #default="{ row }">
                <el-button size="small" text type="primary" @click="openDetail(row)">
                  详情
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 订单详情弹窗 -->
    <OrderDetail
      v-model="detailVisible"
      :order="detailOrder"
      @action="handleAction"
    />
  </div>
</template>

<style scoped>
.order-board {
  height: 100vh;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 顶部工具栏 */
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  height: 56px;
  background: #fff;
  border-bottom: 1px solid var(--border-color);
  flex-shrink: 0;
}
.toolbar-left {
  display: flex;
  align-items: center;
  gap: 12px;
}
.title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
}
.ws-tag {
  display: flex;
  align-items: center;
  gap: 4px;
}
.ws-icon {
  margin-right: 2px;
}
.toolbar-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

/* 统计数字 */
.stats {
  display: flex;
  gap: 16px;
}
.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 2px 12px;
  border-radius: 6px;
  min-width: 64px;
}
.stat-num {
  font-size: 20px;
  font-weight: 700;
  line-height: 1.2;
}
.stat-label {
  font-size: 11px;
  color: var(--text-secondary);
}
.stat-pending .stat-num { color: #f56c6c; }
.stat-cooking .stat-num { color: #e6a23c; }
.stat-served .stat-num { color: #409eff; }

/* 标签页 */
.board-tabs {
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}
.board-tabs :deep(.el-tabs__header) {
  margin: 0;
  padding: 0 20px;
  background: #fff;
  border-bottom: 1px solid var(--border-color);
}
.board-tabs :deep(.el-tabs__content) {
  flex: 1;
  overflow: hidden;
}
.board-tabs :deep(.el-tab-pane) {
  height: 100%;
}

/* 看板 */
.kanban {
  display: flex;
  gap: 12px;
  height: 100%;
  padding: 12px;
  overflow: hidden;
}
.kanban-column {
  flex: 1;
  min-width: 280px;
  background: var(--column-bg);
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid var(--border-color);
}
.column-header {
  padding: 12px 14px;
  border-bottom: 1px solid var(--border-color);
  flex-shrink: 0;
}
.column-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.title-text {
  font-size: 15px;
  font-weight: 600;
}
.status-color-1 { color: #f56c6c; }
.status-color-2 { color: #e6a23c; }
.status-color-3 { color: #409eff; }
.column-badge {
  margin-right: 0;
}
.count-icon {
  font-size: 16px;
  color: var(--text-placeholder);
}
.column-desc {
  font-size: 12px;
  color: var(--text-placeholder);
  display: block;
  margin-top: 4px;
}
.column-body {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
}

/* 历史订单 */
.history-wrap {
  padding: 16px 20px;
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.history-toolbar {
  display: flex;
  gap: 12px;
  align-items: center;
}
.amount-text {
  color: #f56c6c;
  font-weight: 600;
}
</style>
