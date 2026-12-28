
import request from './request'

// 查询全部产品
export function getProductsApi() {
    return request({
        url: '/products',
        method: 'get'
    })
}

// 根据 ID 查询产品
export function getProductByIdApi(id) {
    return request({
        url: `/products/${id}`,
        method: 'get'
    })
}

// 新增产品
export function createProductApi(data) {
    return request({
        url: '/products',
        method: 'post',
        data
    })
}

// 修改产品
export function updateProductApi(id, data) {
    return request({
        url: `/products/${id}`,
        method: 'put',
        data
    })
}

// 删除产品
export function deleteProductApi(id) {
    return request({
        url: `/products/${id}`,
        method: 'delete'
    })
}
