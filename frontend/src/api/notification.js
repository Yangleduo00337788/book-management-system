import request from './request'

export function getNotificationPage(params) {
  return request.get('/notification/page', { params })
}

export function getMyNotifications() {
  return request.get('/notification/my')
}

export function getUnreadNotifications() {
  return request.get('/notification/unread')
}

export function getUnreadCount() {
  return request.get('/notification/unread/count')
}

export function publishNotification(data) {
  return request.post('/notification/publish', data)
}

export function replyNotification(data) {
  return request.post('/notification/reply', data)
}

export function markAsRead(id) {
  return request.put(`/notification/${id}/read`)
}

export function markAllAsRead() {
  return request.put('/notification/read-all')
}

export function deleteNotification(id) {
  return request.delete(`/notification/${id}`)
}
