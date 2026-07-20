<template>
  <view class="cart-bar">
    <view class="left" @tap="onCart">
      <view class="cart-icon" :class="{ active: !empty }">
        <text class="icon-text">{{ empty ? '🛒' : '🛒' }}</text>
        <view v-if="count > 0" class="badge"><text class="badge-text">{{ count }}</text></view>
      </view>
      <view class="total">
        <text v-if="!empty" class="price"><text class="sym">¥</text>{{ formatMoney(total) }}</text>
        <text v-else class="placeholder">购物车是空的</text>
      </view>
    </view>
    <view class="checkout" :class="{ disabled: empty }" @tap="empty ? null : onCheckout()">
      <text class="checkout-text">去结算</text>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'
import { useCartStore } from '../store/cart'
import { formatMoney } from '../utils/format'

const cart = useCartStore()
const count = computed(() => cart.count)
const total = computed(() => cart.totalAmount)
const empty = computed(() => cart.isEmpty)
const emit = defineEmits(['checkout', 'open-cart'])

function onCart() { if (!empty.value) emit('open-cart') }
function onCheckout() { emit('checkout') }
</script>

<style scoped>
.cart-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 12px;
  height: 56px;
  background: #2b2b2b;
}
.left {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12px;
}
.cart-icon {
  position: relative;
  width: 46px; height: 46px;
  border-radius: 50%;
  background: #3d3d3d;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.cart-icon.active { background: #ff5b2e; }
.icon-text { font-size: 20px; }
.badge {
  position: absolute;
  top: -2px; right: -2px;
  min-width: 18px; height: 18px;
  padding: 0 4px;
  border-radius: 9px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}
.badge-text { font-size: 11px; font-weight: 700; color: #ff5b2e; }
.total { font-size: 18px; font-weight: 700; }
.price { color: #fff; }
.sym { font-size: 13px; margin-right: 1px; }
.placeholder { font-size: 13px; color: #999; font-weight: 400; }
.checkout {
  height: 40px; padding: 0 22px;
  border-radius: 20px;
  background: #ff5b2e;
  display: flex;
  align-items: center;
}
.checkout.disabled { background: #5a5a5a; }
.checkout-text { font-size: 15px; font-weight: 600; color: #fff; }
</style>
