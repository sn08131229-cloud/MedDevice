import request from '@/utils/request'

export const userApi = {
  list(params = {}) {
    return request.get('/users', { params })
  },
  create(data) {
    return request.post('/users', data)
  },
  updateStatus(userId, status) {
    return request.patch(`/users/${userId}/status`, { status })
  },
  remove(userId) {
    return request.delete(`/users/${userId}`)
  },
}
