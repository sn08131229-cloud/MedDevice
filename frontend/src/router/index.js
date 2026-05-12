import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginView.vue'),
    meta: {
      requiresAuth: false,
      title: '登录',
    },
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    meta: {
      requiresAuth: true,
    },
    children: [
      {
        path: '',
        redirect: '/dashboard',
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/DashboardView.vue'),
        meta: {
          title: '仪表盘',
          icon: 'DataLine',
        },
      },
      {
        path: 'devices',
        name: 'Devices',
        component: () => import('@/views/DeviceView.vue'),
        meta: {
          title: '设备管理',
          icon: 'Monitor',
        },
      },
      {
        path: 'purchase',
        name: 'Purchase',
        component: () => import('@/views/PurchaseView.vue'),
        meta: {
          title: '采购管理',
          icon: 'ShoppingCart',
        },
      },
      {
        path: 'borrow',
        name: 'Borrow',
        component: () => import('@/views/BorrowView.vue'),
        meta: {
          title: '借用管理',
          icon: 'Switch',
        },
      },
      {
        path: 'flows',
        name: 'Flows',
        component: () => import('@/views/FlowView.vue'),
        meta: {
          title: '流转记录',
          icon: 'Connection',
        },
      },
      {
        path: 'regulator',
        name: 'Regulator',
        component: () => import('@/views/RegulatorView.vue'),
        meta: {
          title: '监管查验',
          icon: 'View',
          roles: ['ADMIN', 'REGULATOR'],
        },
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/UserView.vue'),
        meta: {
          title: '用户与权限',
          icon: 'User',
          roles: ['ADMIN'],
        },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/',
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to) => {
  document.title = to.meta.title
    ? `${to.meta.title} - 医疗器械流转查验平台`
    : '医疗器械流转查验平台'

  const authStore = useAuthStore()

  if (to.meta.requiresAuth !== false && !authStore.isLoggedIn) {
    return {
      path: '/login',
      query: {
        redirect: to.fullPath,
      },
    }
  }

  if (to.path === '/login' && authStore.isLoggedIn) {
    return {
      path: '/dashboard',
    }
  }

  if (to.meta.roles && !to.meta.roles.includes(authStore.role)) {
    return {
      path: '/dashboard',
    }
  }

  return true
})

export default router
