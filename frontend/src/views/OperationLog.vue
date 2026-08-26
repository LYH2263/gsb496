<template>
  <div class="operation-log-container">
    <div class="page-header">
      <h2 class="page-title">
        <el-button type="text" size="small" @click="goBack" style="margin-right: 10px">
          <i class="el-icon-back"></i>
        </el-button>
        <i class="el-icon-document"></i>
        操作日志审计
      </h2>
      <el-button type="primary" icon="el-icon-download" @click="handleExport">导出日志</el-button>
    </div>

    <el-card class="statistics-card" shadow="hover">
      <div slot="header" class="card-header">
        <span>数据统计</span>
      </div>
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-value">{{ statistics.totalCount || 0 }}</div>
            <div class="stat-label">总操作数</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item stat-abnormal">
            <div class="stat-value">{{ statistics.abnormalCount || 0 }}</div>
            <div class="stat-label">待处理异常</div>
          </div>
        </el-col>
        <el-col :span="12">
          <div ref="typeChart" class="chart-container pie-chart"></div>
        </el-col>
      </el-row>
      <el-row style="margin-top: 20px;">
        <el-col :span="24">
          <div ref="trendChart" class="chart-container line-chart"></div>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="filter-card" shadow="hover">
      <div slot="header" class="card-header">
        <span>筛选条件</span>
      </div>
      <el-form :model="filters" :inline="true" size="small">
        <el-form-item label="操作类型">
          <el-select v-model="filters.operationType" placeholder="请选择" clearable style="width: 150px">
            <el-option label="登录" value="LOGIN"></el-option>
            <el-option label="创建" value="CREATE"></el-option>
            <el-option label="更新" value="UPDATE"></el-option>
            <el-option label="删除" value="DELETE"></el-option>
            <el-option label="提交" value="SUBMIT"></el-option>
            <el-option label="评分" value="GRADE"></el-option>
            <el-option label="下载" value="DOWNLOAD"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="操作模块">
          <el-select v-model="filters.operationModule" placeholder="请选择" clearable style="width: 150px">
            <el-option label="用户" value="USER"></el-option>
            <el-option label="作业" value="ASSIGNMENT"></el-option>
            <el-option label="提交" value="SUBMISSION"></el-option>
            <el-option label="评分" value="GRADE"></el-option>
            <el-option label="通知" value="NOTIFICATION"></el-option>
            <el-option label="抄袭检测" value="PLAGIARISM"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="异常操作">
          <el-select v-model="filters.isAbnormal" placeholder="请选择" clearable style="width: 120px">
            <el-option label="是" :value="true"></el-option>
            <el-option label="否" :value="false"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            @change="handleDateRangeChange"
            style="width: 350px">
          </el-date-picker>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="log-list-card" shadow="hover">
      <div slot="header" class="card-header">
        <span>日志列表</span>
        <span style="margin-left: 10px; color: #909399;">共 {{ total }} 条记录</span>
      </div>
      <el-table :data="logList" border stripe style="width: 100%" @row-click="handleRowClick">
        <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
        <el-table-column prop="operationType" label="操作类型" width="100" align="center">
          <template slot-scope="scope">
            <el-tag :type="getOperationTypeTag(scope.row.operationType)" size="mini">{{ scope.row.operationType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operationModule" label="操作模块" width="120" align="center"></el-table-column>
        <el-table-column prop="operationDesc" label="操作描述" min-width="150" show-overflow-tooltip></el-table-column>
        <el-table-column prop="userName" label="操作人" width="100" align="center"></el-table-column>
        <el-table-column prop="ipAddress" label="IP地址" width="130" align="center"></el-table-column>
        <el-table-column prop="createTime" label="操作时间" width="180" align="center"></el-table-column>
        <el-table-column prop="isAbnormal" label="异常" width="80" align="center">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.isAbnormal" type="danger" size="mini">异常</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="isProcessed" label="处理状态" width="90" align="center">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.isProcessed" type="success" size="mini">已处理</el-tag>
            <el-tag v-else-if="scope.row.isAbnormal" type="warning" size="mini">待处理</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="small" icon="el-icon-view" @click.stop="handleViewDetail(scope.row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="filters.page + 1"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="filters.size"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; text-align: right;">
      </el-pagination>
    </el-card>

    <el-drawer
      title="日志详情"
      :visible.sync="drawerVisible"
      size="50%"
      :before-close="handleCloseDrawer">
      <div v-if="currentLog" class="log-detail">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="日志ID">{{ currentLog.id }}</el-descriptions-item>
          <el-descriptions-item label="操作类型">
            <el-tag :type="getOperationTypeTag(currentLog.operationType)" size="small">{{ currentLog.operationType }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="操作模块">{{ currentLog.operationModule }}</el-descriptions-item>
          <el-descriptions-item label="操作描述">{{ currentLog.operationDesc }}</el-descriptions-item>
          <el-descriptions-item label="操作人ID">{{ currentLog.userId }}</el-descriptions-item>
          <el-descriptions-item label="操作人">{{ currentLog.userName || currentLog.username }}</el-descriptions-item>
          <el-descriptions-item label="目标ID">{{ currentLog.targetId || '-' }}</el-descriptions-item>
          <el-descriptions-item label="目标类型">{{ currentLog.targetType || '-' }}</el-descriptions-item>
          <el-descriptions-item label="IP地址">{{ currentLog.ipAddress || '-' }}</el-descriptions-item>
          <el-descriptions-item label="请求方法">{{ currentLog.requestMethod || '-' }}</el-descriptions-item>
          <el-descriptions-item label="请求URL" :span="2">{{ currentLog.requestUrl || '-' }}</el-descriptions-item>
          <el-descriptions-item label="执行耗时">{{ currentLog.executionTime ? currentLog.executionTime + 'ms' : '-' }}</el-descriptions-item>
          <el-descriptions-item label="操作时间">{{ currentLog.createTime }}</el-descriptions-item>
          <el-descriptions-item label="是否成功">
            <el-tag :type="currentLog.isSuccess ? 'success' : 'danger'" size="small">
              {{ currentLog.isSuccess ? '成功' : '失败' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="是否异常">
            <el-tag :type="currentLog.isAbnormal ? 'danger' : 'info'" size="small">
              {{ currentLog.isAbnormal ? (currentLog.abnormalType || '是') : '否' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="是否已处理" v-if="currentLog.isAbnormal">
            <el-tag :type="currentLog.isProcessed ? 'success' : 'warning'" size="small">
              {{ currentLog.isProcessed ? '已处理' : '待处理' }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <div v-if="currentLog.beforeData || currentLog.afterData" class="data-compare-section">
          <h4 class="section-title">数据变更对比</h4>
          <el-row :gutter="20">
            <el-col :span="12" v-if="currentLog.beforeData">
              <div class="compare-box">
                <div class="compare-label">操作前</div>
                <pre class="json-display">{{ formatJson(currentLog.beforeData) }}</pre>
              </div>
            </el-col>
            <el-col :span="12" v-if="currentLog.afterData">
              <div class="compare-box">
                <div class="compare-label">操作后</div>
                <pre class="json-display">{{ formatJson(currentLog.afterData) }}</pre>
              </div>
            </el-col>
          </el-row>
        </div>

        <div v-if="currentLog.errorMessage" class="error-section">
          <h4 class="section-title">错误信息</h4>
          <div class="error-message">{{ currentLog.errorMessage }}</div>
        </div>

        <div v-if="currentLog.isAbnormal && !currentLog.isProcessed" class="process-section">
          <h4 class="section-title">处理异常</h4>
          <el-form :model="processForm" label-width="80px" size="small">
            <el-form-item label="处理备注">
              <el-input v-model="processForm.processNote" type="textarea" :rows="3" placeholder="请输入处理备注"></el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleProcessAbnormal">确认处理</el-button>
            </el-form-item>
          </el-form>
        </div>

        <div v-if="currentLog.isProcessed" class="processed-info">
          <h4 class="section-title">处理信息</h4>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="处理人ID">{{ currentLog.processedBy || '-' }}</el-descriptions-item>
            <el-descriptions-item label="处理时间">{{ currentLog.processedTime || '-' }}</el-descriptions-item>
            <el-descriptions-item label="处理备注" :span="2">{{ currentLog.processNote || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import {
  getOperationLogs,
  getLogDetail,
  getOperationStatistics,
  processAbnormalLog,
  exportOperationLogs
} from '@/api/operationLog'

export default {
  name: 'OperationLog',
  data() {
    return {
      filters: {
        userId: null,
        operationType: null,
        operationModule: null,
        isAbnormal: null,
        startTime: null,
        endTime: null,
        page: 0,
        size: 20
      },
      dateRange: [],
      logList: [],
      total: 0,
      statistics: {},
      drawerVisible: false,
      currentLog: null,
      processForm: {
        processNote: ''
      },
      typeChart: null,
      trendChart: null
    }
  },
  mounted() {
    this.initDateRange()
    this.loadData()
    this.loadStatistics()
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    this.disposeCharts()
  },
  methods: {
    initDateRange() {
      const end = new Date()
      const start = new Date()
      start.setDate(start.getDate() - 7)
      this.dateRange = [start, end]
      this.filters.startTime = start.toISOString()
      this.filters.endTime = end.toISOString()
    },
    handleDateRangeChange(val) {
      if (val && val.length === 2) {
        this.filters.startTime = val[0].toISOString()
        this.filters.endTime = val[1].toISOString()
      } else {
        this.filters.startTime = null
        this.filters.endTime = null
      }
    },
    async loadData() {
      try {
        const res = await getOperationLogs(this.filters)
        this.logList = res.data.content || []
        this.total = res.data.totalElements || 0
      } catch (error) {
        this.$message.error('加载日志列表失败')
      }
    },
    async loadStatistics() {
      try {
        const res = await getOperationStatistics({
          startTime: this.filters.startTime,
          endTime: this.filters.endTime
        })
        this.statistics = res.data || {}
        this.$nextTick(() => {
          this.renderTypeChart()
          this.renderTrendChart()
        })
      } catch (error) {
        console.error('加载统计数据失败', error)
      }
    },
    renderTypeChart() {
      if (!this.$refs.typeChart) return
      if (this.typeChart) this.typeChart.dispose()
      
      this.typeChart = echarts.init(this.$refs.typeChart)
      
      const typeData = this.statistics.operationTypeDistribution || []
      const colors = ['#667eea', '#764ba2', '#f093fb', '#f5576c', '#4facfe', '#00f2fe', '#43e97b']
      
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          right: 10,
          top: 'center'
        },
        series: [
          {
            name: '操作类型分布',
            type: 'pie',
            radius: ['40%', '70%'],
            center: ['40%', '50%'],
            data: typeData.map((item, index) => ({
              value: item.count,
              name: item.type,
              itemStyle: { color: colors[index % colors.length] }
            })),
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      }
      
      this.typeChart.setOption(option)
    },
    renderTrendChart() {
      if (!this.$refs.trendChart) return
      if (this.trendChart) this.trendChart.dispose()
      
      this.trendChart = echarts.init(this.$refs.trendChart)
      
      const trendData = this.statistics.dailyTrend || []
      
      const option = {
        tooltip: {
          trigger: 'axis'
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: trendData.map(item => item.date)
        },
        yAxis: {
          type: 'value',
          name: '操作次数'
        },
        series: [
          {
            name: '操作次数',
            type: 'line',
            smooth: true,
            data: trendData.map(item => item.count),
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(102, 127, 234, 0.3)' },
                { offset: 1, color: 'rgba(102, 127, 234, 0.05)' }
              ])
            },
            lineStyle: {
              color: '#667eea',
              width: 3
            },
            itemStyle: {
              color: '#667eea'
            }
          }
        ]
      }
      
      this.trendChart.setOption(option)
    },
    handleSearch() {
      this.filters.page = 0
      this.loadData()
      this.loadStatistics()
    },
    handleReset() {
      this.filters = {
        userId: null,
        operationType: null,
        operationModule: null,
        isAbnormal: null,
        startTime: null,
        endTime: null,
        page: 0,
        size: 20
      }
      this.dateRange = []
      this.loadData()
      this.loadStatistics()
    },
    handleSizeChange(val) {
      this.filters.size = val
      this.loadData()
    },
    handleCurrentChange(val) {
      this.filters.page = val - 1
      this.loadData()
    },
    handleRowClick(row) {
      this.handleViewDetail(row)
    },
    async handleViewDetail(row) {
      try {
        const res = await getLogDetail(row.id)
        this.currentLog = res.data
        this.processForm.processNote = ''
        this.drawerVisible = true
      } catch (error) {
        this.$message.error('加载日志详情失败')
      }
    },
    handleCloseDrawer() {
      this.drawerVisible = false
      this.currentLog = null
    },
    async handleProcessAbnormal() {
      if (!this.processForm.processNote.trim()) {
        this.$message.warning('请输入处理备注')
        return
      }
      try {
        await processAbnormalLog({
          logId: this.currentLog.id,
          processNote: this.processForm.processNote
        })
        this.$message.success('处理成功')
        this.handleCloseDrawer()
        this.loadData()
        this.loadStatistics()
      } catch (error) {
        this.$message.error('处理失败')
      }
    },
    async handleExport() {
      try {
        const res = await exportOperationLogs({
          startTime: this.filters.startTime,
          endTime: this.filters.endTime
        })
        const blob = new Blob([res], { type: 'text/csv;charset=utf-8;' })
        const link = document.createElement('a')
        const url = URL.createObjectURL(blob)
        link.setAttribute('href', url)
        link.setAttribute('download', `operation_logs_${new Date().getTime()}.csv`)
        link.style.visibility = 'hidden'
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        this.$message.success('导出成功')
      } catch (error) {
        this.$message.error('导出失败')
      }
    },
    getOperationTypeTag(type) {
      const map = {
        'LOGIN': 'success',
        'CREATE': 'primary',
        'UPDATE': 'warning',
        'DELETE': 'danger',
        'SUBMIT': 'info',
        'GRADE': '',
        'DOWNLOAD': ''
      }
      return map[type] || ''
    },
    formatJson(jsonStr) {
      try {
        return JSON.stringify(JSON.parse(jsonStr), null, 2)
      } catch (e) {
        return jsonStr
      }
    },
    handleResize() {
      if (this.typeChart) this.typeChart.resize()
      if (this.trendChart) this.trendChart.resize()
    },
    disposeCharts() {
      if (this.typeChart) {
        this.typeChart.dispose()
        this.typeChart = null
      }
      if (this.trendChart) {
        this.trendChart.dispose()
        this.trendChart = null
      }
    },
    goBack() {
      this.$router.push('/admin')
    }
  }
}
</script>

<style scoped>
.operation-log-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  margin: 0;
  font-size: 24px;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 10px;
}

.card-header {
  font-weight: bold;
  font-size: 16px;
}

.statistics-card {
  margin-bottom: 20px;
}

.stat-item {
  text-align: center;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.stat-abnormal {
  background: #fef0f0;
}

.stat-value {
  font-size: 36px;
  font-weight: bold;
  color: #667eea;
  margin-bottom: 8px;
}

.stat-abnormal .stat-value {
  color: #f56c6c;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.chart-container {
  height: 300px;
  width: 100%;
}

.pie-chart {
  height: 200px;
}

.line-chart {
  height: 250px;
}

.filter-card {
  margin-bottom: 20px;
}

.log-list-card {
  margin-bottom: 20px;
}

.log-detail {
  padding: 10px 0;
}

.section-title {
  font-size: 16px;
  font-weight: bold;
  margin: 20px 0 15px 0;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
}

.data-compare-section,
.error-section,
.process-section,
.processed-info {
  margin-top: 20px;
}

.compare-box {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 15px;
}

.compare-label {
  font-weight: bold;
  margin-bottom: 10px;
  color: #606266;
}

.json-display {
  background: #fff;
  padding: 10px;
  border-radius: 4px;
  max-height: 300px;
  overflow-y: auto;
  font-size: 12px;
  line-height: 1.5;
  white-space: pre-wrap;
  word-wrap: break-word;
}

.error-message {
  background: #fef0f0;
  color: #f56c6c;
  padding: 15px;
  border-radius: 8px;
  border-left: 4px solid #f56c6c;
}
</style>
