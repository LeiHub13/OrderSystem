export function formatMoney(num) {
  const n = Number(num) || 0
  return n.toFixed(2)
}

export function priceText(num) {
  return '¥' + formatMoney(num)
}

export function formatTime(t) {
  if (!t) return ''
  let d
  if (Array.isArray(t)) {
    d = new Date(t[0], (t[1] || 1) - 1, t[2] || 1, t[3] || 0, t[4] || 0, t[5] || 0)
  } else {
    d = new Date(t)
  }
  if (Number.isNaN(d.getTime())) return String(t)
  const p = (x) => String(x).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}`
}
