import { createRouter, createWebHistory } from 'vue-router'

import LoginView from '@/views/LoginView.vue'
import LayoutView from '@/views/LayoutView.vue'
import DashboardView from '@/views/DashboardView.vue'
import AccountCreateView from '@/views/AccountCreateView.vue'
import AccountQueryView from '@/views/AccountQueryView.vue'
import MoneyOperationView from '@/views/MoneyOperationView.vue'
import TransferView from '@/views/TransferView.vue'
import TransactionRecordView from '@/views/TransactionRecordView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/dashboard'
    },
    {
      path: '/login',
      component: LoginView
    },
    {
      path: '/',
      component: LayoutView,
      meta: {
        requiresAuth: true
      },
      children: [
        {
          path: 'dashboard',
          component: DashboardView
        },
        {
          path: 'account/create',
          component: AccountCreateView
        },
        {
          path: 'account/query',
          component: AccountQueryView
        },
        {
          path: 'account/money',
          component: MoneyOperationView
        },
        {
          path: 'transfer',
          component: TransferView
        },
        {
          path: 'records',
          component: TransactionRecordView
        }
      ]
    }
  ]
})

router.beforeEach((to) => {
  const token = localStorage.getItem('token')

  if (to.meta.requiresAuth && !token) {
    return '/login'
  }

  if (to.path === '/login' && token) {
    return '/dashboard'
  }

  return true
})

export default router
