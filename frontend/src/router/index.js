import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', noAuth: true }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '仪表盘', icon: 'StatsChartOutline' }
      },
      {
        path: 'book',
        name: 'Book',
        component: () => import('@/views/book/index.vue'),
        meta: { title: '图书管理', icon: 'BookOutline', permission: 'book:view' }
      },
      {
        path: 'category',
        name: 'Category',
        component: () => import('@/views/category/index.vue'),
        meta: { title: '分类管理', icon: 'FolderOutline', permission: 'category:view' }
      },
      {
        path: 'borrow',
        name: 'Borrow',
        component: () => import('@/views/borrow/index.vue'),
        meta: { title: '借阅管理', icon: 'SwapHorizontalOutline', permission: 'borrow:view' }
      },
      {
        path: 'reservation',
        name: 'Reservation',
        component: () => import('@/views/reservation/index.vue'),
        meta: { title: '预约管理', icon: 'CalendarOutline', permission: 'reservation:view' }
      },
      {
        path: 'notification',
        name: 'Notification',
        component: () => import('@/views/notification/index.vue'),
        meta: { title: '通知管理', icon: 'NotificationsOutline', permission: 'notification:view' }
      },
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户管理', icon: 'PeopleOutline', permission: 'user:view' }
      },
      {
        path: 'ai-chat',
        name: 'AiChat',
        component: () => import('@/views/ai/chat.vue'),
        meta: { title: 'AI助手', icon: 'ChatbubbleEllipsesOutline', hidden: true }
      },
      {
        path: 'ai-config',
        name: 'AiConfig',
        component: () => import('@/views/ai/config.vue'),
        meta: { title: 'AI配置', icon: 'SettingsOutline', permission: 'ai:config' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人信息', hidden: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  document.title = `${to.meta.title || '图书管理系统'} - 图书管理系统`

  if (to.meta.noAuth) {
    next()
    return
  }

  const token = localStorage.getItem('token')
  if (!token) {
    next('/login')
    return
  }

  // 路由级权限校验
  if (to.meta.permission) {
    const { useUserStore } = await import('@/stores/user')
    const userStore = useUserStore()

    // 确保用户信息已加载
    if (!userStore.userInfo) {
      try {
        await userStore.fetchUserInfo()
      } catch (e) {
        next('/login')
        return
      }
    }

    if (!userStore.hasPermission(to.meta.permission)) {
      next('/dashboard')
      return
    }
  }

  next()
})

export default router
