
import request from './request'

// 查询指定工艺路线的所有版本
export function getProcessRouteVersionsApi(routeId) {
    return request({
        url: `/process-routes/${routeId}/versions`,
        method: 'get'
    })
}

// 查询版本详情
export function getProcessRouteVersionByIdApi(id) {
    return request({
        url: `/process-route-versions/${id}`,
        method: 'get'
    })
}

// 创建工艺路线版本
export function createProcessRouteVersionApi(routeId, data) {
    return request({
        url: `/process-routes/${routeId}/versions`,
        method: 'post',
        data
    })
}

// 修改工艺路线版本
export function updateProcessRouteVersionApi(id, data) {
    return request({
        url: `/process-route-versions/${id}`,
        method: 'put',
        data
    })
}

// 发布版本
export function releaseProcessRouteVersionApi(id) {
    return request({
        url: `/process-route-versions/${id}/release`,
        method: 'put'
    })
}

// 废弃版本
export function obsoleteProcessRouteVersionApi(id) {
    return request({
        url: `/process-route-versions/${id}/obsolete`,
        method: 'put'
    })
}
