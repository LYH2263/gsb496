import axios from 'axios'
import { Message } from 'element-ui'
import router from '../router'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

// Request interceptor
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// Response interceptor
request.interceptors.response.use(
  response => {
    const res = response.data

    // If the response is a file download, return directly unless backend returned JSON error
    if (response.config.responseType === 'blob') {
      const contentType = (response.headers && response.headers['content-type']) || ''
      if (contentType.includes('application/json')) {
        return new Promise((resolve, reject) => {
          const reader = new FileReader()
          reader.onload = () => {
            try {
              const json = JSON.parse(reader.result)
              Message.error(json.message || '下载失败')
              reject(new Error(json.message || '下载失败'))
            } catch (e) {
              Message.error('下载失败')
              reject(new Error('下载失败'))
            }
          }
          reader.onerror = () => {
            Message.error('下载失败')
            reject(new Error('下载失败'))
          }
          reader.readAsText(response.data)
        })
      }
      return response
    }

    if (res.code !== 0) {
      Message.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }

    return res
  },
  error => {
    if (error.response && error.response.status === 401) {
      Message.error('登录已过期，请重新登录')
      localStorage.clear()
      // Use replace instead of push to avoid navigation loop
      if (router.currentRoute.path !== '/login') {
        router.replace('/login')
      }
    } else if (error.response && error.response.status === 403) {
      Message.error('权限不足')
    } else {
      const status = error.response && error.response.status
      if (status) {
        Message.error('请求失败（HTTP ' + status + '）')
      } else {
        Message.error('网络错误')
      }
    }
    return Promise.reject(error)
  }
)

export default request
