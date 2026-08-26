<template>
  <div class="student-container">
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <div class="logo-icon">
            <i class="el-icon-document"></i>
          </div>
          <div class="header-title">
            <h2>作业提交系统</h2>
            <span class="subtitle">学生端</span>
          </div>
        </div>
        <div class="header-right">
          <notification-bell @navigate="handleNotificationNavigate"></notification-bell>
          <div class="user-info">
            <i class="el-icon-user"></i>
            <span class="username">{{ name }}</span>
            <span class="user-id">({{ username }})</span>
          </div>
          <el-button type="danger" size="small" @click="handleLogout" icon="el-icon-switch-button">
            退出登录
          </el-button>
        </div>
      </el-header>

      <el-main>
        <div class="content-wrapper fade-in">
          <!-- 标签页 -->
          <el-tabs v-model="activeTab" type="border-card" class="main-tabs">
            <el-tab-pane label="作业列表" name="assignments">
              <span slot="label">
                <i class="el-icon-document"></i> 作业列表
              </span>
              
              <!-- 作业列表卡片 -->
              <el-card class="assignment-list-card" shadow="hover">
            <div slot="header">
              <i class="el-icon-reading"></i>
              <span>作业列表</span>
              <el-tag size="small" style="margin-left: 10px">共 {{ assignments.length }} 个作业</el-tag>
            </div>
            <el-table :data="assignments" border stripe v-if="assignments.length > 0" @row-click="handleSelectAssignment" highlight-current-row>
                  <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
                  <el-table-column prop="title" label="作业标题" min-width="200" show-overflow-tooltip></el-table-column>
                  <el-table-column label="状态" width="100" align="center">
                    <template slot-scope="scope">
                      <el-tag :type="getAssignmentStatusType(scope.row)" size="small">
                        {{ getAssignmentStatus(scope.row) }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="截止时间" width="180" align="center">
                    <template slot-scope="scope">
                      {{ formatDateTime(scope.row.deadline) }}
                    </template>
                  </el-table-column>
                  <el-table-column label="倒计时" width="150" align="center">
                    <template slot-scope="scope">
                      <span :style="{color: getCountdownColor(scope.row)}">{{ getCountdown(scope.row) }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="250" align="center" fixed="right">
                    <template slot-scope="scope">
                      <el-button type="primary" size="mini" @click.stop="handleSelectAssignment(scope.row)" icon="el-icon-upload2">
                        提交作业
                      </el-button>
                      <el-button type="warning" size="mini" @click.stop="handleRequestExtension(scope.row)" icon="el-icon-plus">
                        申请延期
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
            <el-empty v-else description="暂无作业" :image-size="120"></el-empty>
          </el-card>

          <!-- 当前选中的作业详情 -->
          <div v-if="selectedAssignment">
              <!-- 统计卡片 -->
              <el-row :gutter="20" class="stats-row">
                <el-col :xs="24" :sm="6">
                  <div class="stat-card stat-card-primary">
                    <div class="stat-icon">
                      <i class="el-icon-document"></i>
                    </div>
                    <div class="stat-content">
                      <div class="stat-value">{{ currentSubmitCount }}</div>
                      <div class="stat-label">已提交次数</div>
                    </div>
                  </div>
                </el-col>
                <el-col :xs="24" :sm="6">
                  <div class="stat-card stat-card-success">
                    <div class="stat-icon">
                      <i class="el-icon-check"></i>
                    </div>
                    <div class="stat-content">
                      <div class="stat-value">{{ selectedAssignment.maxSubmitTimes }}</div>
                      <div class="stat-label">最大提交次数</div>
                    </div>
                  </div>
                </el-col>
                <el-col :xs="24" :sm="6">
                  <div class="stat-card stat-card-warning">
                    <div class="stat-icon">
                      <i class="el-icon-time"></i>
                    </div>
                    <div class="stat-content">
                      <div class="stat-value">{{ getAssignmentStatus(selectedAssignment) }}</div>
                      <div class="stat-label">作业状态</div>
                    </div>
                  </div>
                </el-col>
                <el-col :xs="24" :sm="6">
                  <div class="stat-card" :class="getDeadlineCardClass(selectedAssignment)">
                    <div class="stat-icon">
                      <i class="el-icon-alarm-clock"></i>
                    </div>
                    <div class="stat-content">
                      <div class="stat-value">{{ getCountdown(selectedAssignment) }}</div>
                      <div class="stat-label">截止倒计时</div>
                    </div>
                  </div>
                </el-col>
              </el-row>

            <!-- 作业详细信息 -->
            <el-card class="assignment-card" shadow="hover">
              <div slot="header">
                <i class="el-icon-info"></i>
                <span>作业详情：{{ selectedAssignment.title }}</span>
              </div>
              <el-descriptions :column="1" border>
                <el-descriptions-item>
                  <template slot="label">
                    <i class="el-icon-info"></i> 作业说明
                  </template>
                  {{ selectedAssignment.description }}
                </el-descriptions-item>
                <el-descriptions-item>
                  <template slot="label">
                    <i class="el-icon-files"></i> 允许的文件类型
                  </template>
                  <el-tag v-for="type in selectedAssignment.allowedTypes.split(',')" :key="type" size="small" style="margin-right: 5px">
                    .{{ type }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item>
                  <template slot="label">
                    <i class="el-icon-upload"></i> 文件大小限制
                  </template>
                  <el-tag type="warning">{{ selectedAssignment.maxFileSizeMb }} MB</el-tag>
                </el-descriptions-item>
                <el-descriptions-item>
                  <template slot="label">
                    <i class="el-icon-refresh"></i> 最大提交次数
                  </template>
                  <el-tag type="success">{{ selectedAssignment.maxSubmitTimes }} 次</el-tag>
                </el-descriptions-item>
              </el-descriptions>
            </el-card>

            <!-- 文件上传卡片 -->
            <el-card class="upload-card" shadow="hover">
              <div slot="header">
                <i class="el-icon-upload2"></i>
                <span>提交作业</span>
              </div>
              <div class="upload-container">
                <el-upload
                  class="upload-demo"
                  drag
                  :action="uploadAction"
                  :before-upload="beforeUpload"
                  :on-success="handleUploadSuccess"
                  :on-error="handleUploadError"
                  :show-file-list="true"
                  :limit="1"
                  :file-list="fileList"
                  :auto-upload="false"
                  ref="upload">
                  <i class="el-icon-upload"></i>
                  <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
                  <div class="el-upload__tip" slot="tip">
                    <div class="tip-item">
                      <i class="el-icon-info"></i>
                      <span>已提交 <strong>{{ currentSubmitCount }}</strong> / {{ selectedAssignment.maxSubmitTimes }} 次</span>
                    </div>
                    <div class="tip-item">
                      <i class="el-icon-files"></i>
                      <span>支持格式：{{ selectedAssignment.allowedTypes }}</span>
                    </div>
                    <div class="tip-item">
                      <i class="el-icon-warning"></i>
                      <span>文件大小不超过 {{ selectedAssignment.maxFileSizeMb }} MB</span>
                    </div>
                  </div>
                </el-upload>
                <div class="upload-actions">
                  <el-button type="success" @click="submitUpload" :loading="uploading" size="medium" icon="el-icon-upload2">
                    {{ uploading ? '提交中...' : '提交作业' }}
                  </el-button>
                </div>
              </div>
            </el-card>

            <!-- 延期申请记录卡片 -->
            <el-card class="extension-card" shadow="hover">
              <div slot="header">
                <i class="el-icon-time"></i>
                <span>我的延期申请</span>
              </div>
              <el-table :data="myExtensionRequests" border stripe v-if="myExtensionRequests.length > 0">
                <el-table-column prop="assignmentTitle" label="作业名称" min-width="150"></el-table-column>
                <el-table-column prop="reason" label="延期原因" min-width="200" show-overflow-tooltip></el-table-column>
                <el-table-column prop="requestedDeadline" label="申请延期至" width="180">
                  <template slot-scope="scope">
                    {{ formatDateTime(scope.row.requestedDeadline) }}
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="100">
                  <template slot-scope="scope">
                    <el-tag :type="scope.row.status === 'APPROVED' ? 'success' : scope.row.status === 'REJECTED' ? 'danger' : 'warning'" size="small">
                      {{ scope.row.status === 'APPROVED' ? '已批准' : scope.row.status === 'REJECTED' ? '已拒绝' : '待审批' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="approvedDeadline" label="批准截止时间" width="180">
                  <template slot-scope="scope">
                    {{ formatDateTime(scope.row.approvedDeadline) }}
                  </template>
                </el-table-column>
                <el-table-column prop="approveComment" label="审批意见" min-width="150" show-overflow-tooltip></el-table-column>
              </el-table>
              <el-empty v-else description="暂无延期申请记录" :image-size="120"></el-empty>
            </el-card>

            <!-- 提交历史卡片 -->
            <el-card class="history-card" shadow="hover">
              <div slot="header">
                <i class="el-icon-tickets"></i>
                <span>提交历史</span>
                <el-tag size="small" style="margin-left: 10px">共 {{ currentHistory.length }} 条记录</el-tag>
              </div>
              <el-table :data="currentHistory" border stripe v-if="currentHistory.length > 0">
                <el-table-column prop="submitCount" label="提交次数" width="100" align="center">
                  <template slot-scope="scope">
                    <el-tag size="small" type="primary">第 {{ scope.row.submitCount }} 次</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="fileOriginalName" label="文件名" show-overflow-tooltip></el-table-column>
                <el-table-column prop="fileSize" label="文件大小" width="120" align="center">
                  <template slot-scope="scope">
                    {{ formatFileSize(scope.row.fileSize) }}
                  </template>
                </el-table-column>
                <el-table-column prop="submitTime" label="提交时间" width="180" align="center"></el-table-column>
                <el-table-column label="操作" width="200" align="center">
                <template slot-scope="scope">
                  <el-button type="success" size="mini" @click="handlePreviewSubmission(scope.row)" icon="el-icon-view">
                    预览
                  </el-button>
                  <el-button type="primary" size="mini" @click="handleDownloadSubmission(scope.row)" icon="el-icon-download">
                    下载
                  </el-button>
                </template>
              </el-table-column>
              </el-table>
              <el-empty v-else description="暂无提交历史" :image-size="120"></el-empty>
            </el-card>
          </div>
            </el-tab-pane>
            
            <!-- 我的成绩标签页 -->
            <el-tab-pane label="我的成绩" name="grades">
              <span slot="label">
                <i class="el-icon-s-data"></i> 我的成绩
              </span>
              
              <el-row :gutter="20" class="grades-stats">
                <el-col :xs="24" :sm="8">
                  <div class="stat-card stat-card-primary">
                    <div class="stat-icon">
                      <i class="el-icon-document"></i>
                    </div>
                    <div class="stat-content">
                      <div class="stat-value">{{ myGrades.length }}</div>
                      <div class="stat-label">已评作业</div>
                    </div>
                  </div>
                </el-col>
                <el-col :xs="24" :sm="8">
                  <div class="stat-card stat-card-success">
                    <div class="stat-icon">
                      <i class="el-icon-star-on"></i>
                    </div>
                    <div class="stat-content">
                      <div class="stat-value">{{ averageScore }}</div>
                      <div class="stat-label">平均分</div>
                    </div>
                  </div>
                </el-col>
                <el-col :xs="24" :sm="8">
                  <div class="stat-card stat-card-warning">
                    <div class="stat-icon">
                      <i class="el-icon-trophy"></i>
                    </div>
                    <div class="stat-content">
                      <div class="stat-value">{{ highestScore }}</div>
                      <div class="stat-label">最高分</div>
                    </div>
                  </div>
                </el-col>
              </el-row>
              
              <el-card class="grades-list-card" shadow="hover" v-if="myGrades.length > 0">
                <div slot="header">
                  <i class="el-icon-s-order"></i>
                  <span>成绩详情</span>
                </div>
                <el-table :data="myGrades" border stripe>
                  <el-table-column prop="assignmentTitle" label="作业名称" min-width="200"></el-table-column>
                  <el-table-column prop="overallScore" label="总分" width="100" align="center">
                    <template slot-scope="scope">
                      <el-tag :type="getScoreTagType(scope.row.overallScore)" size="small">
                        {{ scope.row.overallScore }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="gradeLevel" label="等级" width="100" align="center">
                    <template slot-scope="scope">
                      <el-tag v-if="scope.row.gradeLevel" :type="getLevelTagType(scope.row.gradeLevel)" size="small">
                        {{ scope.row.gradeLevel }}
                      </el-tag>
                      <span v-else>-</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="graderName" label="评阅人" width="120" align="center"></el-table-column>
                  <el-table-column prop="updateTime" label="评阅时间" width="180" align="center">
                    <template slot-scope="scope">
                      {{ formatDateTime(scope.row.updateTime) }}
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="120" align="center">
                    <template slot-scope="scope">
                      <el-button type="primary" size="mini" @click="handleViewGradeDetail(scope.row)" icon="el-icon-view">
                        查看详情
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-card>
              <el-empty v-else description="暂无成绩记录" :image-size="120"></el-empty>
            </el-tab-pane>
          </el-tabs>

          <!-- 成绩详情对话框 -->
          <el-dialog
            title="成绩详情"
            :visible.sync="gradeDetailVisible"
            width="60%"
            top="5vh">
            <div v-if="currentGradeDetail">
              <el-descriptions :column="2" border>
                <el-descriptions-item label="作业名称">
                  {{ currentGradeDetail.assignmentTitle }}
                </el-descriptions-item>
                <el-descriptions-item label="总分">
                  <el-tag :type="getScoreTagType(currentGradeDetail.overallScore)" size="small">
                    {{ currentGradeDetail.overallScore }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="等级">
                  <el-tag v-if="currentGradeDetail.gradeLevel" :type="getLevelTagType(currentGradeDetail.gradeLevel)" size="small">
                    {{ currentGradeDetail.gradeLevel }}
                  </el-tag>
                  <span v-else>-</span>
                </el-descriptions-item>
                <el-descriptions-item label="评阅人">{{ currentGradeDetail.graderName }}</el-descriptions-item>
                <el-descriptions-item label="评阅时间">{{ formatDateTime(currentGradeDetail.updateTime) }}</el-descriptions-item>
              </el-descriptions>
              
              <el-divider content-position="left">教师评语</el-divider>
              <div class="comment-content">
                {{ currentGradeDetail.overallComment || '暂无评语' }}
              </div>
              
              <el-divider content-position="left">各维度得分</el-divider>
              <div class="dimension-scores" v-if="currentGradeDetail.dimensionGrades && currentGradeDetail.dimensionGrades.length > 0">
                <div v-for="dim in currentGradeDetail.dimensionGrades" :key="dim.dimensionId" class="dimension-item">
                  <div class="dimension-name">{{ dim.dimensionName }}</div>
                  <div class="score-bar-wrapper">
                    <div class="score-bar" :style="{ width: (dim.score / dim.maxScore * 100) + '%' }"></div>
                  </div>
                  <div class="score-value">{{ dim.score }} / {{ dim.maxScore }}</div>
                </div>
              </div>
              <el-empty v-else description="暂无维度得分详情" :image-size="80"></el-empty>
            </div>
          </el-dialog>

          <!-- 延期申请对话框 -->
          <el-dialog
            title="申请延期"
            :visible.sync="extensionDialogVisible"
            width="50%"
            :close-on-click-modal="false">
            <el-form label-width="120px">
              <el-form-item label="延期原因">
                <el-input
                  v-model="extensionForm.reason"
                  type="textarea"
                  :rows="4"
                  placeholder="请详细说明延期原因">
                </el-input>
              </el-form-item>
              <el-form-item label="期望延期至">
                <el-date-picker
                  v-model="extensionForm.requestedDeadline"
                  type="datetime"
                  placeholder="选择期望截止时间"
                  style="width: 100%">
                </el-date-picker>
              </el-form-item>
            </el-form>
            <div slot="footer" class="dialog-footer">
              <el-button @click="extensionDialogVisible = false">取消</el-button>
              <el-button type="primary" @click="submitExtensionRequest">提交申请</el-button>
            </div>
          </el-dialog>

          <!-- 文件预览对话框 -->
          <file-preview-dialog
            :visible.sync="previewVisible"
            :submission-id="previewSubmissionId"
            :is-admin="false">
          </file-preview-dialog>
        </div>
      </el-main>
    </el-container>
  </div>
</template>
<script>
import { getAllAssignments } from '@/api/assignment'
import { uploadSubmission, getMyStatusForAssignment, getMyHistoryForAssignment, downloadLatest } from '@/api/submission'
import { createExtensionRequest, getMyExtensionRequests } from '@/api/extension'
import { getMyGrades } from '@/api/grade'
import FilePreviewDialog from '@/components/FilePreviewDialog.vue'
import NotificationBell from '@/components/NotificationBell.vue'
import notificationWebSocket from '@/utils/notificationWebSocket'

export default {
  name: 'StudentHome',
  components: {
    FilePreviewDialog,
    NotificationBell
  },
  data() {
    return {
      username: localStorage.getItem('username'),
      name: localStorage.getItem('name'),
      activeTab: 'assignments',
      assignments: [],
      myGrades: [],
      selectedAssignment: null,
      currentSubmitCount: 0,
      currentHistory: [],
      fileList: [],
      uploading: false,
      uploadAction: '',
      extensionDialogVisible: false,
      extensionForm: {
        assignmentId: null,
        reason: '',
        requestedDeadline: ''
      },
      myExtensionRequests: [],
      countdownTimer: null,
      gradeDetailVisible: false,
      currentGradeDetail: null,
      previewVisible: false,
      previewSubmissionId: null
    }
  },
  computed: {
    averageScore() {
      if (this.myGrades.length === 0) return 0
      const total = this.myGrades.reduce((sum, g) => sum + (g.overallScore || 0), 0)
      return (total / this.myGrades.length).toFixed(1)
    },
    highestScore() {
      if (this.myGrades.length === 0) return 0
      return Math.max(...this.myGrades.map(g => g.overallScore || 0))
    }
  },
  watch: {
    activeTab(newVal) {
      if (newVal === 'grades') {
        this.loadMyGrades()
      }
    }
  },
  mounted() {
    this.loadAllAssignments()
    this.loadMyExtensionRequests()
    this.startCountdownTimer()
    this.initWebSocket()
  },
  beforeDestroy() {
    if (this.countdownTimer) {
      clearInterval(this.countdownTimer)
    }
    notificationWebSocket.disconnect()
  },
  methods: {
    initWebSocket() {
      const userId = localStorage.getItem('userId')
      if (userId) {
        notificationWebSocket.connect(userId).then(() => {
          notificationWebSocket.addListener(() => {
          })
        }).catch(() => {
        })
        notificationWebSocket.requestPermission()
      }
    },
    handleNotificationNavigate(target, data) {
      if (target === 'notification-center') {
        this.$router.push('/notifications')
      } else if (target === 'notification-settings') {
        this.$router.push('/notification-settings')
      } else if (target === 'assignment') {
        this.activeTab = 'assignments'
      }
    },
    loadAllAssignments() {
      getAllAssignments().then(res => {
        this.assignments = res.data
        if (this.assignments.length === 1) {
          this.handleSelectAssignment(this.assignments[0])
        }
      })
    },
    loadMyExtensionRequests() {
      getMyExtensionRequests().then(res => {
        this.myExtensionRequests = res.data
      })
    },
    getAssignmentStatus(assignment) {
      const now = new Date()
      const startTime = assignment.startTime ? new Date(assignment.startTime) : null
      const deadline = assignment.deadline ? new Date(assignment.deadline) : null

      if (startTime && now < startTime) {
        return '未开始'
      } else if (deadline && now > deadline) {
        return '已截止'
      } else if (startTime && now >= startTime && (!deadline || now < deadline)) {
        return '进行中'
      }
      return '未设置'
    },
    getAssignmentStatusType(assignment) {
      const now = new Date()
      const startTime = assignment.startTime ? new Date(assignment.startTime) : null
      const deadline = assignment.deadline ? new Date(assignment.deadline) : null

      if (startTime && now < startTime) {
        return 'info'
      } else if (deadline && now > deadline) {
        return 'danger'
      } else if (startTime && now >= startTime && (!deadline || now < deadline)) {
        return 'success'
      }
      return ''
    },
    getCountdown(assignment) {
      if (!assignment.deadline) return '-'
      const deadline = new Date(assignment.deadline)
      const now = new Date()

      if (now > deadline) return '已截止'

      const diff = deadline - now
      const days = Math.floor(diff / (1000 * 60 * 60 * 24))
      const hours = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60))
      const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60))

      if (days > 0) {
        return `${days}天${hours}小时`
      } else if (hours > 0) {
        return `${hours}小时${minutes}分钟`
      } else {
        return `${minutes}分钟`
      }
    },
    getCountdownColor(assignment) {
      if (!assignment.deadline) return ''
      const deadline = new Date(assignment.deadline)
      const now = new Date()
      const diff = deadline - now
      const hours = diff / (1000 * 60 * 60)

      if (hours < 0) return '#F56C6C'
      if (hours < 24) return '#F56C6C'
      if (hours < 72) return '#E6A23C'
      return '#67C23A'
    },
    getDeadlineCardClass(assignment) {
      if (!assignment.deadline) return 'stat-card-info'
      const deadline = new Date(assignment.deadline)
      const now = new Date()
      const diff = deadline - now
      const hours = diff / (1000 * 60 * 60)

      if (hours < 0) return 'stat-card-danger'
      if (hours < 24) return 'stat-card-danger'
      if (hours < 72) return 'stat-card-warning'
      return 'stat-card-info'
    },
    startCountdownTimer() {
      this.countdownTimer = setInterval(() => {
        // 触发组件更新
      }, 60000)
    },
    handleRequestExtension(assignment) {
      this.extensionForm.assignmentId = assignment.id
      this.extensionForm.reason = ''
      this.extensionForm.requestedDeadline = assignment.deadline ? new Date(assignment.deadline) : new Date()
      this.extensionDialogVisible = true
    },
    submitExtensionRequest() {
      if (!this.extensionForm.reason) {
        this.$message.warning('请输入延期原因')
        return
      }
      if (!this.extensionForm.requestedDeadline) {
        this.$message.warning('请选择期望延期截止时间')
        return
      }
      createExtensionRequest(this.extensionForm).then(() => {
        this.$message.success('延期申请提交成功')
        this.extensionDialogVisible = false
        this.loadMyExtensionRequests()
      })
    },
    handleSelectAssignment(assignment) {
      this.selectedAssignment = assignment
      this.loadAssignmentData(assignment.id)
      this.$nextTick(() => {
        const element = document.querySelector('.stats-row')
        if (element) {
          element.scrollIntoView({ behavior: 'smooth', block: 'start' })
        }
      })
    },
    loadAssignmentData(assignmentId) {
      this.loadStatus(assignmentId)
      this.loadHistory(assignmentId)
    },
    loadStatus(assignmentId) {
      getMyStatusForAssignment(assignmentId).then(res => {
        this.currentSubmitCount = res.data.submitCount || 0
      })
    },
    loadHistory(assignmentId) {
      getMyHistoryForAssignment(assignmentId).then(res => {
        this.currentHistory = res.data || []
      })
    },
    beforeUpload(file) {
      if (!this.selectedAssignment) {
        this.$message.error('请先选择要提交的作业')
        return false
      }
      const fileName = file.name
      const fileExt = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase()
      const allowedTypes = this.selectedAssignment.allowedTypes.split(',')
      if (!allowedTypes.includes(fileExt)) {
        this.$message.error('不支持的文件类型，仅允许：' + this.selectedAssignment.allowedTypes)
        return false
      }
      const fileSizeInMB = file.size / 1024 / 1024
      if (fileSizeInMB > this.selectedAssignment.maxFileSizeMb) {
        this.$message.error('文件大小超过限制，最大允许：' + this.selectedAssignment.maxFileSizeMb + 'MB')
        return false
      }
      if (this.currentSubmitCount >= this.selectedAssignment.maxSubmitTimes) {
        this.$message.error('已达到最大提交次数限制')
        return false
      }
      return true
    },
    submitUpload() {
      if (!this.selectedAssignment) {
        this.$message.warning('请先选择要提交的作业')
        return
      }
      const files = this.$refs.upload.uploadFiles
      if (files.length === 0) {
        this.$message.warning('请先选择文件')
        return
      }
      const file = files[0].raw
      if (!this.beforeUpload(file)) {
        return
      }
      this.uploading = true
      uploadSubmission(file, this.selectedAssignment.id).then(() => {
        this.$message.success('作业提交成功！')
        this.$refs.upload.clearFiles()
        this.fileList = []
        this.loadAssignmentData(this.selectedAssignment.id)
      }).finally(() => {
        this.uploading = false
      })
    },
    handleUploadSuccess() {
      this.$message.success('上传成功')
    },
    handleUploadError() {
      this.$message.error('上传失败')
    },
	    handleDownloadSubmission(submission) {
	      downloadLatest().then(response => {
	        const blob = new Blob([response.data])
	        const contentDisposition = response.headers['content-disposition']
	        let filename = '作业文件'
	        if (contentDisposition) {
	          const filenameMatch = contentDisposition.match(/filename\*=UTF-8''(.+)/)
	          if (filenameMatch) {
	            filename = decodeURIComponent(filenameMatch[1])
	          }
        }
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
	        link.download = filename
	        link.click()
	        window.URL.revokeObjectURL(url)
	        this.$message.success('文件下载成功')
	      }).catch(() => {})
	    },
    formatFileSize(bytes) {
      if (bytes === 0) return '0 B'
      const k = 1024
      const sizes = ['B', 'KB', 'MB', 'GB']
      const i = Math.floor(Math.log(bytes) / Math.log(k))
      return (bytes / Math.pow(k, i)).toFixed(2) + ' ' + sizes[i]
    },
    formatDateTime(dateTime) {
      if (!dateTime) return '-'
      return dateTime.replace('T', ' ').substring(0, 19)
    },
    loadMyGrades() {
      getMyGrades().then(res => {
        this.myGrades = res.data
      })
    },
    handleViewGradeDetail(grade) {
      this.currentGradeDetail = grade
      this.gradeDetailVisible = true
    },
    getScoreTagType(score) {
      if (score >= 90) return 'success'
      if (score >= 80) return 'primary'
      if (score >= 60) return 'warning'
      return 'danger'
    },
    getLevelTagType(level) {
      const typeMap = {
        'A': 'success',
        'B': 'primary',
        'C': 'warning',
        'D': 'info',
        'F': 'danger'
      }
      return typeMap[level] || 'info'
    },
    handleLogout() {
      this.$confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        localStorage.clear()
        this.$message.success('已退出登录')
        this.$router.push('/login')
      })
    },

    handlePreviewSubmission(submission) {
      this.previewSubmissionId = submission.id
      this.previewVisible = true
    }
  }
}
</script>
<style scoped>
.student-container {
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
  backdrop-filter: blur(10px);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.logo-icon {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.header-title h2 {
  margin: 0;
  font-size: 20px;
  color: #303133;
  font-weight: 700;
}

.subtitle {
  font-size: 12px;
  color: #909399;
  font-weight: 400;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 20px;
}

.user-info i {
  font-size: 18px;
  color: #667eea;
}

.username {
  color: #303133;
  font-weight: 600;
  font-size: 14px;
}

.user-id {
  color: #909399;
  font-size: 12px;
}

.el-main {
  padding: 20px;
}

.content-wrapper {
  max-width: 1400px;
  margin: 0 auto;
}

/* 统计卡片 */
.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  margin-bottom: 20px;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: white;
}

.stat-card-primary .stat-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-card-success .stat-icon {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.stat-card-warning .stat-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-card-info .stat-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-card-danger .stat-icon {
  background: linear-gradient(135deg, #f5576c 0%, #f093fb 100%);
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #303133;
  line-height: 1;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

/* 卡片样式 */
.assignment-list-card,
.assignment-card,
.upload-card,
.status-card,
.history-card {
  margin-bottom: 20px;
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(10px);
}

.el-card__header span {
  margin-left: 8px;
  font-weight: 600;
}

/* 上传区域 */
.upload-container {
  padding: 20px 0;
}

.upload-demo {
  text-align: center;
}

.el-upload-dragger {
  width: 100%;
  border: 2px dashed #d9d9d9;
  border-radius: 12px;
  background: #fafafa;
  transition: all 0.3s ease;
}

.el-upload-dragger:hover {
  border-color: #667eea;
  background: #f5f7fa;
}

.el-upload__text {
  color: #606266;
  font-size: 14px;
  margin-top: 10px;
}

.el-upload__text em {
  color: #667eea;
  font-style: normal;
  font-weight: 600;
}

.el-upload__tip {
  margin-top: 15px;
  padding: 15px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 8px;
}

.tip-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 5px 0;
  font-size: 13px;
  color: #606266;
}

.tip-item i {
  color: #667eea;
  font-size: 16px;
}

.tip-item strong {
  color: #667eea;
  font-weight: 700;
}

.upload-actions {
  margin-top: 20px;
  text-align: center;
}

/* 状态卡片 */
.status-actions {
  margin-top: 20px;
  text-align: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header {
    padding: 0 15px;
  }

  .header-left {
    gap: 10px;
  }

  .logo-icon {
    width: 40px;
    height: 40px;
    font-size: 20px;
  }

  .header-title h2 {
    font-size: 16px;
  }

  .user-info {
    padding: 6px 12px;
  }

  .username {
    font-size: 12px;
  }

  .user-id {
    display: none;
  }

  .stat-card {
    padding: 16px;
  }

  .stat-icon {
    width: 50px;
    height: 50px;
    font-size: 24px;
  }

  .stat-value {
    font-size: 24px;
  }

  .el-main {
    padding: 10px;
  }
}

/* 成绩页面样式 */
.main-tabs {
  background: rgba(255, 255, 255, 0.98);
  border-radius: 12px;
}

.grades-stats {
  margin-bottom: 20px;
}

.grades-list-card {
  background: rgba(255, 255, 255, 0.98);
}

.comment-content {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  min-height: 60px;
  line-height: 1.6;
  color: #606266;
}

.dimension-scores {
  padding: 10px 0;
}

.dimension-item {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.dimension-name {
  width: 120px;
  font-size: 14px;
  color: #606266;
}

.score-bar-wrapper {
  flex: 1;
  height: 24px;
  background: #f0f2f5;
  border-radius: 4px;
  overflow: hidden;
  margin: 0 15px;
}

.score-bar {
  height: 100%;
  background: linear-gradient(90deg, #667eea, #764ba2);
  border-radius: 4px;
  transition: width 0.3s ease;
}

.score-value {
  width: 80px;
  text-align: right;
  font-weight: 500;
  color: #303133;
}
</style>
