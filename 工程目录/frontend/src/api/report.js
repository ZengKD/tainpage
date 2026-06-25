import request from '@/utils/request'

export const addReport = data => {
  return request.post('/report/add', data)
}

export const getReportList = () => {
  return request.get('/report/list')
}