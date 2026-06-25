import request from '@/utils/request'

export const getAddressList = () => {
  return request.get('/address/list')
}

export const addAddress = data => {
  return request.post('/address/add', data)
}

export const updateAddress = (id, data) => {
  return request.put(`/address/${id}`, data)
}

export const deleteAddress = id => {
  return request.delete(`/address/${id}`)
}

export const setDefaultAddress = id => {
  return request.put(`/address/${id}/default`)
}