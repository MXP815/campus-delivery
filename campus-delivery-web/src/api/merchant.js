import request from '@/utils/request'

// 获取商家订单列表
export const getMerchantOrders = (params) => {
  return request({
    url: '/api/merchant/orders',
    method: 'get',
    params
  })
}

// 接单
export const acceptOrder = (orderId) => {
  return request({
    url: `/api/merchant/orders/${orderId}/accept`,
    method: 'post'
  })
}

// 拒绝订单
export const rejectOrder = (orderId) => {
  return request({
    url: `/api/merchant/orders/${orderId}/reject`,
    method: 'post'
  })
}

// 开始配送
export const startDelivery = (orderId) => {
  return request({
    url: `/api/merchant/orders/${orderId}/start-delivery`,
    method: 'post'
  })
}

// 完成订单
export const completeOrder = (orderId) => {
  return request({
    url: `/api/merchant/orders/${orderId}/complete`,
    method: 'post'
  })
}

// 获取商家菜品列表
export const getMerchantDishes = (params) => {
  return request({
    url: '/api/dish/merchant',
    method: 'get',
    params
  })
}

// 添加菜品
export const addDish = (data) => {
  return request({
    url: '/api/dish',
    method: 'post',
    data
  })
}

// 更新菜品
export const updateDish = (id, data) => {
  return request({
    url: '/api/dish',
    method: 'put',
    data: { ...data, id }
  })
}

// 删除菜品
export const deleteDish = (id) => {
  return request({
    url: `/api/dish/${id}`,
    method: 'delete'
  })
}

// 获取商家统计数据
export const getMerchantStatistics = (params) => {
  return request({
    url: '/api/merchant/statistics',
    method: 'get',
    params
  })
}

// 获取店铺信息
export const getShopInfo = () => {
  return request({
    url: '/api/merchant/shop',
    method: 'get'
  })
}

// 更新店铺信息
export const updateShopInfo = (data) => {
  return request({
    url: '/api/merchant/shop',
    method: 'put',
    data
  })
}

// 获取商家信息
export const getMerchantInfo = () => {
  return request({
    url: '/api/merchant/info',
    method: 'get'
  })
}
