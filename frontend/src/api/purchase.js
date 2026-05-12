import request from '@/utils/request'

export const purchaseApi = {
  list() {
    return request.get('/purchase/list')
  },
  apply(data) {
    return request.post('/purchase/apply', data)
  },
  approve(data) {
    return request.post('/purchase/approve', data)
  },
  reject(data) {
    return request.post('/purchase/reject', data)
  },
  receive(data) {
    return request.post('/purchase/receive', data)
  },
}
