import request from '../utils/request'

export function getCartList() {
  return request({
    url: '/cart',
    method: 'get'
  })
}

export function addCartItem(data) {
  return request({
    url: '/cart',
    method: 'post',
    data
  })
}

export function updateCartItem(id, quantity) {
  return request({
    url: `/cart/${id}`,
    method: 'put',
    data: { quantity }
  })
}

export function removeCartItem(id) {
  return request({
    url: `/cart/${id}`,
    method: 'delete'
  })
}

export function clearCart() {
  return request({
    url: '/cart/clear',
    method: 'delete'
  })
}
