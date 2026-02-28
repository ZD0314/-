import axios from 'axios'
import { ElMessage } from 'element-plus'

// 创建 axios 实例
const request = axios.create({
    baseURL: '/api', // 触发 vite.config.js 的代理
    timeout: 60000
})

// 请求拦截器 (后续在这里加 Token)
request.interceptors.request.use(config => {
    config.headers['Content-Type'] = 'application/json;charset=utf-8';
    return config
}, error => {
    return Promise.reject(error)
})

// 响应拦截器
request.interceptors.response.use(response => {
    let res = response.data;
    // 如果返回是字符串，尝试转 JSON
    if (typeof res === 'string') {
        res = res ? JSON.parse(res) : res
    }

    // 根据后端的 code 判断 (这里假设 200 是成功)
    if (res.code === 200) {
        return res;
    } else {
        ElMessage.error(res.msg || '系统接口异常');
        return Promise.reject(res.msg);
    }
}, error => {
    console.log('err' + error) // for debug
    ElMessage.error(error.message || '网络连接超时');
    return Promise.reject(error)
})

export default request