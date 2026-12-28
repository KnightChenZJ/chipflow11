
import request from './request'

// 查询全部生产报工记录
export function getProductionReportsApi() {
    return request({
        url: '/production-reports',
        method: 'get'
    })
}

// 根据工序任务查询报工记录
export function getProductionReportsByTaskIdApi(taskId) {
    return request({
        url: `/production-reports/tasks/${taskId}`,
        method: 'get'
    })
}

// 开始执行工序任务
export function startProductionTaskApi(taskId) {
    return request({
        url: `/production-reports/tasks/${taskId}/start`,
        method: 'put'
    })
}

// 提交阶段生产报工
export function submitProductionReportApi(data) {
    return request({
        url: '/production-reports',
        method: 'post',
        data
    })
}

// 确认工序完工
export function completeProductionTaskApi(taskId) {
    return request({
        url: `/production-reports/tasks/${taskId}/complete`,
        method: 'put'
    })
}
