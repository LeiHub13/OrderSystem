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

export const STATUS_STEPS = [
  { code: 1, title: '待接单', desc: '商家接单中' },
  { code: 2, title: '制作中', desc: '厨房正在烹饪' },
  { code: 3, title: '已上菜', desc: '请慢慢享用' },
  { code: 4, title: '已完成', desc: '感谢惠顾' }
]

export const TERMINAL_STATUS = [ORDER_STATUS.FINISHED, ORDER_STATUS.CANCELED]

export function isTerminal(code) {
  return TERMINAL_STATUS.includes(code)
}
