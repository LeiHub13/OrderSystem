<template>
  <view class="dish-card">
    <view class="thumb">
      <image v-if="dish.image" :src="dish.image" mode="aspectFill" class="thumb-img" />
      <text v-else class="thumb-ph">{{ dish.name?.slice(0, 1) }}</text>
    </view>
    <view class="info">
      <text class="name">{{ dish.name }}</text>
      <text class="desc">{{ dish.description || '现做美味' }}</text>
      <view class="price-row">
        <text class="price"><text class="sym">¥</text>{{ formatMoney(dish.price) }}</text>
      </view>
    </view>
    <view class="action">
      <view v-if="qty > 0" class="stepper">
        <view class="btn minus" @tap="onMinus"><text class="btn-text">−</text></view>
        <text class="num">{{ qty }}</text>
        <view class="btn add" @tap="onAdd"><text class="btn-text">+</text></view>
      </view>
      <view v-else class="add-circle" @tap="onAdd"><text class="add-text">+</text></view>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'
import { useCartStore } from '../store/cart'
import { formatMoney } from '../utils/format'

const props = defineProps({ dish: { type: Object, required: true } })
const emit = defineEmits(['add'])
const cart = useCartStore()
const qty = computed(() => cart.getQuantity(props.dish.id))

function onAdd() { cart.add(props.dish); emit('add') }
function onMinus() { cart.decrease(props.dish.id) }
</script>

<style scoped>
.dish-card {
  display: flex;
  gap: 10px;
  padding: 12px;
  background: #fff;
  border-radius: 12px;
}
.thumb {
  flex: 0 0 84px;
  width: 84px;
  height: 84px;
  border-radius: 10px;
  overflow: hidden;
  background: #ffe3d6;
}
.thumb-img { width: 100%; height: 100%; }
.thumb-ph {
  width: 100%; height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30px;
  font-weight: 600;
  color: #ff5b2e;
}
.info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.name {
  font-size: 15px;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.desc {
  font-size: 12px;
  color: #8c8c8c;
  margin-top: 2px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.price-row { margin-top: 6px; }
.price { color: #ff5b2e; font-size: 16px; font-weight: 700; }
.sym { font-size: 12px; margin-right: 1px; }
.action { align-self: flex-end; }
.add-circle {
  width: 28px; height: 28px;
  border-radius: 50%;
  background: #ff5b2e;
  display: flex;
  align-items: center;
  justify-content: center;
}
.add-text { color: #fff; font-size: 20px; font-weight: 700; line-height: 1; }
.stepper { display: flex; align-items: center; gap: 8px; }
.btn {
  width: 24px; height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}
.btn.minus { background: #fff; border: 1px solid #ff5b2e; }
.btn.add { background: #ff5b2e; }
.btn-text { font-size: 16px; font-weight: 700; line-height: 1; color: #ff5b2e; }
.btn.add .btn-text { color: #fff; }
.num { min-width: 16px; text-align: center; font-size: 14px; font-weight: 600; }
</style>
