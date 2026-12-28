
import request from './request'

// 用户登录
export function loginApi(data) {
    return request({
        url: '/auth/login',
        method: 'post',
        data
    })
}

// 获取当前登录用户
export function getCurrentUserApi() {
    return request({
        url: '/auth/current',
        method: 'get'
    })
}

// 退出登录
export function logoutApi() {
    return request({
        url: '/auth/logout',
        method: 'post'
    })
}
