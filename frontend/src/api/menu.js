import request from './request'

export function getMenuTree() {
  return request({
    url: '/menu/tree',
    method: 'get'
  })
}
