import { createRouter, createWebHistory } from 'vue-router'

import LoginView from '@/views/LoginView.vue'
import LayoutView from '@/views/LayoutView.vue'
import DashboardView from '@/views/DashboardView.vue'
import AccountCreateView from '@/views/AccountCreateView.vue'
import AccountQueryView from '@/views/AccountQueryView.vue'
import MoneyOperationView from '@/views/MoneyOperationView.vue'
import TransferView from '@/views/TransferView.vue'
import TransactionRecordView from '@/views/TransactionRecordView.vue'
import CreateUserView from "@/views/CreateUserView.vue";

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
          component: AccountCreateView,
          meta: {
            roles: ['ADMIN', 'TELLER']
          }
        },
        {
          path: 'account/query',
          component: AccountQueryView
        },
        {
          path: 'account/money',
          component: MoneyOperationView,
          meta: {
            roles: ['ADMIN', 'TELLER']
          }
        },
        {
          path: 'transfer',
          component: TransferView,
          meta: {
            roles: ['ADMIN', 'TELLER']
          }
        },
        {
          path: 'records',
          component: TransactionRecordView
        },
        {
          path: 'users/create',
          component: CreateUserView,
          meta: {
            roles: ['ADMIN']
          }
        }
      ]
    }
  ]
})

router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  const userInfoStr = localStorage.getItem('userInfo')

  let userInfo = {}

  if (userInfoStr) {
    try {
      userInfo = JSON.parse(userInfoStr)
    } catch (error) {
      userInfo = {}
    }
  }

  if (to.meta.requiresAuth && !token) {
    return '/login'
  }

  if (to.path === '/login' && token) {
    return '/dashboard'
  }

  if (to.meta.roles) {
    const currentRole = userInfo.role

    if (!to.meta.roles.includes(currentRole)) {
      return '/dashboard'
    }
  }

  return true
})

export default router
