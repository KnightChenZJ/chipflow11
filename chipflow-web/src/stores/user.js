
import { defineStore } from 'pinia'
import {
    loginApi,
    getCurrentUserApi,
    logoutApi
} from '../api/auth'

export const useUserStore = defineStore('user', {
    state: () => ({
        userInfo: null,
        initialized: false
    }),

    getters: {
        isLoggedIn: state => !!state.userInfo,
        username: state => state.userInfo?.username || '',
        realName: state => state.userInfo?.realName || '用户',
        roleCodes: state => state.userInfo?.roleCodes || [],
        hasAnyRole: state => (roles = []) => {
            if (!roles || roles.length === 0) return true
            const userRoles = state.userInfo?.roleCodes || []
            if (userRoles.includes('ADMIN')) return true
            return roles.some(role => userRoles.includes(role))
        },
        defaultHomePath: state => {
            const userRoles = state.userInfo?.roleCodes || []
            if (userRoles.includes('ADMIN')) return '/dashboard'
            if (userRoles.includes('ENGINEER')) return '/products'
            if (userRoles.includes('PRODUCTION')) return '/production-lots'
            if (userRoles.includes('QUALITY')) return '/chips'
            if (userRoles.includes('EQUIPMENT')) return '/equipments'
            return '/dashboard'
        }
    },

    actions: {
        async login(form) {
            const response = await loginApi(form)

            // 兼容 ApiResponse.data 包装格式
            const result = response?.data ?? response

            // 登录成功后重新获取服务端 Session 对应的用户
            await this.fetchCurrentUser()

            return result
        },

        async fetchCurrentUser() {
            try {
                const response = await getCurrentUserApi()
                const result = response?.data ?? response

                this.userInfo = result?.user ?? result
                this.initialized = true

                return this.userInfo
            } catch (error) {
                this.userInfo = null
                this.initialized = true
                throw error
            }
        },

        async logout() {
            try {
                await logoutApi()
            } finally {
                this.userInfo = null
                this.initialized = true
            }
        }
    }
})
