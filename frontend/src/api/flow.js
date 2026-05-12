import request from '@/utils/request'

export const flowApi = {
  list(params = {}) {
    return request.get('/flows', { params })
  },
  byTxHash(txHash) {
    return request.get(`/flows/byTxHash/${txHash}`)
  },
  verify(flowId) {
    return request.get(`/flows/verify/${flowId}`)
  },
}
