import request from '../utils/request'

export function getClassStatus() {
  return request({
    url: '/admin/class/status',
    method: 'get'
  })
}

export function getStudentHistory(studentId) {
  return request({
    url: '/admin/student/history',
    method: 'get',
    params: { studentId }
  })
}

export function downloadStudentLatest(studentId) {
  return request({
    url: '/admin/student/downloadLatest',
    method: 'get',
    params: { studentId },
    responseType: 'blob'
  })
}

export function getOverviewStatistics(startTime, endTime) {
  return request({
    url: '/admin/dashboard/overview',
    method: 'get',
    params: { startTime, endTime }
  })
}

export function getSubmissionTrend(granularity, startTime, endTime) {
  return request({
    url: '/admin/dashboard/trend',
    method: 'get',
    params: { granularity, startTime, endTime }
  })
}

export function getClassRanking(sortBy) {
  return request({
    url: '/admin/dashboard/class-ranking',
    method: 'get',
    params: { sortBy }
  })
}

export function getStudentProfile(studentId) {
  return request({
    url: '/admin/dashboard/student-profile',
    method: 'get',
    params: { studentId }
  })
}

export function getAssignmentAnalysis(assignmentId) {
  return request({
    url: '/admin/dashboard/assignment-analysis',
    method: 'get',
    params: { assignmentId }
  })
}

export function getStudentList() {
  return request({
    url: '/admin/dashboard/students',
    method: 'get'
  })
}
