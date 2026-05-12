import request from '@/utils/request'

export const authApi = {
  login(data) {
    return request.post('/login', data)
  },
  loginAccounts() {
    return request.get('/login/accounts')
  },
}
