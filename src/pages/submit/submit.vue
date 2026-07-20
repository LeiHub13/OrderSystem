<template>
  <view class="page">
    <view class="content">
      <!-- 桌号 -->
      <view class="card table-card">
        <text class="t-icon">TABLE</text>
        <view class="t-info">
          <text class="t-label">用餐桌号</text>
          <text class="t-value">{{ tableId }}号桌</text>
        </view>
      </view>

      <!-- 菜品明细 -->
      <view class="card">
        <view class="card-head">
          <text class="head-title">已选菜品</text>
          <text class="head-count">{{ cart.count }} 件</text>
        </view>
        <view v-for="item in items" :key="item.dishId" class="item">
          <text class="i-name">{{ item.name }}</text>
          <view class="i-mid">
            <text class="i-unit">¥{{ formatMoney(item.price) }}</text>
            <text class="i-qty">× {{ item.quantity }}</text>
          </view>
          <text class="i-sub">¥{{ formatMoney(item.price * item.quantity) }}</text>
        </view>
      </view>

      <!-- 备注 -->
      <view class="card">
        <view class="card-head">
          <text class="head-title">订单备注</text>
        </view>
        <textarea
          v-model="remark"
          class="remark-input"
          placeholder="口味偏好、忌口、加急等(选填)"
          maxlength="200"
        />
        <text class="remark-count">{{ remark.length }}/200</text>
      </view>

      <!-- 合计 -->
      <view class="card sum-card">
        <view class="sum-row">
          <text>菜品合计</text>
          <text class="sum-price">¥{{ formatMoney(total) }}</text>
        </view>
        <view class="sum-row">
          <text class="muted">桌台</text>
          <text class="muted">{{ tableId }}号桌</text>
        </view>
      </view>
    </view>

    <!-- 底部提交 -->
    <view class="footer">
      <view class="f-total">
        <text class="label">合计</text>
        <text class="big-price">¥{{ formatMoney(total) }}</text>
      </view>
      <view class="submit-btn" :class="{ disabled: submitting }" @tap="onSubmit">
        <text class="submit-txt">{{ submitting ? '提交中…' : '提交订单' }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { createOrder } from '../../api/order'
import { useTableStore } from '../../store/table'
import { useCartStore } from '../../store/cart'
import { formatMoney } from '../../utils/format'

const tableStore = useTableStore()
const cart = useCartStore()
const items = computed(() => cart.items)
const total = computed(() => cart.totalAmount)
const tableId = computed(() => tableStore.tableId)

const remark = ref('')
const submitting = ref(false)
let lastSubmit = 0

async function onSubmit() {
  if (submitting.value) return
  const now = Date.now()
  if (now - lastSubmit < 1500) return
  lastSubmit = now
  if (!tableStore.ensureTable()) return
  if (cart.isEmpty) {
    uni.showToast({ title: '请先选择菜品', icon: 'none' })
    return
  }
  submitting.value = true
  try {
    const order = await createOrder({
      tableId: tableId.value,
      items: cart.payload,
      remark: remark.value.trim()
    })
    cart.clear()
    uni.showToast({ title: '下单成功', icon: 'success', duration: 800 })
    uni.redirectTo({ url: '/pages/order-detail/order-detail?orderNo=' + order.orderNo })
  } catch (e) {
    // 错误提示已由 request 拦截
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.page { min-height: 100vh; display: flex; flex-direction: column; background: #f6f7f9; }
.content { flex: 1; overflow-y: auto; padding: 12px; }
.card {
  background: #fff;
  border-radius: 12px;
  padding: 14px;
  margin-bottom: 10px;
}
.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}
.head-title { font-size: 14px; font-weight: 600; }
.head-count { font-size: 12px; color: #8c8c8c; }

.table-card { display: flex; align-items: center; gap: 12px; }
.t-icon {
  font-size: 12px; font-weight: 700; color: #ff5b2e;
  width: 44px; height: 44px;
  background: #fff2ec;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}
.t-label { font-size: 12px; color: #8c8c8c; display: block; }
.t-value { font-size: 16px; font-weight: 700; display: block; margin-top: 2px; }

.item {
  display: flex;
  align-items: center;
  padding: 9px 0;
  border-bottom: 1px solid #f0f0f0;
}
.item:last-child { border-bottom: none; }
.i-name {
  flex: 1;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.i-mid { display: flex; align-items: center; gap: 8px; margin-right: 14px; }
.i-unit { font-size: 12px; color: #8c8c8c; }
.i-qty { font-size: 12px; color: #8c8c8c; }
.i-sub { font-size: 14px; font-weight: 600; min-width: 64px; text-align: right; }

.remark-input {
  width: 100%;
  min-height: 60px;
  font-size: 14px;
  padding: 8px;
  box-sizing: border-box;
  background: #f6f7f9;
  border-radius: 8px;
}
.remark-count { font-size: 11px; color: #8c8c8c; text-align: right; display: block; margin-top: 4px; }

.sum-card .sum-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 4px 0;
  font-size: 14px;
}
.sum-price { font-weight: 600; }
.muted { color: #8c8c8c; font-size: 13px; }

.footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 14px;
  background: #fff;
  border-top: 1px solid #f0f0f0;
}
.f-total { display: flex; align-items: baseline; gap: 8px; }
.label { font-size: 13px; color: #595959; }
.big-price { font-size: 22px; font-weight: 700; color: #ff5b2e; }
.submit-btn {
  height: 42px; padding: 0 32px;
  border-radius: 21px;
  background: #ff5b2e;
  display: flex;
  align-items: center;
}
.submit-btn.disabled { background: #ffb79c; }
.submit-txt { font-size: 15px; font-weight: 600; color: #fff; }
</style>
