import request from '../utils/request'

export function getUserList(params) {
  return request({
    url: '/user/list',
    method: 'get',
    params
  })
}

export function getUser(id) {
  return request({
    url: '/user/' + id,
    method: 'get'
  })
}

export function createUser(data) {
  return request({
    url: '/user',
    method: 'post',
    data
  })
}

export function updateUser(data) {
  return request({
    url: '/user',
    method: 'put',
    data
  })
}

export function deleteUser(id) {
  return request({
    url: '/user/' + id,
    method: 'delete'
  })
}

export function resetPassword(userId, newPassword) {
  return request({
    url: '/user/reset-password',
    method: 'put',
    params: { userId, newPassword }
  })
}

export function getProfile() {
  return request({
    url: '/user/profile',
    method: 'get'
  })
}

export function updateProfile(data) {
  return request({
    url: '/user/profile',
    method: 'put',
    data
  })
}

export function changePassword(oldPassword, newPassword) {
  return request({
    url: '/user/change-password',
    method: 'put',
    params: { oldPassword, newPassword }
  })
}
