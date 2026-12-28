
import request from './request'

// 查询全部工艺路线
export function getProcessRoutesApi() {
    return request({
        url: '/process-routes',
        method: 'get'
    })
}

// 查询单条工艺路线
export function getProcessRouteByIdApi(id) {
    return request({
        url: `/process-routes/${id}`,
        method: 'get'
    })
}

// 新增工艺路线
export function createProcessRouteApi(data) {
    return request({
        url: '/process-routes',
        method: 'post',
        data
    })
}

// 修改工艺路线
export function updateProcessRouteApi(id, data) {
    return request({
        url: `/process-routes/${id}`,
        method: 'put',
        data
    })
}

// 停用工艺路线
export function disableProcessRouteApi(id) {
    return request({
        url: `/process-routes/${id}`,
        method: 'delete'
    })
}
