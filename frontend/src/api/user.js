import request from '../request'

export function login(data) {
  return request.post('/user-service/user/login', data)
}

export function register(data) {
  return request.post('/user-service/user/register', data)
}

export function logout() {
  return request.post('/user-service/user/logout')
}

export function getUserInfo() {
  return request.get('/user-service/user/info')
}

export function updateUserInfo(data) {
  return request.put('/user-service/user/info', data)
}

export function getCaptcha() {
  return request.get('/user-service/user/captcha')
}
