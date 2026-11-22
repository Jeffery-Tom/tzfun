import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'login', component: () => import('../views/Login.vue'), meta: { public: true, title: '登录' } },
  { path: '/register', name: 'register', component: () => import('../views/Register.vue'), meta: { public: true, title: '注册' } },
  {
    path: '/',
    component: () => import('../layout/Layout.vue'),
    redirect: '/home',
    children: [
      { path: 'home', name: 'home', component: () => import('../views/home/Home.vue'), meta: { title: '首页' } },
      { path: 'car', name: 'car', component: () => import('../views/car/CarList.vue'), meta: { title: '选车' } },
      { path: 'order/create', name: 'orderCreate', component: () => import('../views/order/OrderCreate.vue'), meta: { title: '确认订单' } },
      { path: 'order/list', name: 'orderList', component: () => import('../views/order/OrderList.vue'), meta: { title: '我的订单' } },
      { path: 'pay', name: 'pay', component: () => import('../views/pay/Pay.vue'), meta: { title: '订单支付' } },
      { path: 'coupon', name: 'couponCenter', component: () => import('../views/coupon/CouponCenter.vue'), meta: { title: '领券中心' } },
      { path: 'my-coupons', name: 'myCoupons', component: () => import('../views/coupon/MyCoupons.vue'), meta: { title: '我的卡包' } },
      { path: 'user-center', name: 'userCenter', component: () => import('../views/user/UserCenter.vue'), meta: { title: '个人中心' } },
      { path: 'admin/store', name: 'adminStore', component: () => import('../views/admin/StoreManage.vue'), meta: { title: '门店管理', admin: true } },
      { path: 'admin/carType', name: 'adminCarType', component: () => import('../views/admin/CarTypeManage.vue'), meta: { title: '车型管理', admin: true } },
      { path: 'admin/car', name: 'adminCar', component: () => import('../views/admin/CarManage.vue'), meta: { title: '车辆管理', admin: true } },
      { path: 'admin/coupon', name: 'adminCoupon', component: () => import('../views/admin/CouponManage.vue'), meta: { title: '券模板管理', admin: true } },
      // 其余页面（选车/订单/支付/优惠券/管理端）随模块补充
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 全局守卫：未登录跳登录页；admin 路由校验角色
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('tzfun_token')
  if (!to.meta.public && !token) {
    next('/login')
    return
  }
  if (to.meta.admin && localStorage.getItem('tzfun_role') !== 'ADMIN') {
    next('/home')
    return
  }
  document.title = (to.meta.title ? to.meta.title + ' - ' : '') + 'TzFun 租车平台'
  next()
})

export default router
