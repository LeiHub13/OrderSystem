<script setup>
import { computed } from 'vue'
import { STATUS_TEXT, STATUS_TAG_TYPE, NEXT_ACTIONS } from '../constants/order'
import { formatMoney, priceText, formatTime } from '../utils/format'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  order: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'action'])

const visible = computed({
  get: () => props.modelValue,
  set: (v) => emit('update:modelValue', v)
})

const actions = computed(() => (props.order ? NEXT_ACTIONS[props.order.status] || [] : []))

const totalQty = computed(() =>
  props.order ? (props.order.items || []).reduce((sum, item) => sum + item.quantity, 0) : 0
)
</script>

<template>
  <el-dialog
    v-model="visible"
    title="订单详情"
    width="520px"
    :close-on-click-modal="false"
    align-center
  >
    <template v-if="order">
      <!-- 订单基本信息 -->
      <el-descriptions :column="2" border size="small" class="order-desc">
        <el-descriptions-item label="订单号" :span="2">
          {{ order.orderNo }}
        </el-descriptions-item>
        <el-descriptions-item label="桌号">{{ order.tableName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="STATUS_TAG_TYPE[order.status]" size="small" effect="dark">
            {{ order.statusDesc || STATUS_TEXT[order.status] }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="下单时间">
          {{ formatTime(order.createTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="更新时间">
          {{ formatTime(order.updateTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          <span v-if="order.remark" class="remark-text">{{ order.remark }}</span>
          <span v-else class="no-remark">无</span>
        </el-descriptions-item>
      </el-descriptions>

      <!-- 菜品明细表 -->
      <div class="section-title">菜品明细(共 {{ totalQty }} 份)</div>
      <el-table :data="order.items || []" border size="small" class="item-table">
        <el-table-column label="菜品" prop="dishName" min-width="140" />
        <el-table-column label="单价" width="100" align="right">
          <template #default="{ row }">{{ priceText(row.price) }}</template>
        </el-table-column>
        <el-table-column label="数量" prop="quantity" width="80" align="center" />
        <el-table-column label="小计" width="100" align="right">
          <template #default="{ row }">
            <span class="subtotal">{{ priceText(row.subtotal) }}</span>
          </template>
        </el-table-column>
      </el-table>

      <!-- 合计 -->
      <div class="total-bar">
        <span>合计</span>
        <span class="total-amount">{{ priceText(order.totalAmount) }}</span>
      </div>
    </template>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="visible = false">关闭</el-button>
        <el-button
          v-for="act in actions"
          :key="act.target"
          :type="act.type"
          @click="emit('action', { order, target: act.target })"
        >
          {{ act.label }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<style scoped>
.order-desc {
  margin-bottom: 16px;
}
.remark-text {
  color: #e6a23c;
}
.no-remark {
  color: var(--text-placeholder);
}
.section-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
  color: var(--text-primary);
}
.item-table {
  margin-bottom: 12px;
}
.subtotal {
  font-weight: 600;
  color: #f56c6c;
}
.total-bar {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 12px;
  padding: 12px 0 4px;
  font-size: 15px;
}
.total-amount {
  font-size: 22px;
  font-weight: 700;
  color: #f56c6c;
}
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
</style>
