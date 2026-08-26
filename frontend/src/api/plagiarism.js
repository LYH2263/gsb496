import request from '../utils/request'

export function startPlagiarismCheck(data) {
  return request({
    url: '/plagiarism/check',
    method: 'post',
    data
  })
}

export function getCheckResult(checkId) {
  return request({
    url: `/plagiarism/check/${checkId}`,
    method: 'get'
  })
}

export function getCheckHistory(assignmentId) {
  return request({
    url: `/plagiarism/history/${assignmentId}`,
    method: 'get'
  })
}

export function getResultDetail(resultId) {
  return request({
    url: `/plagiarism/result/${resultId}`,
    method: 'get'
  })
}

export function deleteCheck(checkId) {
  return request({
    url: `/plagiarism/check/${checkId}`,
    method: 'delete'
  })
}

export function getPlagiarismStatistics(assignmentId) {
  return request({
    url: `/plagiarism/statistics/${assignmentId}`,
    method: 'get'
  })
}
