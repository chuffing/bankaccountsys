import axios from 'axios'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器：每次请求发出去之前，自动带上 token
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')

    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }

    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器：统一处理后端返回结果和登录过期
request.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    console.error('请求失败：', error)

    if (error.response && error.response.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')

      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }

      return Promise.reject({
        message: '登录已过期，请重新登录'
      })
    }

    if (error.response && error.response.data) {
      return Promise.reject(error.response.data)
    }

    return Promise.reject({
      message: '网络异常，请检查后端服务是否启动'
    })
  }
)

export default request
