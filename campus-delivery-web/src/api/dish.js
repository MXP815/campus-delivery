import request from '../utils/request'

export function getDishList(params) {
  return request({
    url: '/dish/page',
    method: 'get',
    params
  })
}

export function getDishByMerchant(merchantId) {
  return request({
    url: `/dish/merchant/${merchantId}`,
    method: 'get'
  })
}

export function getDishById(id) {
  return request({
    url: `/dish/${id}`,
    method: 'get'
  })
}

export function addDish(data) {
  return request({
    url: '/dish',
    method: 'post',
    data
  })
}

export function updateDish(data) {
  return request({
    url: '/dish',
    method: 'put',
    data
  })
}

export function deleteDish(id) {
  return request({
    url: `/dish/${id}`,
    method: 'delete'
  })
}
