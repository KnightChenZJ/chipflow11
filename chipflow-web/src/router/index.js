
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
                component: () => import('../views/dashboard/Dashboard.vue'),
                meta: { roles: ['ADMIN'] }
            },
            {
                path: 'products',
                component: () => import('../views/products/Products.vue'),
                meta: { roles: ['ADMIN', 'ENGINEER'] }
            },
            {
                path: 'process-routes',
                component: () => import('../views/process-routes/ProcessRoutes.vue'),
                meta: { roles: ['ADMIN', 'ENGINEER'] }
            },
            {
                path: 'work-orders',
                component: () => import('../views/work-orders/WorkOrders.vue'),
                meta: { roles: ['ADMIN'] }
            },
            {
                path: 'production-lots',
                component: () => import('../views/production-lots/ProductionLots.vue'),
                meta: { roles: ['ADMIN', 'PRODUCTION'] }
            },
            {
                path: 'equipments',
                component: () => import('../views/equipments/Equipments.vue'),
                meta: { roles: ['ADMIN', 'EQUIPMENT'] }
            },

            {
                path: 'iot-monitor',
                component: () => import('../views/iot-monitor/IoTMonitor.vue'),
                meta: { roles: ['ADMIN', 'EQUIPMENT'] }
            },


            {
                path: 'operation-tasks',
                component: () => import('../views/operation-tasks/OperationTasks.vue'),
                meta: { roles: ['ADMIN', 'PRODUCTION'] }
            },
            {
                path: 'production-reports',
                component: () => import('../views/production-reports/ProductionReports.vue'),
                meta: { roles: ['ADMIN', 'PRODUCTION'] }
            },
            {
                path: 'chips',
                component: () => import('../views/chips/Chips.vue'),
                meta: { roles: ['ADMIN', 'QUALITY'] }
            },
            {
                path: 'users',
                component: () => import('../views/users/Users.vue'),
                meta: { roles: ['ADMIN'] }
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
            return userStore.defaultHomePath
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

    if (to.path === '/') {
        return userStore.defaultHomePath
    }

    if (to.meta?.roles && !userStore.hasAnyRole(to.meta.roles)) {
        return userStore.defaultHomePath
    }

    return true
})


export default router
