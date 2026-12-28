
import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
    baseURL: '/api',
    timeout: 15000,
    withCredentials: true,
    headers: {
        'Content-Type': 'application/json'
    }
})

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

        if (status === 401) {
            // 登录接口自身的 401 由登录页面处理
            if (!error.config?.url?.includes('/auth/login')) {
                if (window.location.pathname !== '/login') {
                    window.location.href = '/login'
                }
            }
        } else if (status === 403) {
            ElMessage.error('没有权限执行此操作')
        } else if (status >= 500) {
            ElMessage.error('服务器内部错误，请检查后端日志')
        } else if (!error.response) {
            ElMessage.error('无法连接服务器，请检查后端是否启动')
        }

        return Promise.reject(error)
    }
)

export default request
