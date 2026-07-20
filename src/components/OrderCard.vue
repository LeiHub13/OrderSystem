<script setup>
import { computed } from 'vue'
import { STATUS_TEXT, STATUS_TAG_TYPE, NEXT_ACTIONS } from '../constants/order'
import { formatMoney, priceText, timeAgo, formatTime } from '../utils/format'

const props = defineProps({
  order: {
    type: Object,
    required: true
  },
  isNew: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['action', 'view-detail'])

// 当前状态可执行的操作列表
const actions = computed(() => NEXT_ACTIONS[props.order.status] || [])

// 菜品数量总计
const totalQty = computed(() =>
  (props.order.items || []).reduce((sum, item) => sum + item.quantity, 0)
)
</script>

<template>
  <div
    class="order-card"
    :class="{ 'order-card-new': isNew }"
    @click="emit('view-detail', order)"
  >
    <!-- 卡片头部:订单号 + 状态标签 -->
    <div class="card-header">
      <span class="order-no">{{ order.orderNo }}</span>
      <el-tag :type="STATUS_TAG_TYPE[order.status]" size="small" effect="dark">
        {{ order.statusDesc || STATUS_TEXT[order.status] }}
      </el-tag>
    </div>

    <!-- 桌号 + 时间 -->
    <div class="card-meta">
      <span class="table-name">
        <el-icon><Location /></el-icon>
        {{ order.tableName }}
      </span>
      <span class="time">{{ timeAgo(order.createTime) }}</span>
    </div>

    <!-- 菜品摘要(最多显示 3 条) -->
    <div class="dish-list">
      <div
        v-for="(item, idx) in (order.items || []).slice(0, 3)"
        :key="item.id || idx"
        class="dish-item"
      >
        <span class="dish-name">{{ item.dishName }}</span>
        <span class="dish-qty">x{{ item.quantity }}</span>
        <span class="dish-price">{{ priceText(item.subtotal) }}</span>
      </div>
      <div v-if="(order.items || []).length > 3" class="dish-more">
        等 {{ order.items.length }} 件商品(共 {{ totalQty }} 份)
      </div>
      <div v-if="(order.items || []).length > 0 && (order.items || []).length <= 3" class="dish-total-hint">
        共 {{ totalQty }} 份
      </div>
    </div>

    <!-- 备注(有则显示) -->
    <div v-if="order.remark" class="remark">
      <el-icon><ChatDotRound /></el-icon>
      <span>{{ order.remark }}</span>
    </div>

    <!-- 卡片底部:金额 + 操作按钮 -->
    <div class="card-footer" @click.stop>
      <span class="amount">{{ priceText(order.totalAmount) }}</span>
      <div class="actions">
        <el-button
          v-for="act in actions"
          :key="act.target"
          :type="act.type"
          size="small"
          @click="emit('action', { order, target: act.target })"
        >
          {{ act.label }}
        </el-button>
        <el-button size="small" text @click="emit('view-detail', order)">
          详情
        </el-button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.order-card {
  background: #fff;
  border-radius: 8px;
  padding: 12px 14px;
  margin-bottom: 12px;
  border: 1px solid var(--border-color);
  cursor: pointer;
  transition: box-shadow 0.2s, transform 0.1s;
}
.order-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transform: translateY(-1px);
}
.order-card-new {
  border-color: #f56c6c;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.order-no {
  font-weight: 600;
  font-size: 14px;
  color: var(--text-primary);
}

.card-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-size: 13px;
  color: var(--text-secondary);
}
.table-name {
  display: flex;
  align-items: center;
  gap: 4px;
  font-weight: 500;
}
.time {
  color: var(--text-placeholder);
  font-size: 12px;
}

.dish-list {
  background: #fafafa;
  border-radius: 6px;
  padding: 8px 10px;
  margin-bottom: 8px;
}
.dish-item {
  display: flex;
  align-items: center;
  font-size: 13px;
  line-height: 1.8;
}
.dish-name {
  flex: 1;
  color: var(--text-primary);
}
.dish-qty {
  color: var(--text-secondary);
  margin: 0 12px;
}
.dish-price {
  color: var(--text-secondary);
  font-size: 12px;
}
.dish-more,
.dish-total-hint {
  font-size: 12px;
  color: var(--text-placeholder);
  margin-top: 4px;
}

.remark {
  display: flex;
  align-items: flex-start;
  gap: 4px;
  font-size: 12px;
  color: #e6a23c;
  background: #fdf6ec;
  border-radius: 4px;
  padding: 4px 8px;
  margin-bottom: 8px;
}
.remark span {
  word-break: break-all;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 8px;
  border-top: 1px solid var(--border-color);
}
.amount {
  font-size: 18px;
  font-weight: 700;
  color: #f56c6c;
}
.actions {
  display: flex;
  gap: 6px;
}
</style>
