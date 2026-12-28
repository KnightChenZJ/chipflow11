
import request from './request'

// 查询全部生产批次
export function getProductionLotsApi() {
    return request({
        url: '/production-lots',
        method: 'get'
    })
}

// 根据工单 ID 查询生产批次
export function getProductionLotsByWorkOrderIdApi(workOrderId) {
    return request({
        url: `/production-lots/work-order/${workOrderId}`,
        method: 'get'
    })
}

// 根据批次 ID 查询详情
export function getProductionLotByIdApi(id) {
    return request({
        url: `/production-lots/${id}`,
        method: 'get'
    })
}

// 创建生产批次
export function createProductionLotApi(data) {
    return request({
        url: '/production-lots',
        method: 'post',
        data
    })
}

// 修改生产批次
export function updateProductionLotApi(id, data) {
    return request({
        url: `/production-lots/${id}`,
        method: 'put',
        data
    })
}

// 启动生产批次
export function startProductionLotApi(id) {
    return request({
        url: `/production-lots/${id}/start`,
        method: 'put'
    })
}

// 暂停生产批次
export function holdProductionLotApi(id) {
    return request({
        url: `/production-lots/${id}/hold`,
        method: 'put'
    })
}

// 恢复生产批次
export function resumeProductionLotApi(id) {
    return request({
        url: `/production-lots/${id}/resume`,
        method: 'put'
    })
}

// 删除生产批次
export function deleteProductionLotApi(id) {
    return request({
        url: `/production-lots/${id}`,
        method: 'delete'
    })
}


// 根据生产批次 ID 查询全部工序任务
export function getOperationTasksByLotIdApi(lotId) {
    return request({
        url: `/production-lots/${lotId}/operation-tasks`,
        method: 'get'
    })
}

// 为没有工序任务的生产中批次补生成任务
export function generateMissingOperationTasksApi(lotId) {
    return request({
        url: `/production-lots/${lotId}/operation-tasks/generate`,
        method: 'post'
    })
}


