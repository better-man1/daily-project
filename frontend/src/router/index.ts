import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/LoginView.vue'),
      meta: { title: '登录', public: true }
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('@/views/RegisterView.vue'),
      meta: { title: '注册', public: true }
    },
    {
      path: '/',
      component: () => import('@/layout/AppLayout.vue'),
      redirect: '/plan',
      children: [
        {
          path: 'plan',
          name: 'Plan',
          component: () => import('@/views/PlanView.vue'),
          meta: { title: '每日计划', icon: 'Calendar' },
        },
        {
          path: 'calendar',
          name: 'Calendar',
          component: () => import('@/views/CalendarView.vue'),
          meta: { title: '时光日历', icon: 'DateAnalysis' },
        },
        {
          path: 'goal',
          name: 'Goal',
          component: () => import('@/views/GoalView.vue'),
          meta: { title: '目标管理', icon: 'Flag' },
        },
        {
          path: 'excerpt',
          name: 'Excerpt',
          component: () => import('@/views/ExcerptView.vue'),
          meta: { title: '每日摘录', icon: 'Reading' },
        },
        {
          path: 'accounting',
          name: 'Accounting',
          component: () => import('@/views/AccountingView.vue'),
          meta: { title: '每日记账', icon: 'Wallet' },
        },
        {
          path: 'summary',
          name: 'Summary',
          component: () => import('@/views/SummaryView.vue'),
          meta: { title: '每日总结', icon: 'EditPen' },
        },
        {
          path: 'analytics',
          name: 'Analytics',
          component: () => import('@/views/AnalyticsView.vue'),
          meta: { title: '数据统计', icon: 'DataLine' },
        },
        {
          path: 'ai',
          name: 'AI',
          component: () => import('@/views/AiView.vue'),
          meta: { title: 'AI 助手', icon: 'Cpu' },
        },
        {
          path: 'admin/users',
          name: 'UserManagement',
          component: () => import('@/views/UserManagementView.vue'),
          meta: { title: '用户管理', icon: 'User', adminOnly: true },
        },
        {
          path: 'admin/config',
          name: 'SystemConfig',
          component: () => import('@/views/SystemConfigView.vue'),
          meta: { title: '系统配置', icon: 'Setting', adminOnly: true },
        },
      ],
    },
  ],
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (!to.meta.public && !userStore.isLoggedIn()) {
    next('/login')
  } else if (to.meta.adminOnly && userStore.user?.role !== 'ADMIN') {
    next('/')
  } else {
    next()
  }
})

// 设置页面标题
router.afterEach((to) => {
  document.title = `${to.meta.title ?? ''} — 每日追踪`
})

export default router
