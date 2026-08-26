<template>
  <div class="dashboard-container">
    <div class="dashboard-header">
      <h2 class="dashboard-title">
        <i class="el-icon-data-line"></i>
        数据大屏
      </h2>
      <div class="header-actions">
        <el-button type="text" size="small" @click="goBack" style="color: white; margin-right: 10px;">
          <i class="el-icon-back"></i> 返回
        </el-button>
        <el-select v-model="timeRange" size="small" @change="handleTimeRangeChange" style="width: 150px; margin-right: 10px;">
          <el-option label="本周" value="week"></el-option>
          <el-option label="本月" value="month"></el-option>
          <el-option label="本学期" value="semester"></el-option>
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="datetimerange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          size="small"
          @change="loadDashboardData"
          style="width: 350px; margin-right: 10px;">
        </el-date-picker>
        <el-button type="primary" size="small" icon="el-icon-refresh" @click="loadDashboardData">刷新</el-button>
        <el-button type="success" size="small" icon="el-icon-download" @click="exportData">导出数据</el-button>
        <el-button type="warning" size="small" icon="el-icon-full-screen" @click="toggleFullscreen">全屏</el-button>
      </div>
    </div>

    <div class="dashboard-content">
      <el-row :gutter="20" class="overview-row">
        <el-col :span="6">
          <div class="stat-card stat-card-primary">
            <div class="stat-icon">
              <i class="el-icon-user"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ overview.totalStudents || 0 }}</div>
              <div class="stat-label">总学生数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card-success">
            <div class="stat-icon">
              <i class="el-icon-document"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ overview.totalAssignments || 0 }}</div>
              <div class="stat-label">总作业数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card-warning">
            <div class="stat-icon">
              <i class="el-icon-upload2"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ overview.totalSubmissions || 0 }}</div>
              <div class="stat-label">提交数量</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card-info">
            <div class="stat-icon">
              <i class="el-icon-data-line"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ overview.averageSubmissionRate || 0 }}%</div>
              <div class="stat-label">平均提交率</div>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="16">
          <el-card class="chart-card" shadow="hover">
            <div slot="header" class="card-header">
              <span>提交趋势分析</span>
              <el-radio-group v-model="trendGranularity" size="small" @change="loadTrendData">
                <el-radio-button label="day">按日</el-radio-button>
                <el-radio-button label="week">按周</el-radio-button>
                <el-radio-button label="month">按月</el-radio-button>
              </el-radio-group>
            </div>
            <div ref="trendChart" class="chart-container"></div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="chart-card" shadow="hover">
            <div slot="header" class="card-header">
              <span>快速统计</span>
            </div>
            <div class="quick-stats">
              <div class="quick-stat-item">
                <div class="quick-stat-label">已批改作业</div>
                <div class="quick-stat-value">{{ overview.gradedCount || 0 }}</div>
              </div>
              <div class="quick-stat-item">
                <div class="quick-stat-label">平均分</div>
                <div class="quick-stat-value">{{ overview.averageScore || 0 }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="12">
          <el-card class="chart-card" shadow="hover">
            <div slot="header" class="card-header">
              <span>班级排名</span>
              <el-radio-group v-model="rankingSortBy" size="small" @change="loadRankingData">
                <el-radio-button label="submissionRate">按提交率</el-radio-button>
                <el-radio-button label="averageScore">按平均分</el-radio-button>
              </el-radio-group>
            </div>
            <div ref="rankingChart" class="chart-container"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card class="chart-card" shadow="hover">
            <div slot="header" class="card-header">
              <span>班级详情</span>
            </div>
            <el-table :data="classRankings" border size="small" max-height="300" @row-click="handleClassClick">
              <el-table-column prop="rank" label="排名" width="80" align="center">
                <template slot-scope="scope">
                  <el-tag :type="scope.row.rank <= 3 ? 'danger' : 'info'" size="mini">第{{ scope.row.rank }}名</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="className" label="班级"></el-table-column>
              <el-table-column prop="studentCount" label="学生数" width="100" align="center"></el-table-column>
              <el-table-column prop="submissionRate" label="提交率(%)" width="120" align="center">
                <template slot-scope="scope">
                  <el-progress :percentage="scope.row.submissionRate" :stroke-width="8" :show-text="false"></el-progress>
                  <span style="margin-left: 5px;">{{ scope.row.submissionRate }}%</span>
                </template>
              </el-table-column>
              <el-table-column prop="averageScore" label="平均分" width="100" align="center"></el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="24">
          <el-card class="chart-card" shadow="hover">
            <div slot="header" class="card-header">
              <span>学生表现概览</span>
              <el-input
                v-model="studentSearch"
                placeholder="搜索学生"
                size="small"
                prefix-icon="el-icon-search"
                style="width: 200px; margin-left: 10px;">
              </el-input>
            </div>
            <el-table :data="filteredStudents" border size="small" max-height="350" @row-click="handleStudentClick" style="cursor: pointer;">
              <el-table-column prop="username" label="学号" width="150"></el-table-column>
              <el-table-column prop="name" label="姓名" width="120"></el-table-column>
              <el-table-column prop="className" label="班级" width="150"></el-table-column>
              <el-table-column prop="submissionRate" label="提交率(%)" width="150" align="center">
                <template slot-scope="scope">
                  <el-progress :percentage="scope.row.submissionRate" :stroke-width="10" :color="getProgressColor(scope.row.submissionRate)"></el-progress>
                </template>
              </el-table-column>
              <el-table-column prop="averageScore" label="平均分" width="120" align="center">
                <template slot-scope="scope">
                  <el-tag :type="getScoreTagType(scope.row.averageScore)" size="small">{{ scope.row.averageScore }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100" align="center">
                <template slot-scope="scope">
                  <el-button type="primary" size="mini" icon="el-icon-view" @click.stop="handleStudentClick(scope.row)">查看</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="12">
          <el-card class="chart-card" shadow="hover">
            <div slot="header" class="card-header">
              <span>作业分析 - 提交时间分布</span>
            </div>
            <div ref="timeDistributionChart" class="chart-container"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card class="chart-card" shadow="hover">
            <div slot="header" class="card-header">
              <span>作业分析 - 成绩分布</span>
            </div>
            <div ref="scoreDistributionChart" class="chart-container"></div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <el-dialog
      title="学生画像"
      :visible.sync="studentProfileVisible"
      width="900px"
      top="5vh"
      :close-on-click-modal="false">
      <div v-if="currentStudent" class="student-profile">
        <el-descriptions :column="4" border size="small">
          <el-descriptions-item label="学号">{{ currentStudent.username }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ currentStudent.name }}</el-descriptions-item>
          <el-descriptions-item label="班级">{{ currentStudent.className }}</el-descriptions-item>
          <el-descriptions-item label="活跃度">
            <el-progress :percentage="currentStudent.activityScore || 0" :stroke-width="10"></el-progress>
          </el-descriptions-item>
        </el-descriptions>

        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="8">
            <div class="mini-stat">
              <div class="mini-stat-value">{{ currentStudent.totalSubmissions || 0 }}</div>
              <div class="mini-stat-label">总提交数</div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="mini-stat">
              <div class="mini-stat-value">{{ currentStudent.submissionRate || 0 }}%</div>
              <div class="mini-stat-label">提交率</div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="mini-stat">
              <div class="mini-stat-value">{{ currentStudent.averageScore || 0 }}</div>
              <div class="mini-stat-label">平均分</div>
            </div>
          </el-col>
        </el-row>

        <el-tabs v-model="studentTab" type="card" style="margin-top: 20px;">
          <el-tab-pane label="提交历史" name="submissions">
            <el-table :data="currentStudent.submissionHistory || []" border size="small" max-height="300">
              <el-table-column prop="assignmentTitle" label="作业名称" min-width="200"></el-table-column>
              <el-table-column prop="submitTime" label="提交时间" width="180"></el-table-column>
              <el-table-column prop="submitCount" label="提交次数" width="100" align="center">
                <template slot-scope="scope">
                  <el-tag size="mini">第{{ scope.row.submitCount }}次</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="score" label="分数" width="100" align="center">
                <template slot-scope="scope">
                  <el-tag v-if="scope.row.score" :type="getScoreTagType(scope.row.score)" size="small">{{ scope.row.score }}</el-tag>
                  <span v-else class="text-gray">未批改</span>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="成绩趋势" name="scoreTrend">
            <div ref="scoreTrendChart" class="chart-container" style="height: 300px;"></div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import {
  getOverviewStatistics,
  getSubmissionTrend,
  getClassRanking,
  getStudentProfile,
  getAssignmentAnalysis,
  getStudentList
} from '@/api/admin'

export default {
  name: 'AdminDashboard',
  data() {
    return {
      timeRange: 'month',
      dateRange: [],
      overview: {},
      trendGranularity: 'day',
      trendChart: null,
      rankingChart: null,
      timeDistributionChart: null,
      scoreDistributionChart: null,
      scoreTrendChart: null,
      classRankings: [],
      rankingSortBy: 'submissionRate',
      students: [],
      studentSearch: '',
      studentProfileVisible: false,
      currentStudent: null,
      studentTab: 'submissions'
    }
  },
  computed: {
    filteredStudents() {
      if (!this.studentSearch) {
        return this.students
      }
      const search = this.studentSearch.toLowerCase()
      return this.students.filter(s => 
        s.name.toLowerCase().includes(search) ||
        s.username.toLowerCase().includes(search) ||
        s.className.toLowerCase().includes(search)
      )
    }
  },
  mounted() {
    this.initDateRange()
    this.loadDashboardData()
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
      start.setMonth(start.getMonth() - 1)
      this.dateRange = [start, end]
    },
    handleTimeRangeChange() {
      const end = new Date()
      const start = new Date()
      switch (this.timeRange) {
        case 'week':
          start.setDate(start.getDate() - 7)
          break
        case 'month':
          start.setMonth(start.getMonth() - 1)
          break
        case 'semester':
          start.setMonth(start.getMonth() - 4)
          break
      }
      this.dateRange = [start, end]
      this.loadDashboardData()
    },
    async loadDashboardData() {
      await Promise.all([
        this.loadOverviewData(),
        this.loadTrendData(),
        this.loadRankingData(),
        this.loadStudentList(),
        this.loadAssignmentAnalysis()
      ])
    },
    async loadOverviewData() {
      try {
        const [startTime, endTime] = this.formatDateRange()
        const res = await getOverviewStatistics(startTime, endTime)
        this.overview = res.data
      } catch (error) {
        console.error('加载总览数据失败:', error)
      }
    },
    async loadTrendData() {
      try {
        const [startTime, endTime] = this.formatDateRange()
        const res = await getSubmissionTrend(this.trendGranularity, startTime, endTime)
        this.renderTrendChart(res.data || [])
      } catch (error) {
        console.error('加载趋势数据失败:', error)
      }
    },
    async loadRankingData() {
      try {
        const res = await getClassRanking(this.rankingSortBy)
        this.classRankings = res.data || []
        this.renderRankingChart()
      } catch (error) {
        console.error('加载班级排名失败:', error)
      }
    },
    async loadStudentList() {
      try {
        const res = await getStudentList()
        this.students = res.data || []
      } catch (error) {
        console.error('加载学生列表失败:', error)
      }
    },
    async loadAssignmentAnalysis() {
      try {
        const res = await getAssignmentAnalysis(1)
        const analysis = res.data || {}
        this.renderTimeDistributionChart(analysis.timeDistribution || [])
        this.renderScoreDistributionChart(analysis.scoreDistribution || [])
      } catch (error) {
        console.error('加载作业分析失败:', error)
      }
    },
    formatDateRange() {
      if (!this.dateRange || this.dateRange.length < 2) {
        this.initDateRange()
      }
      return [
        this.dateRange[0].toISOString(),
        this.dateRange[1].toISOString()
      ]
    },
    renderTrendChart(data) {
      this.$nextTick(() => {
        if (!this.$refs.trendChart) return
        
        if (!this.trendChart) {
          this.trendChart = echarts.init(this.$refs.trendChart)
        }

        const option = {
          tooltip: {
            trigger: 'axis'
          },
          legend: {
            data: ['提交数', '学生数']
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
            data: data.map(item => item.date)
          },
          yAxis: [
            {
              type: 'value',
              name: '提交数',
              position: 'left'
            },
            {
              type: 'value',
              name: '学生数',
              position: 'right'
            }
          ],
          series: [
            {
              name: '提交数',
              type: 'line',
              smooth: true,
              data: data.map(item => item.submissionCount),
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
            },
            {
              name: '学生数',
              type: 'line',
              smooth: true,
              yAxisIndex: 1,
              data: data.map(item => item.studentCount),
              lineStyle: {
                color: '#f093fb',
                width: 3
              },
              itemStyle: {
                color: '#f093fb'
              }
            }
          ]
        }

        this.trendChart.setOption(option)
      })
    },
    renderRankingChart() {
      this.$nextTick(() => {
        if (!this.$refs.rankingChart) return
        
        if (!this.rankingChart) {
          this.rankingChart = echarts.init(this.$refs.rankingChart)
        }

        const data = this.classRankings.slice(0, 10).reverse()
        const isScore = this.rankingSortBy === 'averageScore'

        const option = {
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'shadow'
            }
          },
          grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            containLabel: true
          },
          xAxis: {
            type: 'value',
            name: isScore ? '平均分' : '提交率(%)'
          },
          yAxis: {
            type: 'category',
            data: data.map(item => item.className)
          },
          series: [
            {
              name: isScore ? '平均分' : '提交率',
              type: 'bar',
              data: data.map(item => isScore ? item.averageScore : item.submissionRate),
              itemStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
                  { offset: 0, color: '#667eea' },
                  { offset: 1, color: '#764ba2' }
                ]),
                borderRadius: [0, 4, 4, 0]
              },
              barWidth: '50%',
              label: {
                show: true,
                position: 'right',
                formatter: '{c}' + (isScore ? '' : '%')
              }
            }
          ]
        }

        this.rankingChart.setOption(option)
      })
    },
    renderTimeDistributionChart(data) {
      this.$nextTick(() => {
        if (!this.$refs.timeDistributionChart) return
        
        if (!this.timeDistributionChart) {
          this.timeDistributionChart = echarts.init(this.$refs.timeDistributionChart)
        }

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
              name: '提交时间分布',
              type: 'pie',
              radius: ['40%', '70%'],
              center: ['40%', '50%'],
              avoidLabelOverlap: false,
              itemStyle: {
                borderRadius: 10,
                borderColor: '#fff',
                borderWidth: 2
              },
              label: {
                show: false,
                position: 'center'
              },
              emphasis: {
                label: {
                  show: true,
                  fontSize: '16',
                  fontWeight: 'bold'
                }
              },
              labelLine: {
                show: false
              },
              data: data.map(item => ({
                value: item.count,
                name: item.period
              })),
              color: ['#667eea', '#f093fb', '#f5576c', '#4facfe']
            }
          ]
        }

        this.timeDistributionChart.setOption(option)
      })
    },
    renderScoreDistributionChart(data) {
      this.$nextTick(() => {
        if (!this.$refs.scoreDistributionChart) return
        
        if (!this.scoreDistributionChart) {
          this.scoreDistributionChart = echarts.init(this.$refs.scoreDistributionChart)
        }

        const option = {
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'shadow'
            }
          },
          grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            containLabel: true
          },
          xAxis: {
            type: 'category',
            data: data.map(item => item.range)
          },
          yAxis: {
            type: 'value',
            name: '人数'
          },
          series: [
            {
              name: '人数',
              type: 'bar',
              data: data.map(item => item.count),
              itemStyle: {
                color: function(params) {
                  const colors = ['#ff6b6b', '#feca57', '#48dbfb', '#1dd1a1', '#5f27cd']
                  return colors[params.dataIndex % colors.length]
                },
                borderRadius: [4, 4, 0, 0]
              },
              barWidth: '60%',
              label: {
                show: true,
                position: 'top'
              }
            }
          ]
        }

        this.scoreDistributionChart.setOption(option)
      })
    },
    renderScoreTrendChart() {
      this.$nextTick(() => {
        if (!this.$refs.scoreTrendChart || !this.currentStudent) return
        
        if (!this.scoreTrendChart) {
          this.scoreTrendChart = echarts.init(this.$refs.scoreTrendChart)
        }

        const scoreTrend = this.currentStudent.scoreTrend || []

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
            data: scoreTrend.map(item => item.date)
          },
          yAxis: {
            type: 'value',
            name: '分数',
            max: 100
          },
          series: [
            {
              name: '成绩',
              type: 'line',
              smooth: true,
              data: scoreTrend.map(item => item.score),
              markLine: {
                data: [
                  { type: 'average', name: '平均分' }
                ]
              },
              areaStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  { offset: 0, color: 'rgba(29, 209, 161, 0.3)' },
                  { offset: 1, color: 'rgba(29, 209, 161, 0.05)' }
                ])
              },
              lineStyle: {
                color: '#1dd1a1',
                width: 3
              },
              itemStyle: {
                color: '#1dd1a1'
              }
            }
          ]
        }

        this.scoreTrendChart.setOption(option)
      })
    },
    async handleStudentClick(row) {
      try {
        const res = await getStudentProfile(row.studentId)
        this.currentStudent = res.data
        this.studentProfileVisible = true
        
        this.$nextTick(() => {
          if (this.studentTab === 'scoreTrend') {
            this.renderScoreTrendChart()
          }
        })
      } catch (error) {
        console.error('加载学生画像失败:', error)
      }
    },
    handleClassClick(row) {
      this.$message.info(`查看班级: ${row.className}`)
    },
    getProgressColor(percentage) {
      if (percentage >= 90) return '#67c23a'
      if (percentage >= 70) return '#409eff'
      if (percentage >= 50) return '#e6a23c'
      return '#f56c6c'
    },
    getScoreTagType(score) {
      if (!score) return 'info'
      if (score >= 90) return 'success'
      if (score >= 70) return ''
      if (score >= 60) return 'warning'
      return 'danger'
    },
    goBack() {
      this.$router.push('/admin')
    },
    toggleFullscreen() {
      const docElm = document.documentElement
      if (!document.fullscreenElement) {
        docElm.requestFullscreen()
      } else {
        document.exitFullscreen()
      }
    },
    exportData() {
      this.$message.success('数据导出功能开发中...')
    },
    handleResize() {
      if (this.trendChart) this.trendChart.resize()
      if (this.rankingChart) this.rankingChart.resize()
      if (this.timeDistributionChart) this.timeDistributionChart.resize()
      if (this.scoreDistributionChart) this.scoreDistributionChart.resize()
      if (this.scoreTrendChart) this.scoreTrendChart.resize()
    },
    disposeCharts() {
      if (this.trendChart) {
        this.trendChart.dispose()
        this.trendChart = null
      }
      if (this.rankingChart) {
        this.rankingChart.dispose()
        this.rankingChart = null
      }
      if (this.timeDistributionChart) {
        this.timeDistributionChart.dispose()
        this.timeDistributionChart = null
      }
      if (this.scoreDistributionChart) {
        this.scoreDistributionChart.dispose()
        this.scoreDistributionChart = null
      }
      if (this.scoreTrendChart) {
        this.scoreTrendChart.dispose()
        this.scoreTrendChart = null
      }
    }
  },
  watch: {
    studentTab(newVal) {
      if (newVal === 'scoreTrend') {
        this.$nextTick(() => {
          this.renderScoreTrendChart()
        })
      }
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 10px;
  color: white;
}

.dashboard-title {
  margin: 0;
  font-size: 24px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-actions {
  display: flex;
  align-items: center;
}

.overview-row {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 25px 20px;
  border-radius: 10px;
  color: white;
  transition: transform 0.3s, box-shadow 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.stat-card-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-card-success {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.stat-card-warning {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-card-info {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-icon {
  font-size: 40px;
  margin-right: 20px;
  opacity: 0.8;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
}

.chart-card {
  border-radius: 10px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
  font-size: 16px;
}

.chart-container {
  height: 350px;
  width: 100%;
}

.quick-stats {
  padding: 20px 0;
}

.quick-stat-item {
  text-align: center;
  padding: 20px;
  border-bottom: 1px solid #eee;
}

.quick-stat-item:last-child {
  border-bottom: none;
}

.quick-stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}

.quick-stat-value {
  font-size: 36px;
  font-weight: bold;
  color: #667eea;
}

.student-profile {
  padding: 10px 0;
}

.mini-stat {
  text-align: center;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.mini-stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #667eea;
  margin-bottom: 5px;
}

.mini-stat-label {
  font-size: 14px;
  color: #909399;
}

.text-gray {
  color: #909399;
}
</style>
