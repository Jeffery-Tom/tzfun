import request from '../request'

export function orderList() {
  return request.get('/order-service/order/list')
}

export function createOrder(data) {
  return request.post('/order-service/order', data)
}

export function confirmOrder(orderId) {
  return request.post('/order-service/order/confirm', null, { params: { orderId } })
}

export function pickupOrder(orderId) {
  return request.post('/order-service/order/pickup', null, { params: { orderId } })
}

export function returnOrder(orderId, params) {
  return request.post('/order-service/order/return', null, { params: { orderId, ...params } })
}

export function settleOrder(orderId) {
  return request.post('/order-service/order/settle', null, { params: { orderId } })
}

export function cancelOrder(orderId) {
  return request.post('/order-service/order/cancel', null, { params: { orderId } })
}
