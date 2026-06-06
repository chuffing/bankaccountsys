import request from '@/utils/request'

// 用户登录
export function login(data) {
  return request.post('/users/login', data)
}

// 创建系统用户
export function createUser(data) {
  return request.post('/users', data)
}
