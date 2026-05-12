import request from '@/utils/request'

export const organizationApi = {
  list(params = {}) {
    return request.get('/organizations', { params })
  },
}
