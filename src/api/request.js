import axios from 'axios'
import { ElMessage } from 'element-plus'

// 统一请求实例;dev 环境通过 Vite 代理 /api → http://localhost:8080
const service = axios.create({
  baseURL: '/api/admin',
  timeout: 10000
})

// 请求拦截:留作扩展(如 token)
service.interceptors.request.use((config) => config)

// 响应拦截:统一拆包 Result{ code, msg, data }
// code === 0 视为成功,直接返回 data;否则抛错并 Message 提示
service.interceptors.response.use(
  (response) => {
    const res = response.data
    // 非 Result 结构(少见)直接返回
    if (res == null || typeof res !== 'object' || !('code' in res)) {
      return res
    }
    if (res.code === 0) {
      return res.data
    }
    // 业务错误
    const msg = res.msg || '请求失败'
    ElMessage.error(msg)
    return Promise.reject(new Error(msg))
  },
  (error) => {
    let msg = '网络异常,请稍后重试'
    if (error.response) {
      const status = error.response.status
      if (status >= 500) msg = '服务繁忙,请稍后重试'
      else if (status === 404) msg = '请求的资源不存在'
      else if (error.response.data?.msg) msg = error.response.data.msg
    } else if (error.code === 'ECONNABORTED') {
      msg = '请求超时,请检查网络'
    }
    ElMessage.error(msg)
    return Promise.reject(new Error(msg))
  }
)

export default service
