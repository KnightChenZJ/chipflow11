import request from './request'

export function searchChips(params) {
    return request.get('/chips', { params })
}

export function getChipDetail(id) {
    return request.get(`/chips/${id}`)
}

export function registerChips(data) {
    return request.post('/chips', data)
}
