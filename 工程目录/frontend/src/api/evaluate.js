import request from '@/utils/request'

export const addEvaluate = data => {
  return request.post('/evaluate/add', data)
}

export const replyEvaluate = (id, data) => {
  return request.put(`/evaluate/${id}/reply`, data)
}

export const getEvaluateList = (runnerId, params) => {
  return request.get(`/evaluate/list/${runnerId}`, { params })
}