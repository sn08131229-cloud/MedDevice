import request from '@/utils/request'

export const dashboardApi = {
  stats() {
    return request.get('/dashboard/stats')
  },
}
