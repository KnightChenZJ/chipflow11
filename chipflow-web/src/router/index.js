
import { createRouter, createWebHistory } from 'vue-router'

import MainLayout from '../layout/MainLayout.vue'

const routes = [
    {
        path: '/login',
        component: () => import('../views/login/Login.vue')
    },
    {
        path: '/',
        component: MainLayout,
        redirect: '/dashboard',
        children: [
            {
                path: 'dashboard',
                component: () => import('../views/dashboard/Dashboard.vue')
            },
            {
                path: 'products',
                component: () => import('../views/products/Products.vue')
            },
            {
                path: 'process-routes',
                component: () => import('../views/process-routes/ProcessRoutes.vue')
            },
            {
                path: 'work-orders',
                component: () => import('../views/work-orders/WorkOrders.vue')
            },
            {
                path: 'production-lots',
                component: () => import('../views/production-lots/ProductionLots.vue')
            },
            {
                path: 'equipments',
                component: () => import('../views/equipments/Equipments.vue')
            },

            {
                path: 'operation-tasks',
                component: () => import('../views/operation-tasks/OperationTasks.vue')
            },
            {
                path: 'production-reports',
                component: () => import('../views/production-reports/ProductionReports.vue')
            },
            {
                path: 'chips',
                component: () => import('../views/chips/Chips.vue')
            },
            {
                path: 'users',
                component: () => import('../views/users/Users.vue')
            }
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

import { useUserStore } from '../stores/user'

// 登录状态验证
router.beforeEach(async (to) => {
    const userStore = useUserStore()

    if (to.path === '/login') {
        // 已登录用户访问登录页时，直接进入首页
        if (!userStore.initialized) {
            try {
                await userStore.fetchCurrentUser()
            } catch {
                // 未登录，允许进入登录页面
            }
        }

        if (userStore.isLoggedIn) {
            return '/dashboard'
        }

        return true
    }

    // 业务页面必须登录
    if (!userStore.initialized) {
        try {
            await userStore.fetchCurrentUser()
        } catch {
            return '/login'
        }
    }

    if (!userStore.isLoggedIn) {
        return '/login'
    }

    return true
})


export default router
