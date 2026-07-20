// 订单状态枚举(与后端 OrderStatus 对齐)
// 1待接单 2制作中 3已上菜 4已完成 5已取消
export const ORDER_STATUS = {
  PENDING: 1,
  COOKING: 2,
  SERVED: 3,
  FINISHED: 4,
  CANCELED: 5
}

export const STATUS_TEXT = {
  1: '待接单',
  2: '制作中',
  3: '已上菜',
  4: '已完成',
  5: '已取消'
}

// 状态对应的标签类型(Element Plus tag type)
export const STATUS_TAG_TYPE = {
  1: 'danger',    // 待接单 - 红色高亮,需处理
  2: 'warning',   // 制作中 - 橙色
  3: 'primary',   // 已上菜 - 蓝色
  4: 'success',   // 已完成 - 绿色
  5: 'info'       // 已取消 - 灰色
}

// 看板分栏:活跃订单的三个状态列
export const BOARD_COLUMNS = [
  { code: 1, title: '待接单', desc: '等待商家确认' },
  { code: 2, title: '制作中', desc: '厨房正在烹饪' },
  { code: 3, title: '已上菜', desc: '等待顾客用餐完毕' }
]

// 各状态可执行的操作(与后端 OrderStatus.canTransit 对齐)
// PENDING → COOKING / CANCELED
// COOKING → SERVED
// SERVED → FINISHED
export const NEXT_ACTIONS = {
  1: [
    { target: 2, label: '接单', type: 'success', icon: 'Check' },
    { target: 5, label: '拒单', type: 'danger', icon: 'Close' }
  ],
  2: [
    { target: 3, label: '完成制作', type: 'primary', icon: 'Bell' }
  ],
  3: [
    { target: 4, label: '完成订单', type: 'success', icon: 'CircleCheck' }
  ],
  4: [],
  5: []
}

// 终态:已完成 / 已取消
export const TERMINAL_STATUS = [ORDER_STATUS.FINISHED, ORDER_STATUS.CANCELED]

export function isTerminal(code) {
  return TERMINAL_STATUS.includes(code)
}
