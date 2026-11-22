import request from '../request'

export function storeList() {
  return request.get('/car-service/store/list')
}

export function carTypeList() {
  return request.get('/car-service/carType/list')
}

export function carList(params) {
  return request.get('/car-service/car/list', { params })
}

export function available(data) {
  return request.post('/car-service/carType/available', data)
}

export function availableCount(params) {
  return request.get('/car-service/carType/availableCount', { params })
}
