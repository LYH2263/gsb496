import request from '../utils/request'

export function getCurrentAssignment() {
  return request({
    url: '/assignment/current',
    method: 'get'
  })
}

export function getAllAssignments() {
  return request({
    url: '/assignment/all',
    method: 'get'
  })
}

export function updateAssignment(data) {
  return request({
    url: '/assignment/update',
    method: 'post',
    data
  })
}

export function createAssignment(data) {
  return request({
    url: '/assignment/create',
    method: 'post',
    data
  })
}

export function updateAssignmentById(id, data) {
  return request({
    url: `/assignment/${id}`,
    method: 'put',
    data
  })
}
