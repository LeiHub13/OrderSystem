<template>
  <view class="page">
    <view class="content">
      <view v-if="loading" class="center">
        <text class="loading-txt">加载中…</text>
      </view>

      <view v-else-if="!order" class="center">
        <text class="err-txt">订单不存在</text>
        <view class="btn" @tap="goMenu"><text class="btn-t">去点餐</text></view>
      </view>

      <template v-else>
        <!-- 状态头 -->
        <view class="status-head" :class="{ canceled: canceled }">
          <text class="s-title">{{ statusText }}</text>
          <text class="s-desc" v-if="canceled">订单已取消</text>
          <text class="s-desc" v-else-if="finished">感谢惠顾,欢迎下次光临</text>
          <text class="s-desc" v-else>商家正在处理你的订单…</text>
        </view>

        <!-- 进度步骤(取消态不展示) -->
        <view v-if="!canceled" class="steps-card">
          <view class="steps">
            <view v-for="(s, idx) in STATUS_STEPS" :key="s.code" class="step">
              <view class="step-circle" :class="{
                finish: idx < activeStep,
                active: idx === activeStep && !finished,
                done: finished || idx < activeStep
              }">
                <text v-if="finished || idx < activeStep" class="step-check">✓</text>
                <text v-else class="step-num">{{ idx+1 }}</text>
              </view>
              <text class="step-title" :class="{ muted: idx > activeStep && !finished }">{{ s.title }}</text>
              <text class="step-desc" :class="{ muted: idx > activeStep && !finished }">{{ s.desc }}</text>
              <view v-if="idx < STATUS_STEPS.length - 1" class="step-line" :class="{ active: finished || idx < activeStep }"></view>
            </view>
          </view>
        </view>

        <!-- 订单明细 -->
        <view class="card">
          <view class="card-head"><text>订单明细</text></view>
          <view v-for="it in order.items" :key="it.id" class="item">
            <text class="i-name">{{ it.dishName }}</text>
            <view class="i-mid">
              <text class="i-unit">¥{{ formatMoney(it.price) }}</text>
              <text class="i-qty">× {{ it.quantity }}</text>
            </view>
            <text class="i-sub">¥{{ formatMoney(it.subtotal) }}</text>
          </view>
          <view class="total-row">
            <text>合计</text>
            <text class="total-price">¥{{ formatMoney(order.totalAmount) }}</text>
          </view>
        </view>

        <!-- 订单信息 -->
        <view class="card info-card">
          <view class="card-head"><text>订单信息</text></view>
          <view class="info-row">
            <text class="k">订单号</text>
            <text class="v mono">{{ order.orderNo }}</text>
          </view>
          <view class="info-row">
            <text class="k">桌台</text>
            <text class="v">{{ order.tableName }}</text>
          </view>
          <view class="info-row">
            <text class="k">下单时间</text>
            <text class="v">{{ formatTime(order.createTime) }}</text>
          </view>
          <view v-if="order.remark" class="info-row">
            <text class="k">备注</text>
            <text class="v">{{ order.remark }}</text>
          </view>
        </view>

        <!-- 操作 -->
        <view class="actions">
          <view v-if="!terminal" class="btn outline" @tap="goMenu">
            <text class="btn-o">继续加菜</text>
          </view>
          <view v-else class="btn primary" @tap="goMenu">
            <text class="btn-p">再来一单</text>
          </view>
        </view>

        <view class="tip">
          <text v-if="!terminal">订单状态自动刷新,无需手动操作</text>
          <text v-else>订单已结束</text>
        </view>
      </template>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { getOrder } from '../../api/order'
import { useTableStore } from '../../store/table'
import {
  ORDER_STATUS,
  STATUS_STEPS,
  STATUS_TEXT,
  isTerminal
} from '../../constants/order'
import { formatMoney, formatTime } from '../../utils/format'

const tableStore = useTableStore()

// 从 query 取 orderNo
const pages = getCurrentPages()
const currentPage = pages[pages.length - 1]
const orderNo = currentPage?.options?.orderNo || ''

const loading = ref(true)
const order = ref(null)
let pollTimer = null
let socketTask = null
let destroyed = false

const status = computed(() => order.value?.status)
const statusText = computed(() => STATUS_TEXT[status.value] || '未知')
const canceled = computed(() => status.value === ORDER_STATUS.CANCELED)
const finished = computed(() => status.value === ORDER_STATUS.FINISHED)
const terminal = computed(() => isTerminal(status.value))

const activeStep = computed(() => {
  if (canceled.value) return 0
  const idx = STATUS_STEPS.findIndex((s) => s.code === status.value)
  return finished.value ? STATUS_STEPS.length : Math.max(0, idx)
})

async function fetchOrder() {
  try {
    const data = await getOrder(orderNo)
    if (destroyed) return
    order.value = data
    if (isTerminal(data.status)) { stopPolling(); closeSocket() }
  } catch (e) {}
  loading.value = false
}

function startPolling() {
  stopPolling()
  pollTimer = setInterval(() => {
    if (terminal.value) { stopPolling(); return }
    fetchOrder()
  }, 4000)
}
function stopPolling() {
  if (pollTimer) { clearInterval(pollTimer); pollTimer = null }
}

function connectSocket() {
  if (socketTask) return
  socketTask = uni.connectSocket({
    url: 'ws://localhost:8080/ws/orders',
    success() {}
  })
  socketTask.onMessage((res) => {
    try {
      const msg = JSON.parse(res.data)
      if (msg?.type === 'STATUS_CHANGE' && msg?.data && order.value) {
        const d = msg.data
        if (Number(d.orderId) === Number(order.value.id)) {
          order.value = { ...order.value, status: d.to, statusDesc: d.toDesc || STATUS_TEXT[d.to] }
          if (isTerminal(d.to)) { stopPolling(); closeSocket() }
        }
      }
    } catch {}
  })
  socketTask.onClose(() => { socketTask = null })
  socketTask.onError(() => { socketTask = null })
}
function closeSocket() {
  if (socketTask) { try { socketTask.close() } catch {}; socketTask = null }
}

function goMenu() {
  uni.redirectTo({ url: '/pages/menu/menu' })
}

onMounted(async () => {
  await fetchOrder()
  if (!terminal.value) { startPolling(); connectSocket() }
})
onUnmounted(() => {
  destroyed = true
  stopPolling()
  closeSocket()
})
</script>

<style scoped>
.page { min-height: 100vh; background: #f6f7f9; }
.content { padding: 12px 12px 24px; }
.center { display: flex; flex-direction: column; align-items: center; padding: 60px 0; gap: 12px; }
.loading-txt, .err-txt { font-size: 14px; color: #8c8c8c; }

.status-head {
  background: #ff5b2e;
  color: #fff;
  border-radius: 14px;
  padding: 18px 16px;
  margin-bottom: 10px;
}
.status-head.canceled { background: #8a8a8a; }
.s-title { font-size: 20px; font-weight: 700; display: block; }
.s-desc { font-size: 12px; opacity: 0.9; margin-top: 4px; display: block; }

.steps-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px 8px;
  margin-bottom: 10px;
}
.steps { display: flex; }
.step {
  flex: 1;
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}
.step-circle {
  width: 24px; height: 24px;
  border-radius: 50%;
  border: 2px solid #d3d1c7;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1;
  background: #fff;
}
.step-circle.finish, .step-circle.done { border-color: #ff5b2e; background: #ff5b2e; }
.step-circle.active { border-color: #ff5b2e; background: #fff; }
.step-check { color: #fff; font-size: 12px; font-weight: 700; }
.step-num { color: #8c8c8c; font-size: 12px; font-weight: 600; }
.step-circle.active .step-num { color: #ff5b2e; }
.step-title { font-size: 12px; font-weight: 600; margin-top: 6px; }
.step-desc { font-size: 10px; color: #8c8c8c; margin-top: 2px; }
.step-title.muted, .step-desc.muted { color: #d3d1c7; }
.step-line {
  position: absolute;
  top: 12px;
  left: 50%;
  width: 100%;
  height: 2px;
  background: #d3d1c7;
  z-index: 0;
}
.step-line.active { background: #ff5b2e; }

.card {
  background: #fff;
  border-radius: 12px;
  padding: 14px;
  margin-bottom: 10px;
}
.card-head { font-size: 14px; font-weight: 600; margin-bottom: 8px; }

.item { display: flex; align-items: center; padding: 9px 0; border-bottom: 1px solid #f0f0f0; }
.item:last-child { border-bottom: none; }
.i-name { flex: 1; font-size: 14px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; padding-right: 8px; }
.i-mid { display: flex; align-items: center; gap: 8px; margin-right: 14px; }
.i-unit { font-size: 12px; color: #8c8c8c; }
.i-qty { font-size: 12px; color: #8c8c8c; }
.i-sub { font-size: 14px; font-weight: 600; min-width: 64px; text-align: right; }
.total-row {
  display: flex; align-items: center; justify-content: space-between;
  padding-top: 12px; margin-top: 4px;
  border-top: 1px dashed #f0f0f0;
}
.total-price { font-size: 20px; font-weight: 700; color: #ff5b2e; }

.info-row { display: flex; align-items: flex-start; padding: 7px 0; font-size: 13px; }
.info-row .k { flex: 0 0 72px; color: #8c8c8c; }
.info-row .v { flex: 1; color: #1f1f1f; word-break: break-all; }
.mono { font-family: Courier, monospace; letter-spacing: 0.3px; }

.actions { margin-top: 16px; display: flex; justify-content: center; }
.btn {
  padding: 10px 40px;
  border-radius: 22px;
  display: flex;
  align-items: center;
}
.btn.outline { border: 1px solid #ff5b2e; }
.btn.primary { background: #ff5b2e; }
.btn-t { font-size: 14px; font-weight: 600; color: #fff; }
.btn-o { font-size: 14px; font-weight: 600; color: #ff5b2e; }
.btn-p { font-size: 14px; font-weight: 600; color: #fff; }
.tip { text-align: center; font-size: 12px; color: #8c8c8c; margin-top: 14px; }
</style>
