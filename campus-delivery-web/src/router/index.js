import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/user/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/user/Register.vue')
  },
  {
    path: '/register/rider',
    name: 'RiderRegister',
    component: () => import('@/views/user/RiderRegister.vue')
  },
  {
    path: '/register/merchant',
    name: 'MerchantRegister',
    component: () => import('@/views/user/MerchantRegister.vue')
  },
  {
    path: '/',
    component: () => import('@/layout/Layout.vue'),
    redirect: '/home',
    children: [
      {
        path: '/home',
        name: 'Home',
        component: () => import('@/views/Home.vue')
      },
      {
        path: '/dish',
        name: 'Dish',
        component: () => import('@/views/dish/DishList.vue')
      },
      {
        path: '/order',
        name: 'Order',
        component: () => import('@/views/order/OrderList.vue')
      },
      {
        path: '/order/detail/:id',
        name: 'OrderDetail',
        component: () => import('@/views/order/OrderDetail.vue')
      },
      {
        path: '/order/review/:id',
        name: 'OrderReview',
        component: () => import('@/views/order/OrderReview.vue')
      },
      {
        path: '/cart',
        name: 'Cart',
        component: () => import('@/views/cart/CartList.vue')
      },
      {
        path: '/checkout',
        name: 'Checkout',
        component: () => import('@/views/order/Checkout.vue')
      },
      {
        path: '/profile',
        name: 'Profile',
        component: () => import('@/views/user/Profile.vue')
      },
      {
        path: '/address',
        name: 'Address',
        component: () => import('@/views/user/AddressManager.vue')
      },
      {
        path: '/recharge',
        name: 'Recharge',
        component: () => import('@/views/user/Recharge.vue')
      },
      {
        path: '/profile',
        name: 'Profile',
        component: () => import('@/views/user/Profile.vue')
      },
      // 商家管理页面
      {
        path: '/merchant/orders',
        name: 'MerchantOrders',
        component: () => import('@/views/merchant/MerchantOrders.vue')
      },
      {
        path: '/merchant/dishes',
        name: 'MerchantDishes',
        component: () => import('@/views/merchant/MerchantDishes.vue')
      },
      {
        path: '/merchant/statistics',
        name: 'MerchantStatistics',
        component: () => import('@/views/merchant/MerchantStatistics.vue')
      },
      {
        path: '/merchant/settings',
        name: 'MerchantSettings',
        component: () => import('@/views/merchant/MerchantSettings.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && to.path !== '/register' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
