import axios from 'axios'
import { ElMessage } from 'element-plus'

const http = axios.create({
  baseURL: '/api',
  timeout: 10000
})

http.interceptors.response.use(
  response => {
    const result = response.data
    if (result && result.success === false) {
      ElMessage.error(result.message || '操作失败')
      return Promise.reject(result)
    }
    return result.data
  },
  error => {
    ElMessage.error(error.response?.data?.message || '网络请求失败，请确认后端是否启动')
    return Promise.reject(error)
  }
)

export default http
