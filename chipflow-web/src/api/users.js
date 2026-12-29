import request from './request'

// 分页查询用户
export function getUserPageApi(params) {
    return request({
        url: '/users',
        method: 'get',
        params
    })
}

// 新增用户
export function createUserApi(data) {
    return request({
        url: '/users',
        method: 'post',
        data
    })
}

// 修改用户账号状态
export function updateUserStatusApi(userId, status) {
    return request({
        url: `/users/${userId}/status`,
        method: 'put',
        data: {
            status
        }
    })
}