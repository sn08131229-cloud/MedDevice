import request from '@/utils/request'

export const borrowApi = {
  list() {
    return request.get('/borrow/list')
  },
  apply(data) {
    return request.post('/borrow/apply', data)
  },
  approve(data) {
    return request.post('/borrow/approve', data)
  },
  reject(data) {
    return request.post('/borrow/reject', data)
  },
  lend(data) {
    return request.post('/borrow/lend', data)
  },
  receive(data) {
    return request.post('/borrow/receive', data)
  },
  returnApply(data) {
    return request.post('/borrow/return/apply', data)
  },
  returnConfirm(data) {
    return request.post('/borrow/return/confirm', data)
  },
}
