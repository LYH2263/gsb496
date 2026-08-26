import request from '@/utils/request'

export function getPreviewInfo(submissionId) {
  return request({
    url: `/api/preview/info/${submissionId}`,
    method: 'get'
  })
}

export function startConversion(submissionId) {
  return request({
    url: `/api/preview/convert/${submissionId}`,
    method: 'post'
  })
}

export function getPreviewFileUrl(submissionId) {
  return `${process.env.VUE_APP_BASE_API}/api/preview/download/${submissionId}`
}

export function getConvertedFileUrl(fileName) {
  return `${process.env.VUE_APP_BASE_API}/api/preview/downloadConverted/${fileName}`
}

export function recordPreviewStart(submissionId) {
  return request({
    url: `/api/preview/start/${submissionId}`,
    method: 'post'
  })
}

export function recordPreviewEnd(submissionId, data) {
  return request({
    url: `/api/preview/end/${submissionId}`,
    method: 'post',
    data
  })
}

export function getPreviewHistory() {
  return request({
    url: '/api/preview/history',
    method: 'get'
  })
}

export function getRecentPreviewHistory(limit) {
  return request({
    url: `/api/preview/history/recent?limit=${limit}`,
    method: 'get'
  })
}

export function getRecentlyViewedSubmissions(limit) {
  return request({
    url: `/api/preview/recent?limit=${limit}`,
    method: 'get'
  })
}

export function saveAnnotation(data) {
  return request({
    url: '/api/preview/annotation',
    method: 'post',
    data
  })
}

export function updateAnnotation(annotationId, data) {
  return request({
    url: `/api/preview/annotation/${annotationId}`,
    method: 'put',
    data
  })
}

export function deleteAnnotation(annotationId) {
  return request({
    url: `/api/preview/annotation/${annotationId}`,
    method: 'delete'
  })
}

export function getAnnotationsBySubmission(submissionId) {
  return request({
    url: `/api/preview/annotation/submission/${submissionId}`,
    method: 'get'
  })
}

export function getAnnotationsByPage(submissionId, pageNumber) {
  return request({
    url: `/api/preview/annotation/submission/${submissionId}/page/${pageNumber}`,
    method: 'get'
  })
}
