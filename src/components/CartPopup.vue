<template>
  <view class="cart-popup-mask" v-if="show" @tap="close">
    <view class="cart-popup" @tap.stop>
      <view class="head">
        <text class="title">已选菜品</text>
        <text v-if="!cart.isEmpty" class="clear" @tap="onClear">清空</text>
      </view>

      <scroll-view class="list" scroll-y>
        <view v-if="cart.isEmpty" class="empty-box">
          <text class="empty-text">还没选菜品</text>
        </view>
        <view v-else>
          <view v-for="item in items" :key="item.dishId" class="row">
            <text class="name">{{ item.name }}</text>
            <view class="right">
              <text class="subtotal">¥{{ formatMoney(item.price * item.quantity) }}</text>
              <view class="stepper">
                <view class="btn minus" @tap="emit('minus', item.dishId)">
                  <text class="btn-t">−</text>
                </view>
                <text class="num">{{ item.quantity }}</text>
                <view class="btn add" @tap="emit('add', item.dishId)">
                  <text class="btn-t" style="color:#fff">+</text>
                </view>
              </view>
            </view>
          </view>
        </view>
      </scroll-view>

      <view v-if="!cart.isEmpty" class="foot">
        <view class="foot-left">
          <text class="total-label">合计</text>
          <text class="total-price">¥{{ formatMoney(total) }}</text>
        </view>
        <view class="checkout-btn" @tap="onCheckout">
          <text class="checkout-txt">去结算</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'
import { useCartStore } from '../store/cart'
import { formatMoney } from '../utils/format'

const props = defineProps({ show: { type: Boolean, default: false } })
const emit = defineEmits(['update:show', 'checkout', 'add', 'minus'])
const cart = useCartStore()
const items = computed(() => cart.items)
const total = computed(() => cart.totalAmount)

function close() { emit('update:show', false) }
function onCheckout() { close(); emit('checkout') }
function onClear() {
  uni.showModal({
    title: '清空购物车',
    content: '确定要清空已选菜品吗?',
    success(res) { if (res.confirm) cart.clear() }
  })
}
</script>

<style scoped>
.cart-popup-mask {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.5);
  z-index: 100;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
}
.cart-popup {
  background: #fff;
  border-radius: 16px 16px 0 0;
  max-height: 60vh;
  display: flex;
  flex-direction: column;
}
.head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px 8px;
}
.title { font-size: 15px; font-weight: 600; }
.clear { font-size: 13px; color: #8c8c8c; }
.list { flex: 1; overflow-y: auto; padding: 0 16px; max-height: 40vh; }
.empty-box { display: flex; align-items: center; justify-content: center; padding: 40px 0; }
.empty-text { font-size: 14px; color: #8c8c8c; }
.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}
.name { flex: 1; font-size: 14px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; padding-right: 8px; }
.right { display: flex; align-items: center; gap: 12px; }
.subtotal { font-size: 14px; font-weight: 600; }
.stepper { display: flex; align-items: center; gap: 10px; }
.btn {
  width: 24px; height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}
.btn.minus { background: #fff; border: 1px solid #ff5b2e; }
.btn.add { background: #ff5b2e; }
.btn-t { font-size: 16px; font-weight: 700; color: #ff5b2e; line-height: 1; }
.num { min-width: 16px; text-align: center; font-size: 14px; font-weight: 600; }
.foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-top: 1px solid #f0f0f0;
}
.foot-left { display: flex; align-items: baseline; gap: 8px; }
.total-label { font-size: 13px; color: #595959; }
.total-price { font-size: 20px; font-weight: 700; color: #ff5b2e; }
.checkout-btn {
  height: 38px; padding: 0 24px;
  border-radius: 19px;
  background: #ff5b2e;
  display: flex;
  align-items: center;
}
.checkout-txt { font-size: 15px; font-weight: 600; color: #fff; }
</style>
