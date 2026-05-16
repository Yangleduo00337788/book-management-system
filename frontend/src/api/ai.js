import request from './request'

export function getAiConfigs() {
  return request({
    url: '/ai/config',
    method: 'get'
  })
}

export function saveAiConfig(data) {
  return request({
    url: '/ai/config',
    method: 'post',
    data
  })
}

export function deleteAiConfig(id) {
  return request({
    url: `/ai/config/${id}`,
    method: 'delete'
  })
}

export function setDefaultAiConfig(id) {
  return request({
    url: `/ai/config/${id}/default`,
    method: 'put'
  })
}

export function testAiConnection(id) {
  return request({
    url: `/ai/config/${id}/test`,
    method: 'post'
  })
}

export function getDashboard() {
  return request({
    url: '/dashboard',
    method: 'get'
  })
}
