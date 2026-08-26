import request from '../utils/request'

export function createExtensionRequest(data) {
  return request({
    url: '/api/extension/request',
    method: 'post',
    data
  })
}

export function approveExtensionRequest(id, data) {
  return request({
    url: `/api/extension/approve/${id}`,
    method: 'post',
    data
  })
}

export function batchApproveExtensionRequests(data) {
  return request({
    url: '/api/extension/batch-approve',
    method: 'post',
    data
  })
}

export function getMyExtensionRequests() {
  return request({
    url: '/api/extension/my-requests',
    method: 'get'
  })
}

export function getAllExtensionRequests() {
  return request({
    url: '/api/extension/all',
    method: 'get'
  })
}

export function getExtensionRequestsByStatus(status) {
  return request({
    url: `/api/extension/status/${status}`,
    method: 'get'
  })
}

export function getExtensionRequestsByAssignment(assignmentId) {
  return request({
    url: `/api/extension/assignment/${assignmentId}`,
    method: 'get'
  })
}

export function getStudentDeadline(studentId, assignmentId) {
  return request({
    url: `/api/extension/deadline/${studentId}/${assignmentId}`,
    method: 'get'
  })
}
