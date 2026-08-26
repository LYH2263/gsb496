<template>
  <div class="notification-settings-container">
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-button type="text" @click="goBack" icon="el-icon-arrow-left">返回</el-button>
          <h2>通知设置</h2>
        </div>
      </el-header>

      <el-main>
        <div class="content-wrapper">
          <el-card class="settings-card" shadow="hover">
            <div slot="header">
              <i class="el-icon-bell"></i>
              <span>通知渠道设置</span>
            </div>

            <el-divider content-position="left">作业发布通知</el-divider>
            <div class="setting-group">
              <div class="setting-item">
                <span class="setting-label">站内通知</span>
                <el-switch v-model="preferences.assignmentPublishInApp" active-color="#667eea"></el-switch>
              </div>
              <div class="setting-item">
                <span class="setting-label">邮件通知</span>
                <el-switch v-model="preferences.assignmentPublishEmail" active-color="#667eea"></el-switch>
              </div>
              <div class="setting-item">
                <span class="setting-label">浏览器推送</span>
                <el-switch v-model="preferences.assignmentPublishBrowser" active-color="#667eea"></el-switch>
              </div>
            </div>

            <el-divider content-position="left">截止提醒通知</el-divider>
            <div class="setting-group">
              <div class="setting-item">
                <span class="setting-label">站内通知</span>
                <el-switch v-model="preferences.deadlineReminderInApp" active-color="#f5576c"></el-switch>
              </div>
              <div class="setting-item">
                <span class="setting-label">邮件通知</span>
                <el-switch v-model="preferences.deadlineReminderEmail" active-color="#f5576c"></el-switch>
              </div>
              <div class="setting-item">
                <span class="setting-label">浏览器推送</span>
                <el-switch v-model="preferences.deadlineReminderBrowser" active-color="#f5576c"></el-switch>
              </div>
            </div>

            <el-divider content-position="left">成绩公布通知</el-divider>
            <div class="setting-group">
              <div class="setting-item">
                <span class="setting-label">站内通知</span>
                <el-switch v-model="preferences.gradePublishInApp" active-color="#38ef7d"></el-switch>
              </div>
              <div class="setting-item">
                <span class="setting-label">邮件通知</span>
                <el-switch v-model="preferences.gradePublishEmail" active-color="#38ef7d"></el-switch>
              </div>
              <div class="setting-item">
                <span class="setting-label">浏览器推送</span>
                <el-switch v-model="preferences.gradePublishBrowser" active-color="#38ef7d"></el-switch>
              </div>
            </div>

            <el-divider content-position="left">延期审批结果</el-divider>
            <div class="setting-group">
              <div class="setting-item">
                <span class="setting-label">站内通知</span>
                <el-switch v-model="preferences.extensionResultInApp" active-color="#4facfe"></el-switch>
              </div>
              <div class="setting-item">
                <span class="setting-label">邮件通知</span>
                <el-switch v-model="preferences.extensionResultEmail" active-color="#4facfe"></el-switch>
              </div>
              <div class="setting-item">
                <span class="setting-label">浏览器推送</span>
                <el-switch v-model="preferences.extensionResultBrowser" active-color="#4facfe"></el-switch>
              </div>
            </div>

            <el-divider content-position="left">系统公告</el-divider>
            <div class="setting-group">
              <div class="setting-item">
                <span class="setting-label">站内通知</span>
                <el-switch v-model="preferences.systemAnnouncementInApp" active-color="#fa709a"></el-switch>
              </div>
              <div class="setting-item">
                <span class="setting-label">邮件通知</span>
                <el-switch v-model="preferences.systemAnnouncementEmail" active-color="#fa709a"></el-switch>
              </div>
              <div class="setting-item">
                <span class="setting-label">浏览器推送</span>
                <el-switch v-model="preferences.systemAnnouncementBrowser" active-color="#fa709a"></el-switch>
              </div>
            </div>
          </el-card>

          <el-card class="settings-card" shadow="hover">
            <div slot="header">
              <i class="el-icon-time"></i>
              <span>截止提醒时间</span>
            </div>
            <div class="setting-group">
              <div class="setting-item">
                <span class="setting-label">截止前24小时提醒</span>
                <el-switch v-model="preferences.reminder24h" active-color="#667eea"></el-switch>
              </div>
              <div class="setting-item">
                <span class="setting-label">截止前12小时提醒</span>
                <el-switch v-model="preferences.reminder12h" active-color="#667eea"></el-switch>
              </div>
              <div class="setting-item">
                <span class="setting-label">截止前1小时提醒</span>
                <el-switch v-model="preferences.reminder1h" active-color="#667eea"></el-switch>
              </div>
            </div>
          </el-card>

          <div class="action-buttons">
            <el-button type="primary" size="large" @click="saveSettings" :loading="saving" icon="el-icon-check">保存设置</el-button>
            <el-button size="large" @click="resetSettings" icon="el-icon-refresh">恢复默认</el-button>
          </div>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script>
import { getNotificationPreferences, updateNotificationPreferences } from '../api/notification'

export default {
  name: 'NotificationSettings',
  data() {
    return {
      preferences: {
        assignmentPublishInApp: true,
        assignmentPublishEmail: false,
        assignmentPublishBrowser: true,
        deadlineReminderInApp: true,
        deadlineReminderEmail: false,
        deadlineReminderBrowser: true,
        gradePublishInApp: true,
        gradePublishEmail: true,
        gradePublishBrowser: true,
        extensionResultInApp: true,
        extensionResultEmail: true,
        extensionResultBrowser: true,
        systemAnnouncementInApp: true,
        systemAnnouncementEmail: true,
        systemAnnouncementBrowser: true,
        reminder24h: true,
        reminder12h: true,
        reminder1h: true
      },
      saving: false
    }
  },
  mounted() {
    this.loadPreferences()
  },
  methods: {
    loadPreferences() {
      getNotificationPreferences().then(res => {
        Object.assign(this.preferences, res.data)
      })
    },
    saveSettings() {
      this.saving = true
      updateNotificationPreferences(this.preferences).then(() => {
        this.$message.success('通知设置已保存')
        this.saving = false
      }).catch(() => {
        this.saving = false
      })
    },
    resetSettings() {
      this.$confirm('确定要恢复默认设置吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.preferences = {
          assignmentPublishInApp: true,
          assignmentPublishEmail: false,
          assignmentPublishBrowser: true,
          deadlineReminderInApp: true,
          deadlineReminderEmail: false,
          deadlineReminderBrowser: true,
          gradePublishInApp: true,
          gradePublishEmail: true,
          gradePublishBrowser: true,
          extensionResultInApp: true,
          extensionResultEmail: true,
          extensionResultBrowser: true,
          systemAnnouncementInApp: true,
          systemAnnouncementEmail: true,
          systemAnnouncementBrowser: true,
          reminder24h: true,
          reminder12h: true,
          reminder1h: true
        }
        this.saveSettings()
      })
    },
    goBack() {
      this.$router.back()
    }
  }
}
</script>

<style scoped>
.notification-settings-container {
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
  max-width: 800px;
  margin: 0 auto;
}

.settings-card {
  margin-bottom: 20px;
}

.settings-card :deep(.el-card__header) span {
  margin-left: 8px;
  font-weight: 600;
  font-size: 16px;
}

.setting-group {
  padding: 10px 0;
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f5f7fa;
}

.setting-item:last-child {
  border-bottom: none;
}

.setting-label {
  font-size: 14px;
  color: #606266;
}

.action-buttons {
  text-align: center;
  padding: 20px 0;
  display: flex;
  gap: 15px;
  justify-content: center;
}
</style>
