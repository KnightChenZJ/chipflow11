import request from './request'

// 查询物联网监控统计
export function getIotOverviewApi() {
    return request({
        url: '/iot/overview',
        method: 'get'
    })
}

// 查询所有已接入 IoTDA 的设备
export function getIotEquipmentsApi() {
    return request({
        url: '/iot/equipments',
        method: 'get'
    })
}

// 查询指定设备最新遥测数据
export function getIotLatestApi(equipmentId) {
    return request({
        url: `/iot/equipments/${equipmentId}/latest`,
        method: 'get'
    })
}

// 查询指定设备历史遥测数据
export function getIotHistoryApi(equipmentId, limit = 100) {
    return request({
        url: `/iot/equipments/${equipmentId}/history`,
        method: 'get',
        params: { limit }
    })
}

// 查询当前故障设备
export function getIotAlarmsApi(limit = 20) {
    return request({
        url: '/iot/alarms',
        method: 'get',
        params: { limit }
    })
}