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

// ---- 管理端 ----
export function createStore(data) {
  return request.post('/car-service/store', data)
}
export function updateStore(data) {
  return request.put('/car-service/store', data)
}
export function deleteStore(id) {
  return request.delete(`/car-service/store/${id}`)
}

export function createCarType(data) {
  return request.post('/car-service/carType', data)
}
export function updateCarType(data) {
  return request.put('/car-service/carType', data)
}
export function deleteCarType(id) {
  return request.delete(`/car-service/carType/${id}`)
}

export function createCar(data) {
  return request.post('/car-service/car', data)
}
export function updateCar(data) {
  return request.put('/car-service/car', data)
}
export function deleteCar(id) {
  return request.delete(`/car-service/car/${id}`)
}
