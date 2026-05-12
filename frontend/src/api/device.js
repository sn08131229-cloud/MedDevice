import request from '@/utils/request'

export const deviceApi = {
  list(params = {}) {
    return request.get('/devices', { params })
  },
  create(data) {
    return request.post('/devices', data)
  },
  detail(deviceCode) {
    return request.get(`/devices/${deviceCode}`)
  },
  flows(deviceCode) {
    return request.get(`/devices/${deviceCode}/flows`)
  },
}
