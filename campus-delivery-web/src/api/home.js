import request from '@/utils/request'

export function getHomeStats() {
  return request({
    url: '/statistics/home',
    method: 'get'
  })
}

export function getHotMerchants(limit = 4) {
  return request({
    url: `/merchant/hot?limit=${limit}`,
    method: 'get'
  })
}

export function getAcceptOrderList() {
  return request({
    url: '/order/accept/list',
    method: 'get'
  })
}

export function acceptOrder(id, riderId) {
  return request({
    url: `/order/accept/${id}`,
    method: 'post',
    params: { riderId }
  })
}