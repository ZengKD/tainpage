import request from '@/utils/request'

export const register = data => {
  return request.post('/user/register', data)
}

export const login = data => {
  return request.post('/user/login', data)
}

export const logout = () => {
  return request.post('/user/logout')
}

export const getProfile = () => {
  return request.get('/user/profile')
}

export const updateProfile = data => {
  return request.put('/user/profile', data)
}

export const updatePassword = data => {
  return request.put('/user/password', data)
}

export const bindWechat = data => {
  return request.post('/user/bind-wechat', data)
}

export const unbindWechat = () => {
  return request.post('/user/unbind-wechat')
}

export const getCredit = () => {
  return request.get('/user/credit')
}

export const getSchoolList = () => {
  return request.get('/dict/school')
}