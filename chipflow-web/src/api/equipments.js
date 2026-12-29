
import request from './request'

// 查询全部设备
export function getEquipmentsApi() {
    return request({
        url: '/equipments',
        method: 'get'
    })
}

// 根据设备 ID 查询详情
export function getEquipmentByIdApi(id) {
    return request({
        url: `/equipments/${id}`,
        method: 'get'
    })
}

// 新增设备
export function createEquipmentApi(data) {
    return request({
        url: '/equipments',
        method: 'post',
        data
    })
}


// 删除设备
export function deleteEquipmentApi(id) {
    return request({
        url: `/equipments/${id}`,
        method: 'delete'
    })
}

// 开始设备维护
export function startMaintenanceApi(id, data) {
    return request({
        url: `/equipments/${id}/maintenance`,
        method: 'post',
        data
    })
}

// 完成设备维护
export function completeMaintenanceApi(id, data) {
    return request({
        url: `/equipments/${id}/maintenance/complete`,
        method: 'post',
        data
    })
}

// 查询设备维护历史
export function getMaintenanceRecordsApi(id) {
    return request({
        url: `/equipments/${id}/maintenance-records`,
        method: 'get'
    })
}

// 停用设备
export function disableEquipmentApi(id) {
    return request({
        url: `/equipments/${id}/disable`,
        method: 'post'
    })
}

// 恢复设备
export function restoreEquipmentApi(id) {
    return request({
        url: `/equipments/${id}/restore`,
        method: 'post'
    })
}

// 查询所有启用的生产线
export function getActiveProductionLinesApi() {
    return request({
        url: '/production-lines/active',
        method: 'get'
    })
}
