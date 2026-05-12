import request from '@/utils/request'

export const aiApi = {
  formFill(data) {
    return request.post('/ai/form-fill', data)
  },
}
