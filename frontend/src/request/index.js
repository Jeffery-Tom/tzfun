import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

// 开发环境直连网关 9090（网关已配 CORS）；生产环境走 Nginx 同源（baseURL 为空）
const request = axios.create({
  baseURL: import.meta.env.DEV ? 'http://localhost:9090' : '',
  timeout: 10000,
})

// 请求拦截器：注入 JWT
request.interceptors.request.use((config) => {
  const token = localStorage.getItem('tzfun_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器：统一解包 Result{code,msg,data}
request.interceptors.response.use(
  (response) => {
    const data = response.data
    // 支付回调等接口返回纯文本，直接透传
    if (typeof data === 'string') {
      return data
    }
    if (data && data.code === '200') {
      return data.data
    }
    if (data && data.code === '401') {
      localStorage.removeItem('tzfun_token')
      localStorage.removeItem('tzfun_role')
      localStorage.removeItem('tzfun_name')
      ElMessage.error(data.msg || '登录已过期，请重新登录')
      router.push('/login')
      return Promise.reject(new Error(data.msg))
    }
    const msg = (data && data.msg) || '请求失败'
    ElMessage.error(msg)
    return Promise.reject(new Error(msg))
  },
  (error) => {
    const msg = error.response?.data?.msg || error.message || '网络错误'
    ElMessage.error(msg)
    return Promise.reject(error)
  }
)

export default request
