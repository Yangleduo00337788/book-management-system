import request from './request'

export function getBorrowPage(params) {
  return request({ url: '/borrow/page', method: 'get', params })
}

export function borrowBook(data) {
  return request({ url: '/borrow', method: 'post', data })
}

export function returnBook(id, rating) {
  const params = rating ? { rating } : {}
  return request({ url: `/borrow/${id}/return`, method: 'put', params })
}

export function renewBook(id, days) {
  return request({ url: `/borrow/${id}/renew`, method: 'put', params: { days } })
}

export function sendReminder(id) {
  return request({ url: `/borrow/${id}/remind`, method: 'post' })
}

export function getReservationPage(params) {
  return request({ url: '/reservation/page', method: 'get', params })
}

export function reserveBook(bookId) {
  return request({ url: `/reservation/${bookId}`, method: 'post' })
}

export function cancelReservation(id) {
  return request({ url: `/reservation/${id}/cancel`, method: 'put' })
}

export function approveReservation(id) {
  return request({ url: `/reservation/${id}/approve`, method: 'put' })
}

export function rejectReservation(id) {
  return request({ url: `/reservation/${id}/reject`, method: 'put' })
}
