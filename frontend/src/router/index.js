import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '../utils/auth'
import store from '../store'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login/index.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/Home/index.vue'),
        meta: { title: '首页', requiresAuth: true }
      },
      {
        path: 'ticket/list',
        name: 'TicketList',
        component: () => import('@/views/Ticket/List.vue'),
        meta: { title: '工单列表', requiresAuth: true }
      },
      {
        path: 'ticket/add',
        name: 'TicketAdd',
        component: () => import('@/views/Ticket/Add.vue'),
        meta: { title: '新建工单', requiresAuth: true }
      },
      {
        path: 'ticket/edit/:id',
        name: 'TicketEdit',
        component: () => import('@/views/Ticket/Edit.vue'),
        meta: { title: '编辑工单', requiresAuth: true }
      },
      {
        path: 'ticket/detail/:id',
        name: 'TicketDetail',
        component: () => import('@/views/Ticket/Detail.vue'),
        meta: { title: '工单详情', requiresAuth: true }
      },
      {
        path: 'system/user',
        name: 'UserManage',
        component: () => import('@/views/System/User.vue'),
        meta: { title: '用户管理', requiresAuth: true, roles: ['admin'] }
      },
      {
        path: 'system/role',
        name: 'RoleManage',
        component: () => import('@/views/System/Role.vue'),
        meta: { title: '角色管理', requiresAuth: true, roles: ['admin'] }
      },
      {
        path: 'system/dept',
        name: 'DeptManage',
        component: () => import('@/views/System/Dept.vue'),
        meta: { title: '部门管理', requiresAuth: true, roles: ['admin'] }
      },
      {
        path: 'system/api',
        name: 'ApiConfig',
        component: () => import('@/views/System/ApiConfig.vue'),
        meta: { title: 'API配置', requiresAuth: true, roles: ['admin'] }
      },
      {
        path: 'statistics/dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Statistics/Dashboard.vue'),
        meta: { title: '数据看板', requiresAuth: true }
      },
      {
        path: 'statistics/screen',
        name: 'Screen',
        component: () => import('@/views/Statistics/Screen.vue'),
        meta: { title: '大屏展示', requiresAuth: true }
      },
      {
        path: 'profile/info',
        name: 'Profile',
        component: () => import('@/views/Profile/Info.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
})

let isFetchingUserInfo = false
let hasFetchedUserInfo = false

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? to.meta.title + ' - 智能工单系统' : '智能工单系统'
  
  const token = getToken()
  
  if (!token) {
    isFetchingUserInfo = false
    hasFetchedUserInfo = false
  }
  
  if (to.meta.requiresAuth === false) {
    if (token) {
      next({ path: '/home' })
    } else {
      next()
    }
    return
  }
  
  if (!token) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }
  
  const hasUserInfo = store.state.user && store.state.user.id
  const hasRoles = store.state.roles && store.state.roles.length > 0
  
  if (!hasUserInfo && !hasFetchedUserInfo) {
    if (isFetchingUserInfo) {
      next(false)
      return
    }
    
    isFetchingUserInfo = true
    
    try {
      await store.dispatch('getInfo')
      hasFetchedUserInfo = true
      
      if (to.meta.roles && to.meta.roles.length > 0) {
        const hasRole = to.meta.roles.some(role => 
          store.state.roles?.some(r => r.roleKey === role)
        )
        if (!hasRole) {
          next({ path: '/home' })
          return
        }
      }
      
      next()
    } catch (error) {
      console.error('Get user info error:', error)
      await store.dispatch('logout')
      isFetchingUserInfo = false
      hasFetchedUserInfo = false
      next({ path: '/login' })
    } finally {
      isFetchingUserInfo = false
    }
  } else {
    if (to.meta.roles && to.meta.roles.length > 0) {
      const hasRole = to.meta.roles.some(role => 
        store.state.roles?.some(r => r.roleKey === role)
      )
      if (!hasRole) {
        next({ path: '/home' })
        return
      }
    }
    next()
  }
})

export function resetUserInfoFlag() {
  hasFetchedUserInfo = false
  isFetchingUserInfo = false
}

export default router
