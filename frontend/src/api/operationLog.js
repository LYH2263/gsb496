import request from '@/utils/request'

export function getOperationLogs(params) {
  return request({
    url: '/api/operation-logs',
    method: 'get',
    params
  })
}

export function getLogDetail(id) {
  return request({
    url: `/api/operation-logs/${id}`,
    method: 'get'
  })
}

export function getOperationStatistics(params) {
  return request({
    url: '/api/operation-logs/statistics',
    method: 'get',
    params
  })
}

export function processAbnormalLog(data) {
  return request({
    url: '/api/operation-logs/process-abnormal',
    method: 'post',
    data
  })
}

export function exportOperationLogs(params) {
  return request({
    url: '/api/operation-logs/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

export function getUnprocessedAbnormalCount() {
  return request({
    url: '/api/operation-logs/abnormal-count',
    method: 'get'
  })
}
