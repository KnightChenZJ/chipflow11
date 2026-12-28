
import request from './request'

// 为工序任务分配设备
export function assignEquipmentApi(taskId, equipmentId) {
    return request({
        url: `/operation-tasks/${taskId}/equipment`,
        method: 'put',
        params: {
            equipmentId
        }
    })
}
