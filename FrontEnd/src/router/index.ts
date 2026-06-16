import Vue from 'vue'
import VueRouter, { RouteConfig } from 'vue-router'
import HomeView from '../views/HomeView.vue'

Vue.use(VueRouter)

const routes: Array<RouteConfig> = [
  {
    path: '/user/login',
    component: () => import( '../views/user/login/LoginIndex.vue')
  },
  {
    path: '/user/register',
    component: () => import( '../views/user/register/RegisterIndex.vue')
  },
  {
    path: '/admin/login',
    component: () => import('../views/admin/login/LoginIndex.vue')
  },
  {
    path: '/',
    redirect:'/user/login'  //默认跳转到用户登录界面
  },
  {
    path: '/admin/dashboard',
    component: () => import('../views/admin/dashboard/DashboardIndex.vue'),
    redirect:'/admin/goods',
    children:[
      {
        path:'/admin/employee',
        component: () => import( '../views/admin/employee/EmployeeIndex.vue')
      },
      {
        path: '/admin/employee/add',
        component: () => import('../views/admin/employee/AddEmployee.vue')
      },
      {
        path:'/admin/order',
        component: () => import( '../views/admin/order/OrderIndex.vue')
      },
      {
        path:'/admin/order_detail',
        component: () => import( '../views/admin/order/OrderDetail.vue')
      },
      {
        path:'/admin/goods',
        component: () => import( '../views/admin/goods/GoodsIndex.vue')
      },
      {
        path:'/admin/goods/add',
        component: () => import( '../views/admin/goods/AddGoods.vue')
      },
      {
        path:'/admin/category',
        component: () => import( '../views/admin/category/CategoryIndex.vue'),
      },
      {
        path:'/admin/category/add',
        component: () => import( '../views/admin/category/AddCategory.vue'),
      },
      {
        path:'/admin/advertisement',
        component: () => import( '../views/admin/advertisement/AdvertisementIndex.vue'),
      },
      {
        path:'/admin/advertisement/add',
        component: () => import( '../views/admin/advertisement/AddAdvertisement.vue'),
      }
    ]
  },
  {
    path: '/user/dashboard',
    component: () => import('../views/user/dashboard/DashboardIndex.vue'),
    redirect:'/user/firstPage',
    children:[
      {
        path:'/user/firstPage',
        component: () => import( '../views/user/firstPage/FirstPage.vue')
      },
      {
        path:'/user/cart',
        component: () => import( '../views/user/cart/CartIndex.vue')
      },
      {
        path:'/user/order',
        component: () => import( '../views/user/order/OrderIndex.vue')
      },
      {
        path:'/user/order_detail',
        component: () => import( '../views/user/order/OrderDetail.vue')
      },
      {
        path:'/user/goods',
        component: () => import( '../views/user/goods/GoodsIndex.vue')
      },
    ]
  }
]

const router = new VueRouter({
  routes
})

export default router
