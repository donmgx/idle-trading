import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: () => import('../views/Login.vue') },
    { 
      path: '/', 
      component: () => import('../views/Layout.vue'),
      redirect: '/home',
      children: [
        { path: 'home', component: () => import('../views/Home.vue') }, // 首页
        { path: 'publish', component: () => import('../views/Publish.vue') }, // [cite: 225] 发布页
        { path: 'item/:id', component: () => import('../views/ItemDetail.vue') }, // [cite: 228] 详情
        { path: 'my-orders', component: () => import('../views/MyOrder.vue') }, // [cite: 233] 订单管理
        { path: 'pay', component: () => import('../views/Pay.vue') },// [cite: 228] 支付页
        { path: 'profile', component: () => import('../views/UserInfo.vue') }
      ]
    }
  ]
})

// 路由守卫：没登录跳回登录页
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (to.path !== '/login' && !userStore.token) {
    next('/login')
  } else {
    next()
  }
})

export default router