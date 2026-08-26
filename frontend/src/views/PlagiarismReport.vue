<template>
  <div class="plagiarism-report-container">
    <el-card v-loading="loading" class="report-card">
      <div slot="header" class="header">
        <span>
          <i class="el-icon-document-copy"></i>
          查重报告详情
        </span>
        <el-button type="primary" size="small" @click="goBack">
          <i class="el-icon-back"></i> 返回
        </el-button>
      </div>

      <div v-if="result" class="report-content">
        <div class="similarity-header">
          <div class="similarity-score">
            <div class="score-circle" :class="getRiskClass(result.riskLevel)">
              <span class="score-value">{{ (result.similarityScore * 100).toFixed(1) }}%</span>
            </div>
            <div class="score-label">相似度</div>
          </div>
          <div class="submission-info">
            <h3>{{ result.studentName }} ({{ result.studentUsername }})</h3>
            <p>文件：{{ result.fileOriginalName }}</p>
            <p>检测时间：{{ formatTime(result.checkTime) }}</p>
            <el-tag :type="getRiskTagType(result.riskLevel)" size="medium">
              {{ getRiskLabel(result.riskLevel) }}
            </el-tag>
          </div>
          <div class="compared-info">
            <h4>对比文件：</h4>
            <p>{{ result.comparedStudentName }} ({{ result.comparedStudentUsername }})</p>
          </div>
        </div>

        <el-divider content-position="left">
          <i class="el-icon-s-data"></i> 内容对比
        </el-divider>

        <div class="compare-container">
          <div class="compare-panel">
            <div class="panel-header">
              <span class="panel-title">文件1: {{ result.studentName }}</span>
            </div>
            <div class="panel-content">
              <div class="text-content" v-html="highlightText(result.extractedText, 1)"></div>
            </div>
          </div>

          <div class="compare-divider">
            <i class="el-icon-right"></i>
          </div>

          <div class="compare-panel">
            <div class="panel-header">
              <span class="panel-title">文件2: {{ result.comparedStudentName }}</span>
            </div>
            <div class="panel-content">
              <div class="text-content" v-html="highlightText(result.comparedExtractedText, 2)"></div>
            </div>
          </div>
        </div>

        <el-divider content-position="left" v-if="result.similarSegments && result.similarSegments.length > 0">
          <i class="el-icon-warning"></i> 相似片段详情
        </el-divider>

        <div v-if="result.similarSegments && result.similarSegments.length > 0" class="segments-section">
          <el-collapse v-model="activeSegments">
            <el-collapse-item
              v-for="(segment, index) in result.similarSegments"
              :key="index"
              :name="index">
              <template slot="title">
                <span class="segment-title">
                  相似片段 {{ index + 1 }}
                  <el-tag :type="getSegmentTagType(segment.similarity)" size="small">
                    相似度: {{ (segment.similarity * 100).toFixed(1) }}%
                  </el-tag>
                </span>
              </template>
              <div class="segment-compare">
                <div class="segment-item">
                  <div class="segment-label">文件1内容</div>
                  <div class="segment-text">{{ segment.text1 }}</div>
                </div>
                <div class="segment-item">
                  <div class="segment-label">文件2内容</div>
                  <div class="segment-text">{{ segment.text2 }}</div>
                </div>
              </div>
            </el-collapse-item>
          </el-collapse>
        </div>
      </div>

      <el-empty v-else description="未找到查重结果"></el-empty>
    </el-card>
  </div>
</template>

<script>
import { getResultDetail } from '@/api/plagiarism'

export default {
  name: 'PlagiarismReport',
  data() {
    return {
      loading: false,
      resultId: null,
      result: null,
      activeSegments: []
    }
  },
  created() {
    this.resultId = this.$route.query.resultId
    if (this.resultId) {
      this.loadResultDetail()
    }
  },
  methods: {
    loadResultDetail() {
      this.loading = true
      getResultDetail(this.resultId).then(res => {
        this.result = res.data
        this.loading = false
      }).catch(() => {
        this.loading = false
        this.$message.error('加载查重结果失败')
      })
    },
    goBack() {
      this.$router.back()
    },
    getRiskClass(riskLevel) {
      const classMap = {
        'HIGH': 'risk-high',
        'MEDIUM': 'risk-medium',
        'LOW': 'risk-low',
        'NONE': 'risk-none'
      }
      return classMap[riskLevel] || 'risk-none'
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
    getSegmentTagType(similarity) {
      if (similarity >= 0.8) return 'danger'
      if (similarity >= 0.6) return 'warning'
      if (similarity >= 0.4) return 'info'
      return 'success'
    },
    highlightText(text, type) {
      if (!text) return ''
      let highlighted = text
      if (this.result && this.result.similarSegments) {
        this.result.similarSegments.forEach((segment, index) => {
          const segmentText = type === 1 ? segment.text1 : segment.text2
          if (segmentText && segmentText.length > 10) {
            const highlightClass = type === 1 ? 'highlight-left' : 'highlight-right'
            const regex = new RegExp(this.escapeRegExp(segmentText.substring(0, 50)), 'g')
            highlighted = highlighted.replace(regex, `<span class="${highlightClass}">${segmentText.substring(0, 50)}</span>`)
          }
        })
      }
      return highlighted
    },
    escapeRegExp(string) {
      return string.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
    },
    formatTime(time) {
      if (!time) return '-'
      const date = new Date(time)
      return date.toLocaleString('zh-CN')
    }
  }
}
</script>

<style scoped>
.plagiarism-report-container {
  padding: 20px;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.report-card {
  max-width: 1400px;
  margin: 0 auto;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header i {
  margin-right: 8px;
}

.report-content {
  padding: 20px;
}

.similarity-header {
  display: flex;
  align-items: center;
  gap: 40px;
  padding: 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: white;
  margin-bottom: 30px;
}

.similarity-score {
  text-align: center;
}

.score-circle {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 10px;
  background: rgba(255, 255, 255, 0.2);
  border: 4px solid rgba(255, 255, 255, 0.5);
}

.score-circle.risk-high {
  background: rgba(255, 87, 87, 0.3);
  border-color: #ff5757;
}

.score-circle.risk-medium {
  background: rgba(255, 179, 0, 0.3);
  border-color: #ffb300;
}

.score-circle.risk-low {
  background: rgba(33, 150, 243, 0.3);
  border-color: #2196f3;
}

.score-circle.risk-none {
  background: rgba(76, 175, 80, 0.3);
  border-color: #4caf50;
}

.score-value {
  font-size: 28px;
  font-weight: bold;
}

.score-label {
  font-size: 14px;
  opacity: 0.9;
}

.submission-info h3 {
  margin: 0 0 10px;
  font-size: 20px;
}

.submission-info p {
  margin: 5px 0;
  opacity: 0.9;
}

.compared-info {
  margin-left: auto;
  padding-left: 30px;
  border-left: 2px solid rgba(255, 255, 255, 0.3);
}

.compared-info h4 {
  margin: 0 0 10px;
  font-size: 16px;
}

.compared-info p {
  margin: 5px 0;
  opacity: 0.9;
}

.compare-container {
  display: flex;
  gap: 20px;
  margin-bottom: 30px;
}

.compare-panel {
  flex: 1;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  overflow: hidden;
}

.panel-header {
  background: #f5f7fa;
  padding: 15px;
  border-bottom: 1px solid #e0e0e0;
}

.panel-title {
  font-weight: 600;
  color: #333;
}

.panel-content {
  max-height: 400px;
  overflow-y: auto;
  padding: 20px;
}

.text-content {
  line-height: 1.8;
  color: #666;
  font-size: 14px;
  white-space: pre-wrap;
  word-break: break-word;
}

.highlight-left {
  background: #fff3cd;
  padding: 2px 4px;
  border-radius: 3px;
}

.highlight-right {
  background: #d4edda;
  padding: 2px 4px;
  border-radius: 3px;
}

.compare-divider {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 24px;
}

.segments-section {
  margin-top: 20px;
}

.segment-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.segment-compare {
  display: flex;
  gap: 20px;
  padding: 15px 0;
}

.segment-item {
  flex: 1;
}

.segment-label {
  font-size: 12px;
  color: #999;
  margin-bottom: 8px;
}

.segment-text {
  padding: 15px;
  background: #f9f9f9;
  border-radius: 6px;
  line-height: 1.6;
  color: #555;
  border-left: 4px solid #667eea;
}
</style>
