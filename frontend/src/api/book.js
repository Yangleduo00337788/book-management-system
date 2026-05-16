import request from './request'

export function getBookPage(params) {
  return request({
    url: '/book/page',
    method: 'get',
    params
  })
}

export function getBookById(id) {
  return request({
    url: `/book/${id}`,
    method: 'get'
  })
}

export function createBook(data) {
  return request({
    url: '/book',
    method: 'post',
    data
  })
}

export function updateBook(data) {
  return request({
    url: '/book',
    method: 'put',
    data
  })
}

export function deleteBook(id) {
  return request({
    url: `/book/${id}`,
    method: 'delete'
  })
}

export function updateBookStatus(id, status) {
  return request({
    url: `/book/${id}/status/${status}`,
    method: 'put'
  })
}

export function getCategoryTree() {
  return request({
    url: '/category/tree',
    method: 'get'
  })
}

export function createCategory(data) {
  return request({
    url: '/category',
    method: 'post',
    data
  })
}

export function updateCategory(data) {
  return request({
    url: '/category',
    method: 'put',
    data
  })
}

export function deleteCategory(id) {
  return request({
    url: `/category/${id}`,
    method: 'delete'
  })
}
