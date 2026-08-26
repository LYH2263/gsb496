<template>
  <div class="admin-container">
    <el-container>
      <!-- 顶部导航栏 -->
      <el-header class="header">
        <div class="header-left">
          <div class="logo-icon">
            <i class="el-icon-s-platform"></i>
          </div>
          <div class="header-title">
            <h2>作业提交系统</h2>
            <span class="subtitle">管理员端</span>
          </div>
        </div>
        <div class="header-right">
          <notification-bell @navigate="handleNotificationNavigate"></notification-bell>
          <div class="user-info">
            <i class="el-icon-user-solid"></i>
            <span class="username">{{ name }}</span>
            <span class="user-id">({{ username }})</span>
          </div>
          <el-button type="danger" size="small" @click="handleLogout" icon="el-icon-switch-button">
            退出登录
          </el-button>
        </div>
      </el-header>

      <el-container class="main-container">
        <!-- 左侧菜单 -->
        <el-aside width="220px" class="sidebar">
          <el-menu
            :default-active="activeMenu"
            class="sidebar-menu"
            @select="handleMenuSelect"
            background-color="transparent"
            text-color="#303133"
            active-text-color="#667eea">
            <el-menu-item index="dashboard">
              <i class="el-icon-data-line"></i>
              <span slot="title">数据大屏</span>
            </el-menu-item>
            <el-menu-item index="publish">
              <i class="el-icon-plus"></i>
              <span slot="title">创建作业</span>
            </el-menu-item>
            <el-menu-item index="manage">
              <i class="el-icon-document"></i>
              <span slot="title">作业管理</span>
            </el-menu-item>
            <el-menu-item index="class">
              <i class="el-icon-s-custom"></i>
              <span slot="title">班级管理</span>
            </el-menu-item>
            <el-menu-item index="operation-log">
              <i class="el-icon-notebook-2"></i>
              <span slot="title">操作日志</span>
            </el-menu-item>
          </el-menu>
        </el-aside>

        <!-- 主内容区域 -->
        <el-main class="content-area">
          <div class="content-wrapper fade-in">
            <!-- 创建作业页面 -->
            <div v-if="activeMenu === 'publish'">
              <el-card class="publish-card" shadow="hover">
                <div slot="header">
                  <i class="el-icon-plus"></i>
                  <span>{{ editingAssignmentId ? '编辑作业' : '创建新作业' }}</span>
                </div>
                <el-form :model="assignmentForm" :rules="assignmentRules" ref="assignmentForm" label-width="140px">
                  <el-form-item label="作业标题" prop="title">
                    <el-input v-model="assignmentForm.title" placeholder="请输入作业标题"></el-input>
                  </el-form-item>
                  <el-form-item label="作业说明" prop="description">
                    <el-input
                      type="textarea"
                      v-model="assignmentForm.description"
                      :rows="6"
                      placeholder="请输入作业说明，支持多行文本">
                    </el-input>
                  </el-form-item>
                  <el-form-item label="允许的文件类型" prop="allowedTypes">
                    <el-input v-model="assignmentForm.allowedTypes" placeholder="例如：pdf,doc,docx,zip">
                      <template slot="prepend">文件格式</template>
                    </el-input>
                    <div class="form-tip">
                      <i class="el-icon-info"></i>
                      <span>多个类型用英文逗号分隔，如：pdf,doc,docx,zip</span>
                    </div>
                  </el-form-item>
                  <el-form-item label="文件大小限制" prop="maxFileSizeMb">
                    <el-input-number
                      v-model="assignmentForm.maxFileSizeMb"
                      :min="1"
                      :max="100"
                      :step="5">
                    </el-input-number>
                    <span style="margin-left: 10px">MB</span>
                  </el-form-item>
                  <el-form-item label="最大提交次数" prop="maxSubmitTimes">
                    <el-input-number
                      v-model="assignmentForm.maxSubmitTimes"
                      :min="1"
                      :max="10">
                    </el-input-number>
                  </el-form-item>
                  <el-form-item label="开始时间" prop="startTime">
                    <el-date-picker
                      v-model="assignmentForm.startTime"
                      type="datetime"
                      placeholder="选择开始时间"
                      style="width: 100%">
                    </el-date-picker>
                  </el-form-item>
                  <el-form-item label="截止时间" prop="deadline">
                    <el-date-picker
                      v-model="assignmentForm.deadline"
                      type="datetime"
                      placeholder="选择截止时间"
                      style="width: 100%">
                    </el-date-picker>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="handleSaveAssignment" :loading="updating" icon="el-icon-check">
                      {{ editingAssignmentId ? '保存修改' : '创建作业' }}
                    </el-button>
                    <el-button @click="handleResetForm" icon="el-icon-refresh">重置</el-button>
                    <el-button v-if="editingAssignmentId" @click="handleCancelEdit" icon="el-icon-close">取消编辑</el-button>
                  </el-form-item>
                </el-form>
              </el-card>
            </div>

            <!-- 作业管理页面 -->
            <div v-if="activeMenu === 'manage'">
              <el-tabs v-model="activeManageTab" type="border-card">
                <el-tab-pane label="作业管理" name="assignments">
                  <span slot="label">
                    <i class="el-icon-document"></i> 作业管理
                    <el-tag size="small" style="margin-left: 10px">{{ assignments.length }}</el-tag>
                  </span>
                  <el-table :data="assignments" border stripe v-if="assignments.length > 0">
                  <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
                  <el-table-column prop="title" label="作业标题" min-width="200" show-overflow-tooltip></el-table-column>
                  <el-table-column prop="description" label="作业说明" min-width="250" show-overflow-tooltip></el-table-column>
                  <el-table-column prop="allowedTypes" label="允许的文件类型" width="180" align="center">
                    <template slot-scope="scope">
                      <el-tag v-for="type in scope.row.allowedTypes.split(',')" :key="type" size="small" style="margin: 2px">
                        .{{ type }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="maxFileSizeMb" label="文件大小限制" width="120" align="center">
                    <template slot-scope="scope">
                      <el-tag type="warning" size="small">{{ scope.row.maxFileSizeMb }} MB</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="maxSubmitTimes" label="最大提交次数" width="120" align="center">
                    <template slot-scope="scope">
                      <el-tag type="success" size="small">{{ scope.row.maxSubmitTimes }} 次</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="状态" width="100" align="center">
                    <template slot-scope="scope">
                      <el-tag :type="getAssignmentStatusType(scope.row)" size="small">
                        {{ getAssignmentStatusText(scope.row) }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="倒计时" width="180" align="center">
                    <template slot-scope="scope">
                      <span v-if="getCountdown(scope.row)">{{ getCountdown(scope.row) }}</span>
                      <span v-else>-</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="startTime" label="开始时间" width="180" align="center">
                    <template slot-scope="scope">
                      {{ formatDateTime(scope.row.startTime) }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="deadline" label="截止时间" width="180" align="center">
                    <template slot-scope="scope">
                      {{ formatDateTime(scope.row.deadline) }}
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="480" align="center" fixed="right">
                    <template slot-scope="scope">
                      <el-button type="warning" size="mini" @click="handleEditAssignment(scope.row)" icon="el-icon-edit">
                        编辑
                      </el-button>
                      <el-button type="primary" size="mini" @click="handleViewStatus(scope.row.id)" icon="el-icon-view">
                        查看提交
                      </el-button>
                      <el-button type="success" size="mini" @click="handleGradeAssignment(scope.row.id)" icon="el-icon-edit-outline">
                        评分
                      </el-button>
                      <el-button type="info" size="mini" @click="handleViewStatistics(scope.row.id)" icon="el-icon-data-line">
                        统计
                      </el-button>
                      <el-button type="danger" size="mini" @click="handlePlagiarismCheck(scope.row.id)" icon="el-icon-search">
                        查重
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
                <el-empty v-else description="暂无作业" :image-size="120"></el-empty>
                </el-tab-pane>

                <el-tab-pane label="延期审批" name="extension">
                  <span slot="label">
                    <i class="el-icon-time"></i> 延期审批
                    <el-tag v-if="pendingRequests.length > 0" type="danger" size="small" style="margin-left: 10px">
                      {{ pendingRequests.length }}
                    </el-tag>
                  </span>

                  <div style="margin-bottom: 20px">
                    <el-button
                      type="primary"
                      size="small"
                      @click="handleBatchApprove(true)"
                      :disabled="selectedRequests.length === 0"
                      icon="el-icon-check">
                      批量通过
                    </el-button>
                    <el-button
                      type="danger"
                      size="small"
                      @click="handleBatchApprove(false)"
                      :disabled="selectedRequests.length === 0"
                      icon="el-icon-close">
                      批量拒绝
                    </el-button>
                    <el-button
                      size="small"
                      @click="loadExtensionRequests"
                      icon="el-icon-refresh">
                      刷新
                    </el-button>
                  </div>

                  <el-tabs v-model="extensionTab" type="card">
                    <el-tab-pane label="待审批" name="pending">
                      <el-table
                        :data="pendingRequests"
                        border
                        stripe
                        @selection-change="handleSelectionChange"
                        v-if="pendingRequests.length > 0">
                        <el-table-column type="selection" width="55"></el-table-column>
                        <el-table-column prop="assignmentTitle" label="作业名称" min-width="150"></el-table-column>
                        <el-table-column prop="studentName" label="申请人" width="120"></el-table-column>
                        <el-table-column prop="studentUsername" label="学号" width="120"></el-table-column>
                        <el-table-column prop="reason" label="延期原因" min-width="200" show-overflow-tooltip></el-table-column>
                        <el-table-column prop="originalDeadline" label="原截止时间" width="180">
                          <template slot-scope="scope">
                            {{ formatDateTime(scope.row.originalDeadline) }}
                          </template>
                        </el-table-column>
                        <el-table-column prop="requestedDeadline" label="申请延期至" width="180">
                          <template slot-scope="scope">
                            {{ formatDateTime(scope.row.requestedDeadline) }}
                          </template>
                        </el-table-column>
                        <el-table-column prop="requestTime" label="申请时间" width="180">
                          <template slot-scope="scope">
                            {{ formatDateTime(scope.row.requestTime) }}
                          </template>
                        </el-table-column>
                        <el-table-column label="操作" width="200" fixed="right">
                          <template slot-scope="scope">
                            <el-button type="success" size="mini" @click="handleApproveRequest(scope.row, true)" icon="el-icon-check">
                              通过
                            </el-button>
                            <el-button type="danger" size="mini" @click="handleApproveRequest(scope.row, false)" icon="el-icon-close">
                              拒绝
                            </el-button>
                          </template>
                        </el-table-column>
                      </el-table>
                      <el-empty v-else description="暂无待审批申请" :image-size="120"></el-empty>
                    </el-tab-pane>

                    <el-tab-pane label="已审批" name="approved">
                      <el-table :data="approvedRequests" border stripe v-if="approvedRequests.length > 0">
                        <el-table-column prop="assignmentTitle" label="作业名称" min-width="150"></el-table-column>
                        <el-table-column prop="studentName" label="申请人" width="120"></el-table-column>
                        <el-table-column prop="reason" label="延期原因" min-width="200" show-overflow-tooltip></el-table-column>
                        <el-table-column prop="approvedDeadline" label="批准截止时间" width="180">
                          <template slot-scope="scope">
                            {{ formatDateTime(scope.row.approvedDeadline) }}
                          </template>
                        </el-table-column>
                        <el-table-column prop="approverName" label="审批人" width="120"></el-table-column>
                        <el-table-column prop="approveComment" label="审批意见" min-width="150" show-overflow-tooltip></el-table-column>
                        <el-table-column prop="status" label="状态" width="100">
                          <template slot-scope="scope">
                            <el-tag :type="scope.row.status === 'APPROVED' ? 'success' : 'danger'" size="small">
                              {{ scope.row.status === 'APPROVED' ? '已通过' : '已拒绝' }}
                            </el-tag>
                          </template>
                        </el-table-column>
                        <el-table-column prop="approveTime" label="审批时间" width="180">
                          <template slot-scope="scope">
                            {{ formatDateTime(scope.row.approveTime) }}
                          </template>
                        </el-table-column>
                      </el-table>
                      <el-empty v-else description="暂无已审批申请" :image-size="120"></el-empty>
                    </el-tab-pane>
                  </el-tabs>
                </el-tab-pane>
              </el-tabs>
            </div>

            <!-- 班级管理页面 -->
            <div v-if="activeMenu === 'class'">
              <el-row :gutter="20">
                <el-col :span="6">
                  <el-card class="tree-card" shadow="hover">
                    <div slot="header" class="clearfix">
                      <span>班级架构</span>
                      <el-button
                        style="float: right; padding: 3px 0"
                        type="text"
                        @click="loadClassTree">刷新</el-button>
                    </div>
                    <el-tree
                      :data="classTreeData"
                      :props="defaultTreeProps"
                      node-key="id"
                      @node-click="handleClassNodeClick"
                      highlight-current
                      default-expand-all>
                      <span slot-scope="{ node, data }" class="custom-tree-node">
                        <span :class="getTreeIconClass(data.type)"></span>
                        <span class="node-label">{{ node.label }}</span>
                      </span>
                    </el-tree>
                  </el-card>
                </el-col>

                <el-col :span="18">
                  <el-card v-if="selectedClassId" class="class-detail-card" shadow="hover">
                    <div slot="header" class="clearfix">
                      <span>{{ selectedClassName }} - 班级详情</span>
                      <div style="float: right">
                        <el-button type="primary" size="small" @click="showCompareDialog">班级对比</el-button>
                        <el-button type="success" size="small" @click="showTransferDialog">学生调班</el-button>
                      </div>
                    </div>

                    <el-row :gutter="20" class="stats-row">
                      <el-col :span="6">
                        <div class="stat-item">
                          <div class="stat-label">学生人数</div>
                          <div class="stat-value">{{ classDetail.statistics?.studentCount || 0 }}</div>
                        </div>
                      </el-col>
                      <el-col :span="6">
                        <div class="stat-item">
                          <div class="stat-label">作业提交率</div>
                          <div class="stat-value">{{ classDetail.statistics?.submissionRate || 0 }}%</div>
                        </div>
                      </el-col>
                      <el-col :span="6">
                        <div class="stat-item">
                          <div class="stat-label">平均提交次数</div>
                          <div class="stat-value">{{ classDetail.statistics?.avgSubmissionCount || 0 }}</div>
                        </div>
                      </el-col>
                      <el-col :span="6">
                        <div class="stat-item">
                          <div class="stat-label">总作业数</div>
                          <div class="stat-value">{{ classDetail.statistics?.totalAssignments || 0 }}</div>
                        </div>
                      </el-col>
                    </el-row>

                    <el-divider></el-divider>

                    <h4>学生列表</h4>
                    <el-table ref="classStudentTable" :data="classDetail.students || []" border stripe>
                      <el-table-column type="selection" width="55"></el-table-column>
                      <el-table-column prop="username" label="学号" width="120"></el-table-column>
                      <el-table-column prop="name" label="姓名" width="120"></el-table-column>
                      <el-table-column prop="submissionCount" label="提交次数" width="120"></el-table-column>
                      <el-table-column prop="submissionRate" label="提交率" width="120">
                        <template slot-scope="scope">
                          {{ scope.row.submissionRate }}%
                        </template>
                      </el-table-column>
                      <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
                    </el-table>
                  </el-card>

                  <el-card v-else class="empty-class-card" shadow="hover">
                    <el-empty description="请从左侧选择一个班级查看详情"></el-empty>
                  </el-card>
                </el-col>
              </el-row>
            </div>
          </div>
        </el-main>
      </el-container>
    </el-container>

    <!-- 提交情况对话框 -->
    <el-dialog
      title="班级提交情况"
      :visible.sync="statusDialogVisible"
      width="95%"
      top="5vh"
      :close-on-click-modal="false">
      <el-tabs v-model="statusTab" type="border-card">
        <el-tab-pane name="submitted">
          <span slot="label">
            <i class="el-icon-check"></i> 已提交 ({{ submittedCount }})
          </span>
          <el-table :data="submittedList" border stripe max-height="500">
            <el-table-column prop="username" label="学号" min-width="150" align="center"></el-table-column>
            <el-table-column prop="studentName" label="姓名" min-width="150" align="center"></el-table-column>
            <el-table-column prop="latestSubmitTime" label="最新提交时间" min-width="200" align="center"></el-table-column>
            <el-table-column prop="submitCount" label="提交次数" min-width="150" align="center">
              <template slot-scope="scope">
                <el-tag type="primary" size="small">
                  {{ scope.row.submitCount }} / {{ scope.row.maxSubmitTimes }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" min-width="350" align="center">
              <template slot-scope="scope">
                <el-button type="success" size="mini" @click="previewSubmissionFromList(scope.row)" icon="el-icon-view">
                  在线预览
                </el-button>
                <el-button type="primary" size="mini" @click="viewStudentHistory(scope.row)" icon="el-icon-document">
                  查看记录
                </el-button>
                <el-button type="success" size="mini" @click="downloadStudentFile(scope.row)" icon="el-icon-download">
                  下载
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane name="notSubmitted">
          <span slot="label">
            <i class="el-icon-warning"></i> 未提交 ({{ notSubmittedCount }})
          </span>
          <el-table :data="notSubmittedList" border stripe max-height="500">
            <el-table-column prop="username" label="学号" min-width="200" align="center"></el-table-column>
            <el-table-column prop="studentName" label="姓名" min-width="200" align="center"></el-table-column>
            <el-table-column label="状态" min-width="200" align="center">
              <template>
                <el-tag type="danger" size="small">未提交</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>

    <!-- 审批对话框 -->
    <el-dialog
      :title="approveForm.approved ? '批准延期申请' : '拒绝延期申请'"
      :visible.sync="approveDialogVisible"
      width="50%"
      :close-on-click-modal="false">
      <el-descriptions :column="1" border v-if="currentApproveRequest">
        <el-descriptions-item label="作业名称">{{ currentApproveRequest.assignmentTitle }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ currentApproveRequest.studentName }}</el-descriptions-item>
        <el-descriptions-item label="延期原因">{{ currentApproveRequest.reason }}</el-descriptions-item>
        <el-descriptions-item label="原截止时间">{{ formatDateTime(currentApproveRequest.originalDeadline) }}</el-descriptions-item>
        <el-descriptions-item label="申请延期至">{{ formatDateTime(currentApproveRequest.requestedDeadline) }}</el-descriptions-item>
      </el-descriptions>
      <el-form label-width="100px" style="margin-top: 20px">
        <el-form-item label="批准截止时间" v-if="approveForm.approved">
          <el-date-picker
            v-model="approveForm.approvedDeadline"
            type="datetime"
            placeholder="选择批准截止时间"
            style="width: 100%">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="审批意见">
          <el-input
            v-model="approveForm.approveComment"
            type="textarea"
            :rows="3"
            placeholder="请输入审批意见">
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="approveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmApprove">确定</el-button>
      </div>
    </el-dialog>

    <!-- 学生提交记录对话框 -->
    <el-dialog
      title="学生提交记录"
      :visible.sync="historyDialogVisible"
      width="70%"
      :close-on-click-modal="false">
      <div v-if="selectedStudent" class="student-info">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="学号">{{ selectedStudent.username }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ selectedStudent.studentName }}</el-descriptions-item>
          <el-descriptions-item label="提交次数">
            <el-tag type="primary">{{ selectedStudent.submitCount }} / {{ selectedStudent.maxSubmitTimes }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>
        <el-table :data="studentHistory" border stripe style="margin-top: 20px" max-height="400">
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
        </el-table>
      </div>
    </el-dialog>

    <!-- 班级对比对话框 -->
    <el-dialog title="班级对比" :visible.sync="compareDialogVisible" width="70%">
      <div class="compare-container">
        <el-checkbox-group v-model="selectedCompareClasses">
          <el-checkbox v-for="cls in allClasses" :key="cls.id" :label="cls.id">
            {{ cls.name }}
          </el-checkbox>
        </el-checkbox-group>

        <el-button type="primary" @click="loadCompareData" style="margin: 20px 0" :disabled="selectedCompareClasses.length < 2">
          生成对比图表
        </el-button>

        <div v-if="compareData.length > 0" class="chart-container">
          <div class="chart-title">作业提交率对比</div>
          <div class="bar-chart">
            <div v-for="item in compareData" :key="item.classId" class="bar-item">
              <div class="bar-label">{{ item.className }}</div>
              <div class="bar-wrapper">
                <div class="bar" :style="{ width: item.submissionRate + '%' }"></div>
              </div>
              <div class="bar-value">{{ item.submissionRate }}%</div>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 学生调班对话框 -->
    <el-dialog title="批量调班" :visible.sync="transferDialogVisible" width="50%">
      <div class="transfer-container">
        <p>已选择 {{ selectedTransferStudents.length }} 名学生</p>
        <el-form label-width="100px">
          <el-form-item label="目标班级">
            <el-select v-model="targetClassId" placeholder="请选择班级" style="width: 100%">
              <el-option v-for="cls in allClasses" :key="cls.id" :label="cls.name" :value="cls.id"></el-option>
            </el-select>
          </el-form-item>
        </el-form>
        <div slot="footer" class="dialog-footer">
          <el-button @click="transferDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmTransfer" :disabled="!targetClassId || selectedTransferStudents.length === 0">确认调班</el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 评分面板对话框 -->
    <el-dialog
      title="作业评分"
      :visible.sync="gradeDialogVisible"
      width="90%"
      top="5vh"
      :close-on-click-modal="false">
      <div v-if="gradeSubmissions.length > 0" class="grade-container">
        <div class="grade-header">
          <el-button-group>
            <el-button size="small" @click="handlePrevSubmission" :disabled="currentGradeIndex === 0" icon="el-icon-arrow-left">
              上一份
            </el-button>
            <el-button size="small">{{ currentGradeIndex + 1 }} / {{ gradeSubmissions.length }}</el-button>
            <el-button size="small" @click="handleNextSubmission" :disabled="currentGradeIndex === gradeSubmissions.length - 1" icon="el-icon-arrow-right">
              下一份
            </el-button>
          </el-button-group>
          <span class="student-info">
            学生：{{ currentGradeSubmission?.studentName }} ({{ currentGradeSubmission?.studentUsername }})
            <el-tag v-if="currentGradeSubmission?.isGraded" type="success">已评分</el-tag>
            <el-tag v-else type="warning">未评分</el-tag>
          </span>
        </div>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-card class="file-preview-card" shadow="hover">
              <div slot="header">
                <i class="el-icon-document"></i> 文件预览
              </div>
              <div class="file-info">
                <p><strong>文件名：</strong>{{ currentGradeSubmission?.fileOriginalName }}</p>
                <p><strong>提交时间：</strong>{{ currentGradeSubmission?.submitTime }}</p>
                <p><strong>提交次数：</strong>{{ currentGradeSubmission?.submitCount }}</p>
                <el-button type="success" size="small" @click="previewSubmissionFile" icon="el-icon-view">
                  在线预览
                </el-button>
                <el-button type="primary" size="small" @click="downloadGradeFile" icon="el-icon-download" style="margin-left: 10px">
                  下载文件
                </el-button>
              </div>
            </el-card>
          </el-col>

          <el-col :span="12">
            <el-card class="grade-form-card" shadow="hover">
              <div slot="header">
                <i class="el-icon-edit"></i> 评分表单
              </div>
              <el-form label-width="100px">
                <el-form-item label="评分方式">
                  <el-radio-group v-model="gradeForm.gradeType">
                    <el-radio label="PERCENTAGE">百分制</el-radio>
                    <el-radio label="LEVEL">等级制</el-radio>
                  </el-radio-group>
                </el-form-item>

                <el-form-item label="总分" v-if="gradeForm.gradeType === 'PERCENTAGE'">
                  <el-slider v-model="gradeForm.overallScore" :max="100" :step="1" show-input></el-slider>
                </el-form-item>

                <el-form-item label="等级" v-if="gradeForm.gradeType === 'LEVEL'">
                  <el-select v-model="gradeForm.gradeLevel" placeholder="请选择等级">
                    <el-option label="A" value="A"></el-option>
                    <el-option label="B" value="B"></el-option>
                    <el-option label="C" value="C"></el-option>
                    <el-option label="D" value="D"></el-option>
                    <el-option label="F" value="F"></el-option>
                  </el-select>
                </el-form-item>

                <el-divider content-position="left">维度评分</el-divider>
                <div v-for="dimension in gradeDimensions" :key="dimension.id" class="dimension-grade">
                  <el-form-item :label="dimension.name">
                    <el-slider 
                      v-model="dimensionGrades[dimension.id]" 
                      :max="Number(dimension.maxScore)" 
                      :step="0.5" 
                      show-input>
                    </el-slider>
                    <span style="margin-left: 10px">/ {{ dimension.maxScore }}</span>
                  </el-form-item>
                </div>

                <el-divider content-position="left">评语</el-divider>
                <el-form-item label="常用评语">
                  <el-select v-model="selectedTemplate" placeholder="选择常用评语" @change="applyCommentTemplate">
                    <el-option 
                      v-for="template in commentTemplates" 
                      :key="template.id" 
                      :label="template.title" 
                      :value="template.content">
                    </el-option>
                  </el-select>
                  <el-button type="text" @click="showTemplateManager = true">管理评语</el-button>
                </el-form-item>
                <el-form-item label="评语">
                  <el-input 
                    v-model="gradeForm.overallComment" 
                    type="textarea" 
                    :rows="4"
                    placeholder="请输入评语">
                  </el-input>
                </el-form-item>
              </el-form>
              <div class="grade-actions">
                <el-button type="primary" @click="submitGrade" :loading="gradeSubmitting" icon="el-icon-check">
                  提交评分
                </el-button>
                <el-button @click="resetGradeForm" icon="el-icon-refresh">
                  重置
                </el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      <el-empty v-else description="暂无待评分作业"></el-empty>
    </el-dialog>

    <!-- 成绩统计对话框 -->
    <el-dialog
      title="成绩统计"
      :visible.sync="statisticsDialogVisible"
      width="80%"
      top="5vh">
      <div v-if="gradeStatistics" class="statistics-container">
        <h3>{{ gradeStatistics.assignmentTitle }}</h3>
        
        <el-row :gutter="20" class="stats-cards">
          <el-col :span="6">
            <div class="stat-card stat-card-primary">
              <div class="stat-value">{{ gradeStatistics.totalStudents }}</div>
              <div class="stat-label">总学生数</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card stat-card-success">
              <div class="stat-value">{{ gradeStatistics.gradedCount }}</div>
              <div class="stat-label">已评分</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card stat-card-warning">
              <div class="stat-value">{{ gradeStatistics.averageScore }}</div>
              <div class="stat-label">平均分</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card stat-card-info">
              <div class="stat-value">{{ gradeStatistics.highestScore }}</div>
              <div class="stat-label">最高分</div>
            </div>
          </el-col>
        </el-row>

        <el-row :gutter="20" style="margin-top: 20px">
          <el-col :span="12">
            <el-card shadow="hover">
              <div slot="header">分数分布</div>
              <div class="distribution-chart">
                <div v-for="item in gradeStatistics.scoreDistribution" :key="item.range" class="chart-item">
                  <div class="chart-label">{{ item.range }}</div>
                  <div class="chart-bar-wrapper">
                    <div class="chart-bar" :style="{ width: (item.count / gradeStatistics.gradedCount * 100) + '%' }"></div>
                  </div>
                  <div class="chart-value">{{ item.count }}人</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card shadow="hover">
              <div slot="header">各维度平均分</div>
              <div class="radar-chart">
                <div v-for="dim in gradeStatistics.dimensionStatistics" :key="dim.dimensionId" class="radar-item">
                  <div class="radar-label">{{ dim.dimensionName }}</div>
                  <div class="radar-bar-wrapper">
                    <div class="radar-bar" :style="{ width: (dim.averageScore / dim.maxScore * 100) + '%' }"></div>
                  </div>
                  <div class="radar-value">{{ dim.averageScore }}</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <div style="margin-top: 20px; text-align: center">
          <el-button type="primary" @click="exportGradeExcel" icon="el-icon-download">导出成绩单</el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 评语模板管理对话框 -->
    <el-dialog
      title="评语模板管理"
      :visible.sync="showTemplateManager"
      width="50%">
      <el-form label-width="100px">
        <el-form-item label="模板标题">
          <el-input v-model="newTemplate.title" placeholder="请输入模板标题"></el-input>
        </el-form-item>
        <el-form-item label="评语内容">
          <el-input 
            v-model="newTemplate.content" 
            type="textarea" 
            :rows="3"
            placeholder="请输入评语内容">
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="addCommentTemplate" icon="el-icon-plus">添加模板</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="commentTemplates" border stripe>
        <el-table-column prop="title" label="模板标题" min-width="150"></el-table-column>
        <el-table-column prop="content" label="评语内容" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" width="100" align="center">
          <template slot-scope="scope">
            <el-button type="danger" size="mini" @click="deleteTemplate(scope.row.id)" icon="el-icon-delete">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 查重对话框 -->
    <el-dialog
      title="作业查重检测"
      :visible.sync="plagiarismDialogVisible"
      width="80%"
      top="5vh"
      @close="closePlagiarismDialog">
      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="8">
          <el-form label-width="100px">
            <el-form-item label="相似度阈值">
              <el-slider
                v-model="similarityThreshold"
                :min="0.1"
                :max="1"
                :step="0.05"
                show-input
                :disabled="plagiarismLoading">
              </el-slider>
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                @click="startPlagiarismCheck"
                :loading="plagiarismLoading"
                icon="el-icon-search">
                开始查重
              </el-button>
            </el-form-item>
          </el-form>
        </el-col>
        <el-col :span="16" v-if="plagiarismCheckResult">
          <el-card shadow="hover">
            <div slot="header">
              <span>查重统计</span>
              <el-tag :type="plagiarismCheckResult.status === 'COMPLETED' ? 'success' : 'warning'">
                {{ formatCheckStatus(plagiarismCheckResult.status) }}
              </el-tag>
            </div>
            <el-row :gutter="20">
              <el-col :span="6">
                <div class="stat-item">
                  <div class="stat-value">{{ plagiarismCheckResult.checkedCount }}</div>
                  <div class="stat-label">已检测</div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-item risk-high">
                  <div class="stat-value">{{ plagiarismCheckResult.highRiskCount || 0 }}</div>
                  <div class="stat-label">高风险</div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-item risk-medium">
                  <div class="stat-value">{{ plagiarismCheckResult.mediumRiskCount || 0 }}</div>
                  <div class="stat-label">中风险</div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-item risk-low">
                  <div class="stat-value">{{ plagiarismCheckResult.lowRiskCount || 0 }}</div>
                  <div class="stat-label">低风险</div>
                </div>
              </el-col>
            </el-row>
          </el-card>
        </el-col>
      </el-row>

      <el-tabs v-if="plagiarismCheckResult && plagiarismCheckResult.results" type="border-card">
        <el-tab-pane label="检测结果" name="results">
          <el-table :data="plagiarismCheckResult.results" border stripe max-height="400">
            <el-table-column prop="studentName" label="学生1" width="120"></el-table-column>
            <el-table-column prop="studentUsername" label="学号1" width="120"></el-table-column>
            <el-table-column prop="comparedStudentName" label="学生2" width="120"></el-table-column>
            <el-table-column prop="comparedStudentUsername" label="学号2" width="120"></el-table-column>
            <el-table-column prop="similarityScore" label="相似度" width="120" align="center">
              <template slot-scope="scope">
                <el-progress
                  :percentage="(scope.row.similarityScore * 100).toFixed(1)"
                  :color="getProgressColor(scope.row.similarityScore)">
                </el-progress>
              </template>
            </el-table-column>
            <el-table-column prop="riskLevel" label="风险等级" width="100" align="center">
              <template slot-scope="scope">
                <el-tag :type="getRiskTagType(scope.row.riskLevel)" size="small">
                  {{ getRiskLabel(scope.row.riskLevel) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" align="center">
              <template slot-scope="scope">
                <el-button type="primary" size="mini" @click="viewPlagiarismReport(scope.row)" icon="el-icon-view">
                  查看详情
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="历史记录" name="history">
          <el-table :data="plagiarismHistory" border stripe max-height="400">
            <el-table-column prop="startTime" label="检测时间" width="180">
              <template slot-scope="scope">
                {{ formatDateTime(scope.row.startTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="similarityThreshold" label="阈值" width="100" align="center">
              <template slot-scope="scope">
                {{ (scope.row.similarityThreshold * 100).toFixed(0) }}%
              </template>
            </el-table-column>
            <el-table-column prop="checkedCount" label="已检测" width="100" align="center"></el-table-column>
            <el-table-column prop="highRiskCount" label="高风险" width="100" align="center">
              <template slot-scope="scope">
                <el-tag v-if="scope.row.highRiskCount > 0" type="danger" size="small">
                  {{ scope.row.highRiskCount }}
                </el-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="mediumRiskCount" label="中风险" width="100" align="center">
              <template slot-scope="scope">
                <el-tag v-if="scope.row.mediumRiskCount > 0" type="warning" size="small">
                  {{ scope.row.mediumRiskCount }}
                </el-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="lowRiskCount" label="低风险" width="100" align="center">
              <template slot-scope="scope">
                <el-tag v-if="scope.row.lowRiskCount > 0" type="info" size="small">
                  {{ scope.row.lowRiskCount }}
                </el-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100" align="center">
              <template slot-scope="scope">
                <el-tag :type="scope.row.status === 'COMPLETED' ? 'success' : scope.row.status === 'FAILED' ? 'danger' : 'warning'" size="small">
                  {{ formatCheckStatus(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>

      <el-empty v-if="!plagiarismCheckResult && !plagiarismLoading" description="点击开始查重按钮进行作业相似度检测"></el-empty>
    </el-dialog>

    <!-- 文件预览对话框 -->
    <file-preview-dialog
      :visible.sync="previewVisible"
      :submission-id="previewSubmissionId"
      :is-admin="true">
    </file-preview-dialog>
  </div>
</template>

<script>
import { getCurrentAssignment, getAllAssignments, createAssignment, updateAssignmentById } from '@/api/assignment'
import { getClassStatus, getStudentHistory, downloadStudentLatest } from '@/api/admin'
import { getClassTree, getClassDetail, getClassList, getMultipleClassStatistics, transferStudents } from '@/api/classManagement'
import { getAllExtensionRequests, approveExtensionRequest, batchApproveExtensionRequests } from '@/api/extension'
import { 
  getSubmissionsWithGradeStatus, 
  getGradeDimensions, 
  getCommentTemplates,
  createCommentTemplate,
  deleteCommentTemplate,
  gradeSubmission,
  getGradeStatistics,
  exportGrades
} from '@/api/grade'
import {
  startPlagiarismCheck,
  getCheckResult,
  getCheckHistory,
  getPlagiarismStatistics
} from '@/api/plagiarism'
import FilePreviewDialog from '@/components/FilePreviewDialog.vue'
import NotificationBell from '@/components/NotificationBell.vue'
import notificationWebSocket from '@/utils/notificationWebSocket'

export default {
  name: 'AdminHome',
  components: {
    FilePreviewDialog,
    NotificationBell
  },
  data() {
    return {
      username: localStorage.getItem('username'),
      name: localStorage.getItem('name'),
      activeMenu: 'manage',
      assignment: null,
      assignments: [],
      editingAssignmentId: null,
      assignmentForm: {
        title: '',
        description: '',
        allowedTypes: 'pdf,doc,docx,zip',
        maxFileSizeMb: 20,
        maxSubmitTimes: 3,
        startTime: '',
        deadline: ''
      },
      countdownTimer: null,
      activeManageTab: 'assignments',
      extensionTab: 'pending',
      extensionRequests: [],
      selectedRequests: [],
      approveDialogVisible: false,
      currentApproveRequest: null,
      approveForm: {
        approved: true,
        approvedDeadline: '',
        approveComment: ''
      },
      assignmentRules: {
        title: [
          { required: true, message: '请输入作业标题', trigger: 'blur' },
          { max: 200, message: '作业标题不能超过200个字符', trigger: 'blur' }
        ],
        description: [
          { max: 5000, message: '作业说明不能超过5000个字符', trigger: 'blur' }
        ],
        allowedTypes: [
          { required: true, message: '请输入允许的文件类型', trigger: 'blur' },
          { pattern: /^[a-z0-9]+(,[a-z0-9]+)*$/, message: '文件类型格式不正确，应为小写字母和数字，用逗号分隔', trigger: 'blur' }
        ],
        maxFileSizeMb: [
          { required: true, message: '请输入文件大小限制', trigger: 'blur' }
        ],
        maxSubmitTimes: [
          { required: true, message: '请输入最大提交次数', trigger: 'blur' }
        ]
      },
      updating: false,
      submittedList: [],
      notSubmittedList: [],
      submittedCount: 0,
      notSubmittedCount: 0,
      statusDialogVisible: false,
      statusTab: 'submitted',
      historyDialogVisible: false,
      selectedStudent: null,
      studentHistory: [],
      currentAssignmentId: null,
      // 班级管理相关数据
      classTreeData: [],
      defaultTreeProps: {
        children: 'children',
        label: 'label'
      },
      selectedClassId: null,
      selectedClassName: '',
      classDetail: {},
      allClasses: [],
      compareDialogVisible: false,
      selectedCompareClasses: [],
      compareData: [],
      transferDialogVisible: false,
      targetClassId: null,
      selectedTransferStudents: [],
      // 评分相关数据
      gradeDialogVisible: false,
      statisticsDialogVisible: false,
      gradeAssignmentId: null,
      gradeSubmissions: [],
      currentGradeIndex: 0,
      gradeDimensions: [],
      dimensionGrades: {},
      commentTemplates: [],
      selectedTemplate: '',
      gradeSubmitting: false,
      gradeForm: {
        gradeType: 'PERCENTAGE',
        overallScore: 80,
        gradeLevel: '',
        overallComment: ''
      },
      gradeStatistics: null,
      showTemplateManager: false,
      newTemplate: {
        title: '',
        content: ''
      },
      previewVisible: false,
      previewSubmissionId: null,
      // 查重相关数据
      plagiarismDialogVisible: false,
      plagiarismAssignmentId: null,
      plagiarismLoading: false,
      similarityThreshold: 0.6,
      currentCheckId: null,
      plagiarismCheckResult: null,
      plagiarismHistory: [],
      plagiarismPollingTimer: null
    }
  },
  computed: {
    currentGradeSubmission() {
      return this.gradeSubmissions[this.currentGradeIndex] || null
    },
    pendingRequests() {
      return this.extensionRequests.filter(r => r.status === 'PENDING')
    },
    approvedRequests() {
      return this.extensionRequests.filter(r => r.status !== 'PENDING')
    }
  },
  mounted() {
    this.loadAllAssignments()
    this.loadExtensionRequests()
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
      }
    },
    handleMenuSelect(index) {
      if (index === 'dashboard') {
        this.$router.push('/admin-dashboard')
        return
      }
      if (index === 'operation-log') {
        this.$router.push('/operation-log')
        return
      }
      this.activeMenu = index
      if (index === 'publish') {
        // 切换到创建页面时，重置表单
        if (!this.editingAssignmentId) {
          this.handleResetForm()
        }
      } else if (index === 'manage') {
        this.loadAllAssignments()
      } else if (index === 'class') {
        this.loadClassTree()
        this.loadAllClasses()
      }
    },
    loadAssignment() {
      getCurrentAssignment().then(res => {
        this.assignment = res.data
      })
    },
    loadAllAssignments() {
      getAllAssignments().then(res => {
        this.assignments = res.data
      })
    },
    loadExtensionRequests() {
      getAllExtensionRequests().then(res => {
        this.extensionRequests = res.data
      })
    },
    handleSelectionChange(selection) {
      this.selectedRequests = selection
    },
    handleApproveRequest(request, approved) {
      this.currentApproveRequest = request
      this.approveForm.approved = approved
      this.approveForm.approvedDeadline = request.requestedDeadline
      this.approveForm.approveComment = ''
      this.approveDialogVisible = true
    },
    confirmApprove() {
      approveExtensionRequest(this.currentApproveRequest.id, this.approveForm).then(() => {
        this.$message.success('审批成功')
        this.approveDialogVisible = false
        this.loadExtensionRequests()
      })
    },
    handleBatchApprove(approved) {
      this.$confirm(`确定批量${approved ? '通过' : '拒绝'}选中的${this.selectedRequests.length}条申请吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        const requestIds = this.selectedRequests.map(r => r.id)
        batchApproveExtensionRequests({
          requestIds,
          approved,
          approvedDeadline: null,
          approveComment: '批量审批'
        }).then(() => {
          this.$message.success('批量审批成功')
          this.selectedRequests = []
          this.loadExtensionRequests()
        })
      })
    },
    handleSaveAssignment() {
      this.$refs.assignmentForm.validate(valid => {
        if (valid) {
          this.updating = true
          if (this.editingAssignmentId) {
            // 编辑模式：更新现有作业
            updateAssignmentById(this.editingAssignmentId, this.assignmentForm).then(() => {
              this.$message.success('作业更新成功！')
              this.editingAssignmentId = null
              this.handleResetForm()
              this.activeMenu = 'manage'
              this.loadAllAssignments()
            }).finally(() => {
              this.updating = false
            })
          } else {
            // 创建模式：创建新作业
            createAssignment(this.assignmentForm).then(() => {
              this.$message.success('作业创建成功！')
              this.handleResetForm()
              this.activeMenu = 'manage'
              this.loadAllAssignments()
            }).finally(() => {
              this.updating = false
            })
          }
        }
      })
    },
    handleResetForm() {
      this.assignmentForm = {
        title: '',
        description: '',
        allowedTypes: 'pdf,doc,docx,zip',
        maxFileSizeMb: 20,
        maxSubmitTimes: 3,
        startTime: '',
        deadline: ''
      }
      if (this.$refs.assignmentForm) {
        this.$refs.assignmentForm.clearValidate()
      }
    },
    handleEditAssignment(assignment) {
      this.editingAssignmentId = assignment.id
      this.assignmentForm = {
        title: assignment.title,
        description: assignment.description,
        allowedTypes: assignment.allowedTypes,
        maxFileSizeMb: assignment.maxFileSizeMb,
        maxSubmitTimes: assignment.maxSubmitTimes,
        startTime: assignment.startTime,
        deadline: assignment.deadline
      }
      this.activeMenu = 'publish'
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
    getAssignmentStatusText(assignment) {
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
    getCountdown(assignment) {
      if (!assignment.deadline) return null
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
    startCountdownTimer() {
      this.countdownTimer = setInterval(() => {
        // 触发组件更新
      }, 60000)
    },
    handleCancelEdit() {
      this.editingAssignmentId = null
      this.handleResetForm()
    },
    handleViewStatus(assignmentId) {
      this.currentAssignmentId = assignmentId
      this.loadClassStatus()
    },
    loadClassStatus() {
      getClassStatus().then(res => {
        this.submittedList = res.data.submitted
        this.notSubmittedList = res.data.notSubmitted
        this.submittedCount = this.submittedList.length
        this.notSubmittedCount = this.notSubmittedList.length
        this.statusDialogVisible = true
        this.statusTab = 'submitted'
      })
    },
    viewStudentHistory(student) {
      this.selectedStudent = student
      getStudentHistory(student.studentId).then(res => {
        this.studentHistory = res.data
        this.historyDialogVisible = true
      })
    },
    downloadStudentFile(student) {
      downloadStudentLatest(student.studentId).then(response => {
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
    previewSubmissionFromList(submission) {
      this.previewSubmissionId = submission.id
      this.previewVisible = true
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
    // 班级管理相关方法
    getTreeIconClass(type) {
      return {
        'icon-department': type === 'department',
        'icon-major': type === 'major',
        'icon-grade': type === 'grade',
        'icon-class': type === 'class'
      }
    },
    loadClassTree() {
      getClassTree().then(res => {
        this.classTreeData = res.data.data
      })
    },
    loadAllClasses() {
      getClassList().then(res => {
        this.allClasses = res.data.data
      })
    },
    handleClassNodeClick(data) {
      if (data.type === 'class') {
        this.selectedClassId = data.id
        this.selectedClassName = data.label
        this.loadClassDetail(data.id)
      }
    },
    loadClassDetail(classId) {
      getClassDetail(classId).then(res => {
        this.classDetail = res.data.data
      })
    },
    showCompareDialog() {
      this.compareDialogVisible = true
      this.selectedCompareClasses = []
      this.compareData = []
    },
    showTransferDialog() {
      const selection = this.$refs.classStudentTable?.getSelection()
      if (!selection || selection.length === 0) {
        this.$message.warning('请先选择要调班的学生')
        return
      }
      this.selectedTransferStudents = selection.map(s => s.id)
      this.transferDialogVisible = true
    },
    loadCompareData() {
      if (this.selectedCompareClasses.length < 2) {
        this.$message.warning('请至少选择2个班级进行对比')
        return
      }
      getMultipleClassStatistics(this.selectedCompareClasses).then(res => {
        this.compareData = res.data.data
      })
    },
    confirmTransfer() {
      if (!this.targetClassId) {
        this.$message.warning('请选择目标班级')
        return
      }
      transferStudents(this.selectedTransferStudents, this.targetClassId).then(() => {
        this.$message.success('调班成功')
        this.transferDialogVisible = false
        this.targetClassId = null
        this.loadClassDetail(this.selectedClassId)
      })
    },
    // 评分相关方法
    handleGradeAssignment(assignmentId) {
      this.gradeAssignmentId = assignmentId
      this.loadGradeSubmissions(assignmentId)
      this.loadGradeDimensions(assignmentId)
      this.loadCommentTemplates(assignmentId)
      this.gradeDialogVisible = true
    },
    handleViewStatistics(assignmentId) {
      this.gradeAssignmentId = assignmentId
      this.loadGradeStatistics(assignmentId)
      this.statisticsDialogVisible = true
    },
    loadGradeSubmissions(assignmentId) {
      getSubmissionsWithGradeStatus(assignmentId).then(res => {
        this.gradeSubmissions = res.data
        this.currentGradeIndex = 0
      })
    },
    loadGradeDimensions(assignmentId) {
      getGradeDimensions(assignmentId).then(res => {
        this.gradeDimensions = res.data
        this.dimensionGrades = {}
        res.data.forEach(dim => {
          this.dimensionGrades[dim.id] = dim.maxScore
        })
      })
    },
    loadCommentTemplates(assignmentId) {
      getCommentTemplates(assignmentId, null).then(res => {
        this.commentTemplates = res.data
      })
    },
    loadGradeStatistics(assignmentId) {
      getGradeStatistics(assignmentId).then(res => {
        this.gradeStatistics = res.data
      })
    },
    handlePrevSubmission() {
      if (this.currentGradeIndex > 0) {
        this.currentGradeIndex--
        this.loadCurrentGradeDetail()
      }
    },
    handleNextSubmission() {
      if (this.currentGradeIndex < this.gradeSubmissions.length - 1) {
        this.currentGradeIndex++
        this.loadCurrentGradeDetail()
      }
    },
    loadCurrentGradeDetail() {
    },
    downloadGradeFile() {
      if (this.currentGradeSubmission) {
        downloadStudentLatest(this.currentGradeSubmission.studentId).then(response => {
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
        })
      }
    },
    previewSubmissionFile() {
      if (this.currentGradeSubmission) {
        this.previewSubmissionId = this.currentGradeSubmission.id
        this.previewVisible = true
      }
    },
    applyCommentTemplate(content) {
      this.gradeForm.overallComment = content
      this.selectedTemplate = ''
    },
    addCommentTemplate() {
      if (!this.newTemplate.title || !this.newTemplate.content) {
        this.$message.warning('请填写模板标题和内容')
        return
      }
      createCommentTemplate({
        ...this.newTemplate,
        assignmentId: this.gradeAssignmentId
      }).then(() => {
        this.$message.success('模板添加成功')
        this.newTemplate = { title: '', content: '' }
        this.loadCommentTemplates(this.gradeAssignmentId)
      })
    },
    deleteTemplate(templateId) {
      this.$confirm('确定删除该模板吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteCommentTemplate(templateId).then(() => {
          this.$message.success('删除成功')
          this.loadCommentTemplates(this.gradeAssignmentId)
        })
      })
    },
    resetGradeForm() {
      this.gradeForm = {
        gradeType: 'PERCENTAGE',
        overallScore: 80,
        gradeLevel: '',
        overallComment: ''
      }
      this.gradeDimensions.forEach(dim => {
        this.dimensionGrades[dim.id] = dim.maxScore
      })
    },
    submitGrade() {
      if (!this.currentGradeSubmission) {
        this.$message.warning('没有待评分的作业')
        return
      }
      this.gradeSubmitting = true
      const dimensionGrades = this.gradeDimensions.map(dim => ({
        dimensionId: dim.id,
        score: this.dimensionGrades[dim.id],
        comment: ''
      }))
      gradeSubmission({
        submissionId: this.currentGradeSubmission.submissionId,
        assignmentId: this.gradeAssignmentId,
        studentId: this.currentGradeSubmission.studentId,
        gradeType: this.gradeForm.gradeType,
        overallScore: this.gradeForm.gradeType === 'PERCENTAGE' ? this.gradeForm.overallScore : null,
        overallComment: this.gradeForm.overallComment,
        dimensionGrades
      }).then(() => {
        this.$message.success('评分提交成功')
        this.gradeSubmitting = false
        this.gradeSubmissions[this.currentGradeIndex].isGraded = true
        this.gradeSubmissions[this.currentGradeIndex].currentScore = this.gradeForm.overallScore
      }).catch(() => {
        this.gradeSubmitting = false
      })
    },
    exportGradeExcel() {
      exportGrades(this.gradeAssignmentId).then(response => {
        const blob = new Blob([response.data], { type: 'text/csv;charset=utf-8;' })
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = `成绩单_${this.gradeStatistics.assignmentTitle}.csv`
        link.click()
        window.URL.revokeObjectURL(url)
        this.$message.success('导出成功')
      })
    },
    // 查重相关方法
    handlePlagiarismCheck(assignmentId) {
      this.plagiarismAssignmentId = assignmentId
      this.plagiarismDialogVisible = true
      this.plagiarismCheckResult = null
      this.loadPlagiarismHistory(assignmentId)
    },
    loadPlagiarismHistory(assignmentId) {
      getCheckHistory(assignmentId).then(res => {
        this.plagiarismHistory = res.data
      }).catch(() => {
        this.plagiarismHistory = []
      })
    },
    startPlagiarismCheck() {
      if (!this.plagiarismAssignmentId) return

      this.plagiarismLoading = true
      startPlagiarismCheck({
        assignmentId: this.plagiarismAssignmentId,
        similarityThreshold: this.similarityThreshold,
        checkType: 'SAME_CLASS'
      }).then(res => {
        this.currentCheckId = res.data.checkId
        this.$message.success('查重任务已启动，请稍候...')
        this.startPlagiarismPolling()
      }).catch(() => {
        this.plagiarismLoading = false
        this.$message.error('启动查重失败')
      })
    },
    startPlagiarismPolling() {
      if (this.plagiarismPollingTimer) {
        clearInterval(this.plagiarismPollingTimer)
      }
      this.plagiarismPollingTimer = setInterval(() => {
        this.pollPlagiarismResult()
      }, 3000)
    },
    pollPlagiarismResult() {
      if (!this.currentCheckId) {
        this.stopPlagiarismPolling()
        return
      }
      getCheckResult(this.currentCheckId).then(res => {
        this.plagiarismCheckResult = res.data
        if (res.data.status === 'COMPLETED' || res.data.status === 'FAILED') {
          this.stopPlagiarismPolling()
          this.plagiarismLoading = false
          if (res.data.status === 'COMPLETED') {
            this.$message.success('查重完成！')
            this.loadPlagiarismHistory(this.plagiarismAssignmentId)
          } else {
            this.$message.error('查重失败：' + (res.data.errorMessage || '未知错误'))
          }
        }
      }).catch(() => {
        this.stopPlagiarismPolling()
        this.plagiarismLoading = false
      })
    },
    stopPlagiarismPolling() {
      if (this.plagiarismPollingTimer) {
        clearInterval(this.plagiarismPollingTimer)
        this.plagiarismPollingTimer = null
      }
    },
    viewPlagiarismReport(result) {
      this.$router.push({
        path: '/plagiarism-report',
        query: { resultId: result.id }
      })
    },
    getRiskTagType(riskLevel) {
      const typeMap = {
        'HIGH': 'danger',
        'MEDIUM': 'warning',
        'LOW': 'info',
        'NONE': 'success'
      }
      return typeMap[riskLevel] || 'info'
    },
    getRiskLabel(riskLevel) {
      const labelMap = {
        'HIGH': '高风险',
        'MEDIUM': '中风险',
        'LOW': '低风险',
        'NONE': '正常'
      }
      return labelMap[riskLevel] || '未知'
    },
    formatCheckStatus(status) {
      const statusMap = {
        'PENDING': '待处理',
        'PROCESSING': '处理中',
        'COMPLETED': '已完成',
        'FAILED': '失败'
      }
      return statusMap[status] || status
    },
    getProgressColor(similarity) {
      if (similarity >= 0.8) return '#f56c6c'
      if (similarity >= 0.6) return '#e6a23c'
      if (similarity >= 0.4) return '#409eff'
      return '#67c23a'
    },
    closePlagiarismDialog() {
      this.stopPlagiarismPolling()
      this.plagiarismDialogVisible = false
      this.plagiarismCheckResult = null
      this.currentCheckId = null
    }
  }
}
</script>

<style scoped>
.admin-container {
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
  z-index: 100;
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

.main-container {
  height: calc(100vh - 60px);
}

/* 左侧菜单 */
.sidebar {
  background: rgba(255, 255, 255, 0.98);
  box-shadow: 2px 0 12px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  overflow-y: auto;
}

.sidebar-menu {
  border: none;
  padding: 20px 10px;
}

.el-menu-item {
  border-radius: 8px;
  margin-bottom: 8px;
  transition: all 0.3s ease;
}

.el-menu-item:hover {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
}

.el-menu-item.is-active {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.15) 0%, rgba(118, 75, 162, 0.15) 100%);
  font-weight: 600;
}

.el-menu-item i {
  font-size: 18px;
  margin-right: 8px;
}

/* 主内容区域 */
.content-area {
  background: transparent;
  padding: 20px;
  overflow-y: auto;
}

.content-wrapper {
  max-width: 1400px;
  margin: 0 auto;
}

/* 卡片样式 */
.publish-card,
.manage-card {
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(10px);
}

.el-card__header span {
  margin-left: 8px;
  font-weight: 600;
}

/* 表单提示 */
.form-tip {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-top: 5px;
  font-size: 12px;
  color: #909399;
}

.form-tip i {
  color: #667eea;
}

/* 作业信息 */
.assignment-info {
  padding: 10px 0;
}

/* 统计卡片 */
.stats-row {
  margin-top: 30px;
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

/* 操作按钮 */
.action-buttons {
  margin-top: 30px;
  text-align: center;
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 12px;
}

.action-buttons .el-button {
  margin: 0 10px;
}

/* 学生信息 */
.student-info {
  padding: 10px 0;
}

/* 对话框内的标签页 */
.el-tabs--border-card {
  border-radius: 8px;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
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

  .sidebar {
    width: 180px !important;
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

  .content-area {
    padding: 10px;
  }

  .action-buttons .el-button {
    margin: 5px;
  }
}

/* 班级管理样式 */
.tree-card,
.class-detail-card,
.empty-class-card {
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(10px);
  height: calc(100vh - 120px);
  overflow-y: auto;
}

.custom-tree-node {
  flex: 1;
  display: flex;
  align-items: center;
  font-size: 14px;
}

.node-label {
  margin-left: 8px;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-item {
  text-align: center;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.stat-item .stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-item .stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #667eea;
}

.chart-container {
  margin-top: 20px;
}

.chart-title {
  text-align: center;
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 20px;
}

/* 评分面板样式 */
.grade-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 20px;
}

.student-info {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 500;
}

.file-preview-card,
.grade-form-card {
  background: white;
  height: 100%;
}

.file-info {
  padding: 20px;
}

.file-info p {
  margin-bottom: 15px;
  font-size: 14px;
}

.file-info strong {
  color: #303133;
}

.dimension-grade {
  margin-bottom: 10px;
}

.grade-actions {
  text-align: center;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

/* 统计图表样式 */
.distribution-chart,
.radar-chart {
  padding: 20px;
}

.chart-item,
.radar-item {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.chart-label,
.radar-label {
  width: 80px;
  font-size: 14px;
  color: #606266;
}

.chart-bar-wrapper,
.radar-bar-wrapper {
  flex: 1;
  height: 24px;
  background: #f0f2f5;
  border-radius: 4px;
  overflow: hidden;
  margin: 0 15px;
}

.chart-bar,
.radar-bar {
  height: 100%;
  background: linear-gradient(90deg, #667eea, #764ba2);
  border-radius: 4px;
  transition: width 0.3s ease;
}

.chart-value,
.radar-value {
  width: 60px;
  text-align: right;
  font-weight: 500;
  color: #303133;
}

.stats-cards .stat-card {
  flex-direction: column;
  text-align: center;
  padding: 20px;
}

.stats-cards .stat-value {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 8px;
}

.stats-cards .stat-label {
  font-size: 14px;
  color: #909399;
}

.stats-cards .stat-card-primary .stat-value {
  color: #667eea;
}

.stats-cards .stat-card-success .stat-value {
  color: #67c23a;
}

.stats-cards .stat-card-warning .stat-value {
  color: #e6a23c;
}

.stats-cards .stat-card-info .stat-value {
  color: #909399;
}

.bar-chart {
  padding: 20px;
}

.bar-item {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.bar-label {
  width: 180px;
  text-align: right;
  padding-right: 15px;
  font-size: 14px;
}

.bar-wrapper {
  flex: 1;
  height: 30px;
  background: #f0f2f5;
  border-radius: 4px;
  overflow: hidden;
}

.bar {
  height: 100%;
  background: linear-gradient(90deg, #667eea, #764ba2);
  border-radius: 4px;
  transition: width 0.3s ease;
}

.bar-value {
  width: 80px;
  text-align: left;
  padding-left: 15px;
  font-weight: bold;
  color: #667eea;
}

.transfer-container {
  padding: 20px;
}

.icon-department::before {
  content: "🏫";
}

.icon-major::before {
  content: "📚";
}

.icon-grade::before {
  content: "🎓";
}

.icon-class::before {
  content: "👥";
}
</style>
