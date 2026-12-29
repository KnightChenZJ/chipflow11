import axios from 'axios'
import { ElMessage } from 'element-plus'

const STATUS_MESSAGES = {
    400: '提交的信息有误，请检查填写内容后重试',
    401: '登录已过期，请重新登录',
    403: '没有权限执行此操作',
    404: '请求的资源不存在，可能已被删除',
    409: '数据已存在或发生冲突，请刷新页面后重试',
    422: '数据校验未通过，请检查填写内容',
    500: '服务器开小差了，请稍后再试',
    502: '服务暂时不可用，请稍后再试',
    503: '服务正在维护或重启中，请稍后再试',
    504: '服务器响应超时，请稍后再试'
}

const request = axios.create({
    baseURL: '/api',
    timeout: 15000,
    withCredentials: true,
    headers: {
        'Content-Type': 'application/json'
    }
})

// 统一把技术性错误转为友好的中文提示
function resolveFriendlyMessage(error) {
    const response = error.response
    const status = response?.status
    const isLoginApi = error.config?.url?.includes('/auth/login')

    // 1. 优先使用后端返回的具体中文业务提示
    const backendMsg = response?.data?.message || response?.data?.msg
    if (typeof backendMsg === 'string' && backendMsg.trim()) {
        // 过滤掉可能混入的英文状态码提示
        if (!/status code \d+/i.test(backendMsg)) {
            return backendMsg.trim()
        }
    }

    // 2. 无响应（断网 / 超时 / 后端未启动）
    if (!response) {
        if (error.code === 'ECONNABORTED' || /timeout/i.test(error.message || '')) {
            return '请求超时，请检查网络或稍后重试'
        }
        return '无法连接服务器，请确认后端服务已启动'
    }

    // 3. 登录接口 401 给出更贴切提示
    if (status === 401 && isLoginApi) {
        return '用户名或密码错误，或账号已停用'
    }

    // 4. 根据状态码映射友好提示
    if (STATUS_MESSAGES[status]) {
        return STATUS_MESSAGES[status]
    }
    if (status >= 500) {
        return '服务器开小差了，请稍后再试'
    }
    if (status >= 400) {
        return '操作未能完成，请检查输入或刷新后重试'
    }

    return '操作失败，请稍后重试'
}

// 请求拦截器
request.interceptors.request.use(
    config => config,
    error => Promise.reject(error)
)

// 响应拦截器
request.interceptors.response.use(
    response => response.data,
    error => {
        const status = error.response?.status
        const friendlyMessage = resolveFriendlyMessage(error)

        // 重写 error.message，确保所有页面 catch 中不会再显示 "Request failed with status code xxx"
        error.message = friendlyMessage

        if (status === 401) {
            // 登录接口自身的 401 由登录页面处理
            if (!error.config?.url?.includes('/auth/login')) {
                if (window.location.pathname !== '/login') {
                    window.location.href = '/login'
                }
            }
        } else if (status === 403 || status >= 500 || !error.response) {
            ElMessage.error(friendlyMessage)
        }

        return Promise.reject(error)
    }
)

export default request
