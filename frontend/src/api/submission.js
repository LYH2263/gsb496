import request from '../utils/request'

export function uploadSubmission(file, assignmentId) {
  const formData = new FormData()
  formData.append('file', file)
  const url = assignmentId ? `/submission/upload/${assignmentId}` : '/submission/upload'
  return request({
    url: url,
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function getMyLatest() {
  return request({
    url: '/submission/myLatest',
    method: 'get'
  })
}

export function getMyHistory() {
  return request({
    url: '/submission/myHistory',
    method: 'get'
  })
}

export function getMyStatus() {
  return request({
    url: '/submission/myStatus',
    method: 'get'
  })
}

export function getMyStatusForAssignment(assignmentId) {
  return request({
    url: `/submission/myStatus/${assignmentId}`,
    method: 'get'
  })
}

export function getMyHistoryForAssignment(assignmentId) {
  return request({
    url: `/submission/myHistory/${assignmentId}`,
    method: 'get'
  })
}

export function downloadLatest() {
  return request({
    url: '/submission/downloadLatest',
    method: 'get',
    responseType: 'blob'
  })
}
