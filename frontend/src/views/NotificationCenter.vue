<template>
  <div class="notification-center-container">
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-button type="text" @click="goBack" icon="el-icon-arrow-left">返回</el-button>
          <h2>通知中心</h2>
        </div>
        <div class="header-right">
          <el-button type="primary" size="small" @click="handleMarkAllRead" icon="el-icon-check">全部已读</el-button>
          <el-button type="default" size="small" @click="goToSettings" icon="el-icon-setting">通知设置</el-button>
        </div>
      </el-header>

      <el-main>
        <div class="content-wrapper">
          <el-card class="filter-card" shadow="never">
            <el-button-group>
              <el-button :type="currentType === '' ? 'primary' : 'default'" @click="setType('')">全部</el-button>
              <el-button :type="currentType === 'ASSIGNMENT_PUBLISH' ? 'primary' : 'default'" @click="setType('ASSIGNMENT_PUBLISH')">作业发布</el-button>
              <el-button :type="currentType === 'DEADLINE_REMINDER' ? 'primary' : 'default'" @click="setType('DEADLINE_REMINDER')">截止提醒</el-button>
              <el-button :type="currentType === 'GRADE_PUBLISH' ? 'primary' : 'default'" @click="setType('GRADE_PUBLISH')">成绩公布</el-button>
              <el-button :type="currentType === 'EXTENSION_RESULT' ? 'primary' : 'default'" @click="setType('EXTENSION_RESULT')">延期审批</el-button>
              <el-button :type="currentType === 'SYSTEM_ANNOUNCEMENT' ? 'primary' : 'default'" @click="setType('SYSTEM_ANNOUNCEMENT')">系统公告</el-button>
            </el-button-group>
          </el-card>

          <el-card class="notifications-card" shadow="hover">
            <div v-if="notifications.length === 0 && !loading" class="empty-state">
              <i class="el-icon-bell empty-icon"></i>
              <p>暂无通知</p>
            </div>

            <div v-else class="notification-list">
              <div v-for="notification in notifications" :key="notification.id" class="notification-item" :class="{ 'is-unread': !notification.isRead }">
                <div class="notification-type-badge" :class="getTypeClass(notification.type)">
                  <i :class="getTypeIcon(notification.type)"></i>
                </div>
                <div class="notification-content" @click="handleNotificationClick(notification)">
                  <div class="notification-header">
                    <span class="notification-title">{{ notification.title }}</span>
                    <span class="notification-time">{{ notification.formattedTime }}</span>
                  </div>
                  <div class="notification-body">
                    {{ notification.content }}
                  </div>
                </div>
                <div class="notification-actions">
                  <el-button v-if="!notification.isRead" type="text" size="small" @click.stop="handleMarkAsRead(notification)" icon="el-icon-check">标记已读</el-button>
                  <el-button type="text" size="small" @click.stop="handleDelete(notification)" icon="el-icon-delete">删除</el-button>
                </div>
              </div>
            </div>

            <div v-if="total > notifications.length" class="load-more">
              <el-button type="text" @click="loadMore" :loading="loading">加载更多</el-button>
            </div>
          </el-card>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script>
import { getNotifications, markAsRead, markAllAsRead, deleteNotification } from '../api/notification'

export default {
  name: 'NotificationCenter',
  data() {
    return {
      notifications: [],
      currentType: '',
      page: 0,
      size: 20,
      total: 0,
      loading: false
    }
  },
  mounted() {
    this.loadNotifications()
  },
  methods: {
    loadNotifications() {
      this.loading = true
      getNotifications(this.currentType, this.page, this.size).then(res => {
        this.notifications = res.data.content
        this.total = res.data.totalElements
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    setType(type) {
      this.currentType = type
      this.page = 0
      this.notifications = []
      this.loadNotifications()
    },
    loadMore() {
      this.page++
      this.loading = true
      getNotifications(this.currentType, this.page, this.size).then(res => {
        this.notifications = [...this.notifications, ...res.data.content]
        this.total = res.data.totalElements
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    handleNotificationClick(notification) {
      if (!notification.isRead) {
        markAsRead(notification.id)
      }
      if (notification.relatedType === 'ASSIGNMENT') {
        this.$router.push('/student')
      }
    },
    handleMarkAsRead(notification) {
      markAsRead(notification.id).then(() => {
        notification.isRead = true
      })
    },
    handleMarkAllRead() {
      markAllAsRead().then(() => {
        this.notifications.forEach(n => n.isRead = true)
        this.$message.success('已全部标记为已读')
      })
    },
    handleDelete(notification) {
      this.$confirm('确定要删除这条通知吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteNotification(notification.id).then(() => {
          this.notifications = this.notifications.filter(n => n.id !== notification.id)
          this.$message.success('删除成功')
        })
      })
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
    goBack() {
      this.$router.back()
    },
    goToSettings() {
      this.$emit('navigate', 'notification-settings')
    }
  }
}
</script>

<style scoped>
.notification-center-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.header {
  background: rgba(255, 255, 255, 0.98);
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  padding: 0 30px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.header-left h2 {
  margin: 0;
  font-size: 20px;
  color: #303133;
}

.el-main {
  padding: 20px;
}

.content-wrapper {
  max-width: 1000px;
  margin: 0 auto;
}

.filter-card {
  margin-bottom: 20px;
  padding: 15px;
}

.notifications-card {
  min-height: 500px;
}

.empty-state {
  text-align: center;
  padding: 80px 0;
  color: #909399;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 20px;
  color: #c0c4cc;
}

.notification-list {
  padding: 10px 0;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  padding: 16px;
  border-bottom: 1px solid #f0f2f5;
  transition: background-color 0.2s;
}

.notification-item:hover {
  background-color: #fafafa;
}

.notification-item.is-unread {
  background-color: #ecf5ff;
}

.notification-item:last-child {
  border-bottom: none;
}

.notification-type-badge {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  flex-shrink: 0;
  font-size: 22px;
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

.notification-content {
  flex: 1;
  cursor: pointer;
  min-width: 0;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.notification-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.notification-time {
  font-size: 12px;
  color: #909399;
  flex-shrink: 0;
  margin-left: 16px;
}

.notification-body {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.notification-actions {
  margin-left: 16px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.load-more {
  text-align: center;
  padding: 20px 0;
  border-top: 1px solid #f0f2f5;
}
</style>
