import request from '../request'

export function createPay(orderId) {
  return request.post('/payment-service/pay/create', null, { params: { orderId } })
}

export function payNotify(data) {
  return request.post('/payment-service/pay/notify', data)
}
