import request from '@/utils/request'

export const sendMessage = data => {
  return request.post('/message/send', data)
}

export const getMessageList = orderId => {
  return request.get(`/message/order/${orderId}`)
}

export const getNoticeList = params => {
  return request.get('/notice/list', { params })
}

export const markNoticeRead = id => {
  return request.put(`/notice/${id}/read`)
}