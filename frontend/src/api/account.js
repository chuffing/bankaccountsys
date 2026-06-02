import request from '@/utils/request'

// 创建账户
export function createAccount(data) {
  return request.post('/accounts', data)
}

// 根据账号查询账户
export function getAccount(accountNo) {
  return request.get(`/accounts/${accountNo}`)
}

// 存款
export function deposit(accountNo, data) {
  return request.post(`/accounts/${accountNo}/deposit`, data)
}

// 取款
export function withdraw(accountNo, data) {
  return request.post(`/accounts/${accountNo}/withdraw`, data)
}

// 转账
export function transfer(data) {
  return request.post('/accounts/transfer', data)
}

// 查询交易流水
export function getTransactionRecords(accountNo) {
  return request.get(`/accounts/${accountNo}/records`)
}

// 冻结账户
export function freezeAccount(accountNo) {
  return request.post(`/accounts/${accountNo}/freeze`)
}

// 解冻账户
export function unfreezeAccount(accountNo) {
  return request.post(`/accounts/${accountNo}/unfreeze`)
}
