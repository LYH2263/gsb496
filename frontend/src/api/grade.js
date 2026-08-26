import request from '../utils/request'

export function gradeSubmission(data) {
  return request({
    url: '/grades',
    method: 'post',
    data
  })
}

export function getGradeDetail(submissionId) {
  return request({
    url: `/grades/submission/${submissionId}`,
    method: 'get'
  })
}

export function getSubmissionsWithGradeStatus(assignmentId) {
  return request({
    url: `/grades/assignment/${assignmentId}/submissions`,
    method: 'get'
  })
}

export function getGradeStatistics(assignmentId) {
  return request({
    url: `/grades/assignment/${assignmentId}/statistics`,
    method: 'get'
  })
}

export function exportGrades(assignmentId) {
  return request({
    url: `/grades/assignment/${assignmentId}/export`,
    method: 'get',
    responseType: 'blob'
  })
}

export function getGradeDimensions(assignmentId) {
  return request({
    url: `/grades/dimensions/assignment/${assignmentId}`,
    method: 'get'
  })
}

export function createGradeDimension(data) {
  return request({
    url: '/grades/dimensions',
    method: 'post',
    data
  })
}

export function deleteGradeDimension(dimensionId) {
  return request({
    url: `/grades/dimensions/${dimensionId}`,
    method: 'delete'
  })
}

export function getCommentTemplates(assignmentId, dimensionId) {
  return request({
    url: '/grades/comment-templates',
    method: 'get',
    params: { assignmentId, dimensionId }
  })
}

export function createCommentTemplate(data) {
  return request({
    url: '/grades/comment-templates',
    method: 'post',
    data
  })
}

export function deleteCommentTemplate(templateId) {
  return request({
    url: `/grades/comment-templates/${templateId}`,
    method: 'delete'
  })
}

export function getMyGrades() {
  return request({
    url: '/grades/my-grades',
    method: 'get'
  })
}
