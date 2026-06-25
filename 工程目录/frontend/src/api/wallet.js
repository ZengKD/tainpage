import request from '@/utils/request'

export const getBalance = () => {
  return request.get('/wallet/balance')
}

export const recharge = data => {
  return request.post('/wallet/recharge', data)
}

export const withdraw = data => {
  return request.post('/wallet/withdraw', data)
}

export const getFlowList = params => {
  return request.get('/wallet/flow', { params })
}