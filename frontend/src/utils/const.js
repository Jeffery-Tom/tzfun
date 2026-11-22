// 枚举 -> 中文标签 + Element Plus tag 类型 的映射

export const ORDER_STATUS = {
  PENDING: { text: '待支付', type: 'warning' },
  CONFIRMED: { text: '待取车', type: 'primary' },
  IN_USE: { text: '使用中', type: 'success' },
  RETURNED: { text: '已还车', type: 'info' },
  SETTLED: { text: '已结算', type: 'success' },
  CANCELLED: { text: '已取消', type: 'info' },
}

export const COUPON_TYPE = {
  FULL_REDUCTION: '满减',
  DISCOUNT: '折扣',
  DIRECT: '立减',
}

export const CAR_STATUS = {
  在库: { text: '在库', type: 'success' },
  出租中: { text: '出租中', type: 'warning' },
  维护: { text: '维护', type: 'info' },
}

export const USER_COUPON_STATUS = {
  0: { text: '未使用', type: 'primary' },
  1: { text: '已使用', type: 'info' },
  2: { text: '已过期', type: 'info' },
}

// 金额格式化（保留两位）
export function fmtMoney(v) {
  if (v === null || v === undefined) return '-'
  return Number(v).toFixed(2)
}

export const ROLE = {
  RENTER: { text: '租客', type: 'info' },
  ADMIN: { text: '管理员', type: 'danger' },
}

// 时间格式化：兼容字符串 "yyyy-MM-ddTHH:mm:ss" 或数组 [y,m,d,h,mi,s]
export function formatTime(v) {
  if (!v) return '-'
  if (Array.isArray(v)) {
    const [y, m, d, hh = 0, mi = 0, s = 0] = v
    const p = (n) => String(n).padStart(2, '0')
    return `${y}-${p(m)}-${p(d)} ${p(hh)}:${p(mi)}:${p(s)}`
  }
  return String(v).replace('T', ' ').slice(0, 19)
}
