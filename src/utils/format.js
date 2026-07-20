// 金额格式化:保留两位小数
export function formatMoney(num) {
  const n = Number(num) || 0
  return n.toFixed(2)
}

// 价格带符号
export function priceText(num) {
  return `¥${formatMoney(num)}`
}

// LocalDateTime 序列化可能是数组(默认 Jackson)或 ISO 字符串,统一格式化为 yyyy-MM-dd HH:mm
export function formatTime(t) {
  if (!t) return ''
  let d
  if (Array.isArray(t)) {
    // [yyyy, M, d, H, m, s, ns...]
    d = new Date(
      t[0],
      (t[1] || 1) - 1,
      t[2] || 1,
      t[3] || 0,
      t[4] || 0,
      t[5] || 0
    )
  } else {
    d = new Date(t)
  }
  if (Number.isNaN(d.getTime())) return String(t)
  const p = (x) => String(x).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(
    d.getHours()
  )}:${p(d.getMinutes())}`
}

// 相对时间:xx 分钟前
export function timeAgo(t) {
  if (!t) return ''
  let d
  if (Array.isArray(t)) {
    d = new Date(t[0], (t[1] || 1) - 1, t[2] || 1, t[3] || 0, t[4] || 0, t[5] || 0)
  } else {
    d = new Date(t)
  }
  if (Number.isNaN(d.getTime())) return ''
  const diff = Date.now() - d.getTime()
  const sec = Math.floor(diff / 1000)
  if (sec < 60) return '刚刚'
  const min = Math.floor(sec / 60)
  if (min < 60) return `${min} 分钟前`
  const hr = Math.floor(min / 60)
  if (hr < 24) return `${hr} 小时前`
  return formatTime(t)
}
