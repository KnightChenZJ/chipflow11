import request from './request'

export function chatWithAiApi(message) {
    return request({
        url: '/ai/chat',
        method: 'post',
        data: { message }
    })
}
