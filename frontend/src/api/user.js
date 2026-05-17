import request from './request'

export function getUserPage(params) {
  return request({
    url: '/user/page',
    method: 'get',
    params
  })
}

export function getUserById(id) {
  return request({
    url: `/user/${id}`,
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
    url: `/user/${id}`,
    method: 'delete'
  })
}

export function updateUserStatus(id, status) {
  return request({
    url: `/user/${id}/status/${status}`,
    method: 'put'
  })
}

export function resetPassword(id, newPassword) {
  return request({
    url: `/user/${id}/reset-password`,
    method: 'put',
    params: { newPassword }
  })
}

export function getUserPermissions(id) {
  return request({
    url: `/user/${id}/permissions`,
    method: 'get'
  })
}

export function updateUserPermissions(id, menuIds) {
  return request({
    url: `/user/${id}/permissions`,
    method: 'put',
    data: menuIds
  })
}

export function getUserRolePermissions(id) {
  return request({
    url: `/user/${id}/role-permissions`,
    method: 'get'
  })
}
