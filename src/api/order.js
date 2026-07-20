import request from './request'

export function createOrder(payload) {
  return request('/api/orders', {
    method: 'POST',
    data: payload
  })
}

export function getOrder(orderNo) {
  return request('/api/orders/' + orderNo)
}
