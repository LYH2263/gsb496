<template>
  <el-dropdown class="notification-dropdown" trigger="click" @visible-change="handleVisibleChange">
    <span class="el-dropdown-link">
      <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="notification-badge">
        <i class="el-icon-bell notification-icon"></i>
      </el-badge>
    </span>
    <el-dropdown-menu slot="dropdown" class="notification-dropdown-menu">
      <div class="dropdown-header">
        <span>通知</span>
        <el-button type="text" size="mini" @click.stop="goToNotificationCenter">查看全部</el-button>
      </div>
      <el-dropdown-item v-if="recentNotifications.length === 0" disabled>
        <div class="empty-notification">暂无通知</div>
      </el-dropdown-item>
      <el-dropdown-item v-for="notification in recentNotifications" :key="notification.id" class="notification-item">
        <div class="notification-content" :class="{ 'is-unread': !notification.isRead }" @click.stop="handleNotificationClick(notification)">
          <div class="notification-type-badge" :class="getTypeClass(notification.type)">
            <i :class="getTypeIcon(notification.type)"></i>
          </div>
          <div class="notification-text">
            <div class="notification-title">{{ notification.title }}</div>
            <div class="notification-desc">{{ notification.content }}</div>
            <div class="notification-time">{{ notification.formattedTime }}</div>
          </div>
        </div>
      </el-dropdown-item>
      <div class="dropdown-footer">
        <el-button type="text" size="mini" @click.stop="handleMarkAllRead">全部已读</el-button>
        <el-button type="text" size="mini" @click.stop="goToSettings">通知设置</el-button>
      </div>
    </el-dropdown-menu>
  </el-dropdown>
</template>

<script>
import { getUnreadCount, getRecentUnread, markAsRead, markAllAsRead } from '../api/notification'

export default {
  name: 'NotificationBell',
  data() {
    return {
      unreadCount: 0,
      recentNotifications: []
    }
  },
  mounted() {
    this.loadUnreadCount()
    this.loadRecentNotifications()
    this.startPolling()
  },
  beforeDestroy() {
    if (this.pollingTimer) {
      clearInterval(this.pollingTimer)
    }
  },
  methods: {
    loadUnreadCount() {
      getUnreadCount().then(res => {
        this.unreadCount = res.data
      })
    },
    loadRecentNotifications() {
      getRecentUnread(5).then(res => {
        this.recentNotifications = res.data
      })
    },
    handleVisibleChange(visible) {
      if (visible) {
        this.loadRecentNotifications()
      }
    },
    handleNotificationClick(notification) {
      markAsRead(notification.id).then(() => {
        this.loadUnreadCount()
        this.loadRecentNotifications()
      })
      if (notification.relatedType === 'ASSIGNMENT') {
        this.$emit('navigate', 'assignment', notification.relatedId)
      }
    },
    handleMarkAllRead() {
      markAllAsRead().then(() => {
        this.loadUnreadCount()
        this.loadRecentNotifications()
        this.$message.success('已全部标记为已读')
      })
    },
    goToNotificationCenter() {
      this.$emit('navigate', 'notification-center')
    },
    goToSettings() {
      this.$emit('navigate', 'notification-settings')
    },
    getTypeClass(type) {
      const classMap = {
        'ASSIGNMENT_PUBLISH': 'type-assignment',
        'DEADLINE_REMINDER': 'type-reminder',
        'GRADE_PUBLISH': 'type-grade',
        'EXTENSION_RESULT': 'type-extension',
        'SYSTEM_ANNOUNCEMENT': 'type-system'
      }
      return classMap[type] || 'type-default'
    },
    getTypeIcon(type) {
      const iconMap = {
        'ASSIGNMENT_PUBLISH': 'el-icon-document',
        'DEADLINE_REMINDER': 'el-icon-time',
        'GRADE_PUBLISH': 'el-icon-s-data',
        'EXTENSION_RESULT': 'el-icon-check',
        'SYSTEM_ANNOUNCEMENT': 'el-icon-bell'
      }
      return iconMap[type] || 'el-icon-info'
    },
    startPolling() {
      this.pollingTimer = setInterval(() => {
        this.loadUnreadCount()
      }, 30000)
    }
  }
}
</script>

<style scoped>
.notification-dropdown {
  display: inline-block;
}

.notification-badge {
  cursor: pointer;
}

.notification-icon {
  font-size: 20px;
  color: #606266;
  transition: color 0.3s;
}

.notification-icon:hover {
  color: #667eea;
}

.notification-dropdown-menu {
  width: 360px;
  padding: 0;
}

.dropdown-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #ebeef5;
  font-weight: 600;
  color: #303133;
}

.empty-notification {
  text-align: center;
  padding: 40px 0;
  color: #909399;
}

.notification-item {
  padding: 0;
  border-bottom: 1px solid #f5f7fa;
}

.notification-item:last-child {
  border-bottom: none;
}

.notification-content {
  display: flex;
  padding: 12px 16px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.notification-content:hover {
  background-color: #f5f7fa;
}

.notification-content.is-unread {
  background-color: #ecf5ff;
}

.notification-type-badge {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  flex-shrink: 0;
  font-size: 18px;
  color: white;
}

.type-assignment {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.type-reminder {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.type-grade {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.type-extension {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.type-system {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.type-default {
  background: linear-gradient(135deg, #909399 0%, #606266 100%);
}

.notification-text {
  flex: 1;
  min-width: 0;
}

.notification-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notification-desc {
  font-size: 12px;
  color: #606266;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notification-time {
  font-size: 11px;
  color: #909399;
}

.dropdown-footer {
  display: flex;
  justify-content: space-between;
  padding: 8px 16px;
  border-top: 1px solid #ebeef5;
}
</style>
