import SockJS from 'sockjs-client'
import Stomp from 'stompjs'

class NotificationWebSocketService {
  constructor() {
    this.stompClient = null
    this.connected = false
    this.subscriptions = {}
    this.listeners = []
  }

  connect(userId) {
    return new Promise((resolve, reject) => {
      if (this.connected) {
        resolve()
        return
      }

      const socket = new SockJS('/ws')
      this.stompClient = Stomp.over(socket)
      this.stompClient.debug = () => {}

      this.stompClient.connect({}, () => {
        this.connected = true
        this.subscribeToUserNotifications(userId)
        resolve()
      }, (error) => {
        console.error('WebSocket连接失败:', error)
        reject(error)
      })
    })
  }

  disconnect() {
    if (this.stompClient && this.stompClient.connected) {
      this.stompClient.disconnect()
    }
    this.connected = false
    this.subscriptions = {}
  }

  subscribeToUserNotifications(userId) {
    const topic = `/topic/notifications/${userId}`
    if (this.subscriptions[topic]) {
      return
    }

    this.subscriptions[topic] = this.stompClient.subscribe(topic, (message) => {
      const notification = JSON.parse(message.body)
      this.notifyListeners(notification)
      this.showDesktopNotification(notification)
    })
  }

  addListener(callback) {
    this.listeners.push(callback)
  }

  removeListener(callback) {
    const index = this.listeners.indexOf(callback)
    if (index > -1) {
      this.listeners.splice(index, 1)
    }
  }

  notifyListeners(notification) {
    this.listeners.forEach(callback => {
      try {
        callback(notification)
      } catch (e) {
        console.error('通知监听器错误:', e)
      }
    })
  }

  showDesktopNotification(notification) {
    if (!('Notification' in window)) {
      return
    }

    if (Notification.permission === 'granted') {
      this.createNotification(notification)
    } else if (Notification.permission !== 'denied') {
      Notification.requestPermission().then(permission => {
        if (permission === 'granted') {
          this.createNotification(notification)
        }
      })
    }
  }

  createNotification(notification) {
    const icon = this.getNotificationIcon(notification.type)
    const desktopNotification = new Notification(notification.title, {
      body: notification.content,
      icon: icon
    })

    desktopNotification.onclick = () => {
      window.focus()
      this.notifyListeners({ ...notification, clicked: true })
      desktopNotification.close()
    }

    setTimeout(() => {
      desktopNotification.close()
    }, 5000)
  }

  getNotificationIcon(type) {
    const iconMap = {
      'ASSIGNMENT_PUBLISH': '📄',
      'DEADLINE_REMINDER': '⏰',
      'GRADE_PUBLISH': '📊',
      'EXTENSION_RESULT': '✅',
      'SYSTEM_ANNOUNCEMENT': '🔔'
    }
    return iconMap[type] || '📢'
  }

  requestPermission() {
    if ('Notification' in window && Notification.permission === 'default') {
      Notification.requestPermission()
    }
  }
}

export default new NotificationWebSocketService()
