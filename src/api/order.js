import request from './request'

/**
 * 查询订单列表
 * GET /api/admin/orders?status=xxx
 * @param {number|null} status 订单状态码;不传则返回活跃订单(待接单/制作中/已上菜)
 * @returns {Promise<Array>} OrderVO 列表
 */
export function listOrders(status) {
  return request.get('/orders', { params: status != null ? { status } : {} })
}

/**
 * 修改订单状态
 * PUT /api/admin/orders/{id}/status
 * @param {number} id 订单主键
 * @param {number} status 目标状态码
 */
export function updateOrderStatus(id, status) {
  return request.put(`/orders/${id}/status`, { status })
}
