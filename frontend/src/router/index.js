import Vue from 'vue'
import VueRouter from 'vue-router'
import Login from '../views/Login.vue'
import StudentHome from '../views/StudentHome.vue'
import AdminHome from '../views/AdminHome.vue'
import AdminDashboard from '../views/AdminDashboard.vue'
import NotificationCenter from '../views/NotificationCenter.vue'
import NotificationSettings from '../views/NotificationSettings.vue'
import PlagiarismReport from '../views/PlagiarismReport.vue'
import OperationLog from '../views/OperationLog.vue'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/student',
    name: 'StudentHome',
    component: StudentHome,
    meta: { requiresAuth: true, role: 'ROLE_STUDENT' }
  },
  {
    path: '/admin',
    name: 'AdminHome',
    component: AdminHome,
    meta: { requiresAuth: true, role: 'ROLE_ADMIN' }
  },
  {
    path: '/notifications',
    name: 'NotificationCenter',
    component: NotificationCenter,
    meta: { requiresAuth: true }
  },
  {
    path: '/notification-settings',
    name: 'NotificationSettings',
    component: NotificationSettings,
    meta: { requiresAuth: true }
  },
  {
    path: '/plagiarism-report',
    name: 'PlagiarismReport',
    component: PlagiarismReport,
    meta: { requiresAuth: true, role: 'ROLE_ADMIN' }
  },
  {
    path: '/admin-dashboard',
    name: 'AdminDashboard',
    component: AdminDashboard,
    meta: { requiresAuth: true, role: 'ROLE_ADMIN' }
  },
  {
    path: '/operation-log',
    name: 'OperationLog',
    component: OperationLog,
    meta: { requiresAuth: true, role: 'ROLE_ADMIN' }
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')

  // 需要认证的页面
  if (to.meta.requiresAuth) {
    if (!token) {
      // 没有token，跳转到登录页
      next('/login')
    } else if (to.meta.role && to.meta.role !== role) {
      // 角色不匹配，清除token并跳转到登录页
      localStorage.clear()
      next('/login')
    } else {
      // 有token且角色匹配，放行（token有效性由后端验证）
      next()
    }
  } else {
    // 不需要认证的页面（如登录页）
    // 直接放行，不做自动跳转，避免循环
    next()
  }
})

export default router
