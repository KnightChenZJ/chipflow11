
import request from './request'

// 查询指定版本的全部工序
export function getProcessStepsApi(versionId) {
    return request.get(`/process-route-versions/${versionId}/steps`)
}

// 新增工序
export function createProcessStepApi(versionId, data) {
    return request.post(
        `/process-route-versions/${versionId}/steps`,
        data
    )
}

// 修改工序
export function updateProcessStepApi(id, data) {
    return request.put(`/process-steps/${id}`, data)
}

// 删除工序
export function deleteProcessStepApi(id) {
    return request.delete(`/process-steps/${id}`)
}
