import request from '@/utils/request'

export const publishOrder = data => {
  return request.post('/order/publish', data)
}

export const getOrderList = params => {
  return request.get('/order/list', { params })
}

export const getOrderDetail = id => {
  return request.get(`/order/${id}`)
}

export const acceptOrder = id => {
  return request.post(`/order/${id}/accept`)
}

export const selectRunner = (id, data) => {
  return request.put(`/order/${id}/select`, data)
}

export const pickupOrder = id => {
  return request.put(`/order/${id}/pickup`)
}

export const deliverOrder = id => {
  return request.put(`/order/${id}/deliver`)
}

export const completeOrder = id => {
  return request.put(`/order/${id}/complete`)
}

export const cancelOrder = (id, data) => {
  return request.put(`/order/${id}/cancel`, data)
}

export const searchOrders = params => {
  return request.get('/order/search', { params })
}