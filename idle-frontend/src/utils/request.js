import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import router from '../router'

const service = axios.create({
  baseURL: '/api',
  timeout: 5000
})

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) config.headers['authorization'] = userStore.token
    return config
  },
  (error) => Promise.reject(error)
)

// 2. 响应拦截器
service.interceptors.response.use(
  (response) => {
    // HTTP 状态码 200，但业务状态码可能是错误
    const res = response.data

    // 如果是文件流，直接返回
    if (response.config.responseType === 'blob') return res

    // 兼容字符串返回
    if (typeof res === 'string') {
        if (res.startsWith('http') || res.startsWith('/')) return res
    }

    // 检查业务状态码
    if (res.code && res.code !== 200) {
      
      // 命中 Token 过期 (业务码 401)
      if (res.code === 401) {
        handleLogout()
        return Promise.reject(new Error('Token expired'))
      }

      ElMessage.error(res.msg || '操作失败')
      return Promise.reject(new Error(res.msg || 'Error'))
    }

    return res.data !== undefined ? res.data : res
  },
  (error) => {
    // HTTP 状态码不是 2xx (如 401, 403, 404, 500)
    console.error('响应报错:', error)
    
    let msg = '网络连接异常'
    
    // 捕获 HTTP 401
    if (error.response && error.response.status === 401) {
      handleLogout()
      return Promise.reject(error)
    }

    // 尝试读取后端返回的错误信息
    if (error.response && error.response.data) {
      msg = error.response.data.msg || error.response.data.message || msg
    }
    
    ElMessage.error(msg)
    return Promise.reject(error)
  }
)

// 抽离统一的退出逻辑
function handleLogout() {
  const userStore = useUserStore()
  
  // 1. 只有当前有 Token 才提示，防止重复弹窗
  if (userStore.token) {
    ElMessage.error('登录已过期，请重新登录')
  }
  
  // 2. 清除 Token
  userStore.logout()
  
  // 3. 跳转登录页 (带上当前页面的路径，登录后跳回来)
  router.push(`/login?redirect=${router.currentRoute.value.fullPath}`)
}

export default service