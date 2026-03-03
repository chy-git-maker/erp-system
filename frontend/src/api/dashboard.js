import request from './request'

export function getStats(params) {
  return request.get('/dashboard/stats', { params })
}
