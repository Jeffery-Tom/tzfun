import request from '../request'

export function listTemplates() {
  return request.get('/coupon-service/coupon/listTemplates')
}

export function claimCoupon(templateId) {
  return request.post(`/coupon-service/coupon/claim/${templateId}`)
}

export function seckillCoupon(templateId) {
  return request.post(`/coupon-service/coupon/seckill/${templateId}`)
}

export function myCoupons() {
  return request.get('/coupon-service/coupon/myCoupons')
}

export function offlineTemplate(templateId) {
  return request.post(`/coupon-service/coupon/admin/offline/${templateId}`)
}

export function adminListTemplates() {
  return request.get('/coupon-service/coupon/admin/listTemplates')
}
export function createTemplate(data) {
  return request.post('/coupon-service/coupon/admin/template', data)
}
export function updateTemplate(data) {
  return request.put('/coupon-service/coupon/admin/template', data)
}
export function deleteTemplate(id) {
  return request.delete(`/coupon-service/coupon/admin/template/${id}`)
}
