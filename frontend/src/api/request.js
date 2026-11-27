import axios from 'axios'

/**
 * axios 实例封装。
 *
 * 数据流中的位置：App.vue → api/user.js → 这里 → 浏览器发出 HTTP 请求。
 * 后端所有接口都返回 { code, message, data }，这里统一拆包：
 * - code === 0：直接把 data 返回给调用方（App.vue 拿到的就是纯业务数据）
 * - code !== 0：弹出后端给的 message，并中断 Promise 链
 * - HTTP 层错误（网络中断、404 静态资源等）：同样弹出提示
 */
const request = axios.create({
  // 只写 /api，开发时由 vite.config.js 的 proxy 转发到 http://localhost:8080/api
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器：本项目没有 token 之类的需求，保留空实现，方便你以后加
request.interceptors.request.use(
  (config) => config,
  (error) => Promise.reject(error)
)

// 响应拦截器：统一处理 Result 结构
request.interceptors.response.use(
  (response) => {
    const res = response.data

    // 后端被 GlobalExceptionHandler 处理过的错误，HTTP 状态仍是 200，要看 code
    if (!res || res.code !== 0) {
      const message = res?.message || '请求失败'
      window.alert(message)
      return Promise.reject(new Error(message))
    }

    // 拆包：调用方直接拿到 data
    return res.data
  },
  (error) => {
    // 走到这里通常是网络异常、后端没启动、代理失败等
    const message =
      error.response?.data?.message ||
      (error.code === 'ECONNABORTED' ? '请求超时，请稍后重试' : '网络异常，请确认后端已启动（8080）')
    window.alert(message)
    return Promise.reject(error)
  }
)

export default request
