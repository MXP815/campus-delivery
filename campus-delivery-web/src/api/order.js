import request from '../utils/request'

export function createOrder(data) {
  return request({
    url: '/order',
    method: 'post',
    data
  })
}

export function getOrderPage(params) {
  return request({
    url: '/order/page',
    method: 'get',
    params
  })
}

export function getOrderById(id) {
  return request({
    url: `/order/${id}`,
    method: 'get'
  })
}

export function payOrder(id, payType) {
  return request({
    url: `/order/${id}/pay`,
    method: 'post',
    params: { payType }
  })
}

export function cancelOrder(id) {
  return request({
    url: `/order/${id}/cancel`,
    method: 'post'
  })
}

export function acceptOrder(id) {
  return request({
    url: `/order/${id}/accept`,
    method: 'post'
  })
}

export function pickupOrder(id) {
  return request({
    url: `/order/${id}/pickup`,
    method: 'post'
  })
}

export function completeOrder(id) {
  return request({
    url: `/order/${id}/complete`,
    method: 'post'
  })
}

export function getOrderDetail(id) {
  return request({
    url: `/order/${id}`,
    method: 'get'
  })
}

export function submitReview(data) {
  return request({
    url: '/order/review',
    method: 'post',
    data
  })
}
