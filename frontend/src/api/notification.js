import request from '../utils/request'

export function getNotifications(type, page = 0, size = 20) {
  return request({
    url: '/notifications',
    method: 'get',
    params: { type, page, size }
  })
}

export function getUnreadCount() {
  return request({
    url: '/notifications/unread/count',
    method: 'get'
  })
}

export function getRecentUnread(limit = 5) {
  return request({
    url: '/notifications/unread/recent',
    method: 'get',
    params: { limit }
  })
}

export function markAsRead(id) {
  return request({
    url: `/notifications/${id}/read`,
    method: 'put'
  })
}

export function markAllAsRead() {
  return request({
    url: '/notifications/read-all',
    method: 'put'
  })
}

export function deleteNotification(id) {
  return request({
    url: `/notifications/${id}`,
    method: 'delete'
  })
}

export function getNotificationPreferences() {
  return request({
    url: '/notifications/preferences',
    method: 'get'
  })
}

export function updateNotificationPreferences(data) {
  return request({
    url: '/notifications/preferences',
    method: 'put',
    data
  })
}

export function createNotification(data) {
  return request({
    url: '/notifications',
    method: 'post',
    data
  })
}
