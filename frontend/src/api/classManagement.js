import request from '@/utils/request'

export function getClassTree() {
  return request({
    url: '/api/class-management/tree',
    method: 'get'
  })
}

export function getClassDetail(id) {
  return request({
    url: `/api/class-management/classes/${id}`,
    method: 'get'
  })
}

export function getClassList() {
  return request({
    url: '/api/class-management/classes',
    method: 'get'
  })
}

export function createClass(data) {
  return request({
    url: '/api/class-management/classes',
    method: 'post',
    data
  })
}

export function updateClass(id, data) {
  return request({
    url: `/api/class-management/classes/${id}`,
    method: 'put',
    data
  })
}

export function deleteClass(id) {
  return request({
    url: `/api/class-management/classes/${id}`,
    method: 'delete'
  })
}

export function getClassStatistics(id) {
  return request({
    url: `/api/class-management/classes/${id}/statistics`,
    method: 'get'
  })
}

export function getMultipleClassStatistics(classIds) {
  return request({
    url: '/api/class-management/classes/statistics/batch',
    method: 'post',
    data: classIds
  })
}

export function transferStudents(studentIds, targetClassId) {
  return request({
    url: '/api/class-management/students/transfer',
    method: 'post',
    data: {
      studentIds,
      targetClassId
    }
  })
}

export function getDepartmentList() {
  return request({
    url: '/api/class-management/departments',
    method: 'get'
  })
}

export function createDepartment(data) {
  return request({
    url: '/api/class-management/departments',
    method: 'post',
    data
  })
}

export function getMajorsByDepartment(departmentId) {
  return request({
    url: `/api/class-management/departments/${departmentId}/majors`,
    method: 'get'
  })
}

export function createMajor(data) {
  return request({
    url: '/api/class-management/majors',
    method: 'post',
    data
  })
}
