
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

// 修改设备
export function updateEquipmentApi(id, data) {
    return request({
        url: `/equipments/${id}`,
        method: 'put',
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

// 查询所有启用的生产线
export function getActiveProductionLinesApi() {
    return request({
        url: '/production-lines/active',
        method: 'get'
    })
}
