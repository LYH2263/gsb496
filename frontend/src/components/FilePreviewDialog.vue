<template>
  <el-dialog
    :visible.sync="visible"
    :title="fileName"
    width="95%"
    top="2vh"
    :close-on-click-modal="false"
    :before-close="handleClose"
    class="preview-dialog"
    @open="handleDialogOpen"
    @close="handleDialogClose">
    <div slot="title" class="dialog-title">
      <i class="el-icon-document"></i>
      <span>{{ fileName }}</span>
      <el-tag v-if="fileType" size="small" type="info" style="margin-left: 10px">{{ fileType.toUpperCase() }}</el-tag>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-icon class="el-icon-loading"></el-icon>
      <span>{{ loadingText }}</span>
    </div>

    <!-- 转换提示 -->
    <div v-if="showConvertPrompt" class="convert-prompt">
      <i class="el-icon-info"></i>
      <span>该文件需要转换为PDF后才能在线预览</span>
      <el-button type="primary" size="small" @click="handleConvert" :loading="converting">
        开始转换
      </el-button>
    </div>

    <!-- 预览内容区域 -->
    <div v-if="!loading && !showConvertPrompt" class="preview-container" ref="previewContainer">
      <!-- 工具栏 -->
      <div class="toolbar">
        <div class="toolbar-left">
          <el-button-group>
            <el-button size="small" @click="zoomOut" icon="el-icon-zoom-out"></el-button>
            <el-button size="small">{{ Math.round(scale * 100) }}%</el-button>
            <el-button size="small" @click="zoomIn" icon="el-icon-zoom-in"></el-button>
          </el-button-group>
          <el-button size="small" @click="fitWidth" icon="el-icon-c-scale-to-original">适应宽度</el-button>
          <el-button size="small" @click="fitPage" icon="el-icon-full-screen">适应页面</el-button>
          <el-divider direction="vertical"></el-divider>
          <el-button size="small" @click="rotateLeft" icon="el-icon-refresh-left">逆时针旋转</el-button>
          <el-button size="small" @click="rotateRight" icon="el-icon-refresh-right">顺时针旋转</el-button>
        </div>
        <div class="toolbar-center">
          <el-button-group v-if="totalPages > 1">
            <el-button size="small" @click="prevPage" :disabled="currentPage <= 1" icon="el-icon-arrow-left">上一页</el-button>
            <el-button size="small">{{ currentPage }} / {{ totalPages }}</el-button>
            <el-button size="small" @click="nextPage" :disabled="currentPage >= totalPages" icon="el-icon-arrow-right">下一页</el-button>
          </el-button-group>
          <el-input-number
            v-if="totalPages > 1"
            v-model="jumpPage"
            :min="1"
            :max="totalPages"
            size="small"
            @change="jumpToPage"
            placeholder="跳转到"
            style="width: 120px; margin-left: 10px">
          </el-input-number>
        </div>
        <div class="toolbar-right">
          <el-button v-if="isAdmin" size="small" @click="toggleAnnotationMode" :type="annotationMode ? 'primary' : ''" icon="el-icon-edit">
            {{ annotationMode ? '退出批注' : '添加批注' }}
          </el-button>
          <el-button size="small" @click="toggleFullscreen" icon="el-icon-full-screen">全屏</el-button>
          <el-button size="small" @click="handleDownload" icon="el-icon-download">下载</el-button>
        </div>
      </div>

      <!-- 批注工具栏 -->
      <div v-if="annotationMode && isAdmin" class="annotation-toolbar">
        <el-radio-group v-model="annotationType" size="small">
          <el-radio-button label="freehand">自由画笔</el-radio-button>
          <el-radio-button label="rectangle">矩形</el-radio-button>
          <el-radio-button label="circle">圆形</el-radio-button>
          <el-radio-button label="text">文字</el-radio-button>
        </el-radio-group>
        <el-color-picker v-model="annotationColor" size="small" show-alpha></el-color-picker>
        <el-select v-model="strokeWidth" size="small" style="width: 100px">
          <el-option label="1px" :value="1"></el-option>
          <el-option label="2px" :value="2"></el-option>
          <el-option label="3px" :value="3"></el-option>
          <el-option label="5px" :value="5"></el-option>
        </el-select>
        <el-button size="small" @click="undoAnnotation" icon="el-icon-back">撤销</el-button>
        <el-button size="small" @click="redoAnnotation" icon="el-icon-right">重做</el-button>
        <el-button size="small" @click="clearCurrentPageAnnotations" icon="el-icon-delete" type="danger">清除本页</el-button>
      </div>

      <!-- 主内容区域 -->
      <div class="main-content" ref="mainContent">
        <!-- 缩略图侧边栏 -->
        <div v-if="showThumbnail && totalPages > 1" class="thumbnail-sidebar" ref="thumbnailSidebar">
          <div class="thumbnail-title">缩略图</div>
          <div class="thumbnail-list" ref="thumbnailList">
            <div
              v-for="page in totalPages"
              :key="page"
              class="thumbnail-item"
              :class="{ active: currentPage === page }"
              @click="jumpToPage(page)">
              <canvas :ref="'thumbCanvas' + page" class="thumbnail-canvas"></canvas>
              <div class="thumbnail-page-num">{{ page }}</div>
            </div>
          </div>
        </div>

        <!-- 预览区域 -->
        <div class="preview-area" ref="previewArea" @scroll="handlePreviewScroll">
          <!-- 水印层 -->
          <div class="watermark-layer" ref="watermarkLayer"></div>

          <!-- PDF预览 -->
          <div v-if="previewType === 'pdf'" class="pdf-container" ref="pdfContainer">
            <canvas ref="pdfCanvas" class="pdf-canvas" :style="canvasStyle"></canvas>
            <!-- 批注Canvas层 -->
            <canvas
              v-if="annotationMode"
              ref="annotationCanvas"
              class="annotation-canvas"
              :style="canvasStyle"
              @mousedown="startAnnotation"
              @mousemove="drawAnnotation"
              @mouseup="endAnnotation"
              @mouseleave="endAnnotation">
            </canvas>
          </div>

          <!-- 图片预览 -->
          <div v-else-if="previewType === 'image'" class="image-container">
            <img :src="previewUrl" :style="imageStyle" alt="Preview" @load="onImageLoad" />
          </div>

          <!-- 代码预览 -->
          <div v-else-if="previewType === 'code'" class="code-container">
            <pre ref="codePre" class="code-content"></pre>
          </div>

          <!-- 不支持的格式 -->
          <div v-else class="unsupported-container">
            <i class="el-icon-warning-outline"></i>
            <p>该文件格式暂不支持在线预览</p>
            <el-button type="primary" @click="handleDownload" icon="el-icon-download">下载文件</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部信息 -->
    <div slot="footer" class="dialog-footer" v-if="!loading">
      <span class="page-info" v-if="totalPages > 0">第 {{ currentPage }} / {{ totalPages }} 页</span>
      <span class="file-info">文件大小: {{ formatFileSize(fileSize) }}</span>
    </div>
  </el-dialog>
</template>

<script>
import {
  getPreviewInfo,
  startConversion,
  getPreviewFileUrl,
  getConvertedFileUrl,
  recordPreviewStart,
  recordPreviewEnd,
  saveAnnotation,
  getAnnotationsBySubmission
} from '@/api/preview'
import * as pdfjsLib from 'pdfjs-dist'
import pdfjsWorker from 'pdfjs-dist/build/pdf.worker.entry'

pdfjsLib.GlobalWorkerOptions.workerSrc = pdfjsWorker

export default {
  name: 'FilePreviewDialog',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    submissionId: {
      type: Number,
      required: true
    },
    isAdmin: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      loading: false,
      loadingText: '加载中...',
      converting: false,
      showConvertPrompt: false,
      fileName: '',
      fileType: '',
      fileSize: 0,
      previewUrl: '',
      convertedUrl: '',
      needConvert: false,
      previewType: 'unknown',
      scale: 1.0,
      rotation: 0,
      currentPage: 1,
      totalPages: 0,
      jumpPage: 1,
      showThumbnail: true,
      pdfDoc: null,
      fullscreen: false,
      showThumbnail: true,
      annotationMode: false,
      annotationType: 'freehand',
      annotationColor: 'rgba(255, 0, 0, 0.8)',
      strokeWidth: 2,
      isDrawing: false,
      startX: 0,
      startY: 0,
      annotationHistory: [],
      historyIndex: -1,
      currentPageAnnotations: [],
      allAnnotations: [],
      userName: '',
      previewStartTime: 0,
      textInput: '',
      showTextInput: false,
      textPosition: { x: 0, y: 0 }
    }
  },
  computed: {
    canvasStyle() {
      return {
        transform: `scale(${this.scale}) rotate(${this.rotation}deg)`,
        transformOrigin: 'top left'
      }
    },
    imageStyle() {
      return {
        transform: `scale(${this.scale}) rotate(${this.rotation}deg)`,
        transformOrigin: 'center center'
      }
    }
  },
  watch: {
    visible(newVal) {
      if (newVal && this.submissionId) {
        this.loadPreviewInfo()
      }
    }
  },
  methods: {
    async loadPreviewInfo() {
      this.loading = true
      this.loadingText = '加载文件信息...'
      try {
        const res = await getPreviewInfo(this.submissionId)
        const info = res.data
        this.fileName = info.fileName
        this.fileType = info.fileType
        this.fileSize = info.fileSize
        this.needConvert = info.needConvert
        this.previewUrl = getPreviewFileUrl(this.submissionId)
        this.convertedUrl = info.convertedUrl ? getConvertedFileUrl(info.convertedUrl.split('/').pop()) : ''

        if (this.needConvert) {
          if (this.convertedUrl) {
            this.previewType = 'pdf'
            this.showConvertPrompt = false
            await this.loadPdf(this.convertedUrl)
          } else {
            this.showConvertPrompt = true
            this.loading = false
          }
        } else {
          this.determinePreviewType()
          if (this.previewType === 'pdf') {
            await this.loadPdf(this.previewUrl)
          } else if (this.previewType === 'code') {
            await this.loadCode()
          }
        }

        if (this.isAdmin) {
          this.loadAnnotations()
        }

        this.userName = localStorage.getItem('name') || '用户'
        this.generateWatermark()
        this.previewStartTime = Date.now()
        recordPreviewStart(this.submissionId).catch(() => {})
      } catch (error) {
        this.$message.error('加载预览信息失败')
        console.error(error)
      } finally {
        if (!this.showConvertPrompt) {
          this.loading = false
        }
      }
    },

    determinePreviewType() {
      const ext = this.fileType.toLowerCase()
      const imageExts = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg']
      const codeExts = ['js', 'ts', 'java', 'py', 'html', 'css', 'json', 'xml', 'md', 'txt', 'sql']

      if (ext === 'pdf') {
        this.previewType = 'pdf'
      } else if (imageExts.includes(ext)) {
        this.previewType = 'image'
      } else if (codeExts.includes(ext)) {
        this.previewType = 'code'
      } else {
        this.previewType = 'unsupported'
      }
    },

    async handleConvert() {
      this.converting = true
      this.loadingText = '正在转换文件，请稍候...'
      try {
        const res = await startConversion(this.submissionId)
        this.convertedUrl = getConvertedFileUrl(res.data.convertedUrl.split('/').pop())
        this.showConvertPrompt = false
        this.previewType = 'pdf'
        await this.loadPdf(this.convertedUrl)
        this.$message.success('文件转换成功')
      } catch (error) {
        this.$message.error('文件转换失败，请下载后查看')
        console.error(error)
      } finally {
        this.converting = false
        this.loading = false
      }
    },

    async loadPdf(url) {
      this.loadingText = '正在加载PDF...'
      try {
        this.pdfDoc = await pdfjsLib.getDocument({ url: url, withCredentials: true }).promise
        this.totalPages = this.pdfDoc.numPages
        this.jumpPage = 1
        await this.renderPage(1)
        this.$nextTick(() => {
          this.renderThumbnails()
        })
      } catch (error) {
        console.error('PDF加载失败:', error)
        this.$message.error('PDF加载失败，请下载后查看')
      }
    },

    async renderPage(pageNum) {
      if (!this.pdfDoc) return

      const page = await this.pdfDoc.getPage(pageNum)
      const canvas = this.$refs.pdfCanvas
      const context = canvas.getContext('2d')

      const viewport = page.getViewport({ scale: 1.5 })
      canvas.height = viewport.height
      canvas.width = viewport.width

      if (this.$refs.annotationCanvas) {
        this.$refs.annotationCanvas.height = viewport.height
        this.$refs.annotationCanvas.width = viewport.width
      }

      await page.render({
        canvasContext: context,
        viewport: viewport
      }).promise

      this.currentPage = pageNum
      this.loadCurrentPageAnnotations()
      this.redrawAnnotations()
    },

    async renderThumbnails() {
      for (let i = 1; i <= this.totalPages; i++) {
        const page = await this.pdfDoc.getPage(i)
        const canvas = this.$refs['thumbCanvas' + i][0]
        const context = canvas.getContext('2d')
        const viewport = page.getViewport({ scale: 0.2 })
        canvas.height = viewport.height
        canvas.width = viewport.width
        await page.render({
          canvasContext: context,
          viewport: viewport
        }).promise
      }
    },

    async loadCode() {
      try {
        const response = await fetch(this.previewUrl, {
          credentials: 'include'
        })
        const text = await response.text()
        this.$nextTick(() => {
          this.$refs.codePre.textContent = text
        })
      } catch (error) {
        console.error('代码加载失败:', error)
      }
    },

    onImageLoad() {
      this.totalPages = 1
    },

    prevPage() {
      if (this.currentPage > 1) {
        this.renderPage(this.currentPage - 1)
      }
    },

    nextPage() {
      if (this.currentPage < this.totalPages) {
        this.renderPage(this.currentPage + 1)
      }
    },

    jumpToPage(page) {
      if (page >= 1 && page <= this.totalPages) {
        this.renderPage(page)
      }
    },

    zoomIn() {
      this.scale = Math.min(this.scale + 0.1, 3)
    },

    zoomOut() {
      this.scale = Math.max(this.scale - 0.1, 0.3)
    },

    fitWidth() {
      this.scale = 1
      this.rotation = 0
    },

    fitPage() {
      this.scale = 0.7
      this.rotation = 0
    },

    rotateLeft() {
      this.rotation = (this.rotation - 90) % 360
    },

    rotateRight() {
      this.rotation = (this.rotation + 90) % 360
    },

    toggleFullscreen() {
      const container = this.$refs.previewContainer
      if (!document.fullscreenElement) {
        container.requestFullscreen().catch(err => {
          console.error('全屏失败:', err)
        })
        this.fullscreen = true
      } else {
        document.exitFullscreen()
        this.fullscreen = false
      }
    },

    toggleAnnotationMode() {
      this.annotationMode = !this.annotationMode
      if (this.annotationMode) {
        this.$nextTick(() => {
          this.initAnnotationCanvas()
        })
      }
    },

    initAnnotationCanvas() {
      const canvas = this.$refs.annotationCanvas
      if (!canvas) return
      const ctx = canvas.getContext('2d')
      ctx.lineCap = 'round'
      ctx.lineJoin = 'round'
    },

    startAnnotation(e) {
      if (!this.annotationMode) return
      const canvas = this.$refs.annotationCanvas
      const rect = canvas.getBoundingClientRect()
      this.startX = (e.clientX - rect.left) / this.scale
      this.startY = (e.clientY - rect.top) / this.scale
      this.isDrawing = true

      if (this.annotationType === 'text') {
        this.textPosition = { x: this.startX, y: this.startY }
        this.showTextInput = true
        this.$nextTick(() => {
          this.$refs.textInput.focus()
        })
        return
      }

      const annotation = {
        type: this.annotationType,
        color: this.annotationColor,
        strokeWidth: this.strokeWidth,
        opacity: 0.8,
        points: [[this.startX, this.startY]],
        pageNumber: this.currentPage,
        submissionId: this.submissionId
      }
      this.currentPageAnnotations.push(annotation)
    },

    drawAnnotation(e) {
      if (!this.isDrawing || !this.annotationMode) return
      const canvas = this.$refs.annotationCanvas
      const rect = canvas.getBoundingClientRect()
      const x = (e.clientX - rect.left) / this.scale
      const y = (e.clientY - rect.top) / this.scale

      const annotation = this.currentPageAnnotations[this.currentPageAnnotations.length - 1]
      if (annotation) {
        annotation.points.push([x, y])
        this.redrawAnnotations()
      }
    },

    endAnnotation() {
      if (!this.isDrawing) return
      this.isDrawing = false

      const annotation = this.currentPageAnnotations[this.currentPageAnnotations.length - 1]
      if (annotation && annotation.points.length > 1) {
        this.saveAnnotationToServer(annotation)
        this.annotationHistory = this.annotationHistory.slice(0, this.historyIndex + 1)
        this.annotationHistory.push({ ...annotation, action: 'add' })
        this.historyIndex = this.annotationHistory.length - 1
      }
    },

    addTextAnnotation() {
      if (!this.textInput.trim()) {
        this.showTextInput = false
        return
      }

      const annotation = {
        type: 'text',
        color: this.annotationColor,
        strokeWidth: this.strokeWidth,
        opacity: 0.8,
        text: this.textInput,
        x: this.textPosition.x,
        y: this.textPosition.y,
        pageNumber: this.currentPage,
        submissionId: this.submissionId
      }

      this.currentPageAnnotations.push(annotation)
      this.saveAnnotationToServer(annotation)
      this.redrawAnnotations()
      this.textInput = ''
      this.showTextInput = false
    },

    redrawAnnotations() {
      const canvas = this.$refs.annotationCanvas
      if (!canvas) return
      const ctx = canvas.getContext('2d')
      ctx.clearRect(0, 0, canvas.width, canvas.height)

      this.currentPageAnnotations.forEach(annotation => {
        ctx.strokeStyle = annotation.color
        ctx.lineWidth = annotation.strokeWidth
        ctx.globalAlpha = annotation.opacity

        if (annotation.type === 'freehand' && annotation.points.length > 1) {
          ctx.beginPath()
          ctx.moveTo(annotation.points[0][0], annotation.points[0][1])
          for (let i = 1; i < annotation.points.length; i++) {
            ctx.lineTo(annotation.points[i][0], annotation.points[i][1])
          }
          ctx.stroke()
        } else if (annotation.type === 'rectangle' && annotation.points.length >= 2) {
          const start = annotation.points[0]
          const end = annotation.points[annotation.points.length - 1]
          ctx.strokeRect(start[0], start[1], end[0] - start[0], end[1] - start[1])
        } else if (annotation.type === 'circle' && annotation.points.length >= 2) {
          const start = annotation.points[0]
          const end = annotation.points[annotation.points.length - 1]
          const radius = Math.sqrt(Math.pow(end[0] - start[0], 2) + Math.pow(end[1] - start[1], 2))
          ctx.beginPath()
          ctx.arc(start[0], start[1], radius, 0, Math.PI * 2)
          ctx.stroke()
        } else if (annotation.type === 'text' && annotation.text) {
          ctx.font = `${annotation.strokeWidth * 8}px Arial`
          ctx.fillStyle = annotation.color
          ctx.fillText(annotation.text, annotation.x, annotation.y)
        }
      })

      ctx.globalAlpha = 1
    },

    async saveAnnotationToServer(annotation) {
      try {
        const data = {
          submissionId: this.submissionId,
          pageNumber: this.currentPage,
          annotationType: annotation.type,
          color: annotation.color,
          strokeWidth: annotation.strokeWidth,
          opacity: annotation.opacity,
          points: annotation.points ? JSON.stringify(annotation.points) : null,
          textContent: annotation.text || null,
          xPosition: annotation.x || null,
          yPosition: annotation.y || null
        }
        await saveAnnotation(data)
      } catch (error) {
        console.error('保存批注失败:', error)
      }
    },

    async loadAnnotations() {
      try {
        const res = await getAnnotationsBySubmission(this.submissionId)
        this.allAnnotations = res.data.map(a => ({
          ...a,
          points: a.points ? JSON.parse(a.points) : []
        }))
      } catch (error) {
        console.error('加载批注失败:', error)
      }
    },

    loadCurrentPageAnnotations() {
      this.currentPageAnnotations = this.allAnnotations.filter(a => a.pageNumber === this.currentPage)
    },

    undoAnnotation() {
      if (this.historyIndex >= 0) {
        this.currentPageAnnotations.pop()
        this.historyIndex--
        this.redrawAnnotations()
      }
    },

    redoAnnotation() {
      if (this.historyIndex < this.annotationHistory.length - 1) {
        this.historyIndex++
        const annotation = this.annotationHistory[this.historyIndex]
        this.currentPageAnnotations.push(annotation)
        this.redrawAnnotations()
      }
    },

    clearCurrentPageAnnotations() {
      this.$confirm('确定要清除本页所有批注吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.currentPageAnnotations = []
        this.redrawAnnotations()
      }).catch(() => {})
    },

    generateWatermark() {
      this.$nextTick(() => {
        const layer = this.$refs.watermarkLayer
        if (!layer) return

        const canvas = document.createElement('canvas')
        const ctx = canvas.getContext('2d')
        canvas.width = 300
        canvas.height = 200

        ctx.rotate(-20 * Math.PI / 180)
        ctx.font = '16px Arial'
        ctx.fillStyle = 'rgba(128, 128, 128, 0.15)'
        ctx.fillText(this.userName, 20, 100)
        ctx.fillText(new Date().toLocaleDateString(), 20, 125)

        const dataUrl = canvas.toDataURL()
        layer.style.backgroundImage = `url(${dataUrl})`
        layer.style.backgroundRepeat = 'repeat'
      })
    },

    handlePreviewScroll() {
      // 可以在这里实现基于滚动的翻页逻辑
    },

    handleDownload() {
      const a = document.createElement('a')
      a.href = this.previewUrl
      a.download = this.fileName
      a.click()
    },

    handleDialogOpen() {
      document.addEventListener('keydown', this.handleKeydown)
    },

    handleDialogClose() {
      document.removeEventListener('keydown', this.handleKeydown)
    },

    handleKeydown(e) {
      switch (e.key) {
        case 'ArrowLeft':
          this.prevPage()
          break
        case 'ArrowRight':
          this.nextPage()
          break
        case '+':
        case '=':
          if (e.ctrlKey || e.metaKey) {
            e.preventDefault()
            this.zoomIn()
          }
          break
        case '-':
          if (e.ctrlKey || e.metaKey) {
            e.preventDefault()
            this.zoomOut()
          }
          break
        case 'Escape':
          if (document.fullscreenElement) {
            document.exitFullscreen()
          }
          break
      }
    },

    handleClose() {
      const duration = Math.floor((Date.now() - this.previewStartTime) / 1000)
      recordPreviewEnd(this.submissionId, {
        durationSeconds: duration,
        pageCount: this.totalPages,
        lastPage: this.currentPage
      }).catch(() => {})

      this.pdfDoc = null
      this.currentPage = 1
      this.totalPages = 0
      this.scale = 1
      this.rotation = 0
      this.annotationMode = false
      this.currentPageAnnotations = []
      this.annotationHistory = []
      this.historyIndex = -1

      this.$emit('update:visible', false)
    },

    formatFileSize(bytes) {
      if (!bytes) return '0 B'
      const k = 1024
      const sizes = ['B', 'KB', 'MB', 'GB']
      const i = Math.floor(Math.log(bytes) / Math.log(k))
      return (bytes / Math.pow(k, i)).toFixed(2) + ' ' + sizes[i]
    }
  }
}
</script>

<style scoped>
.preview-dialog >>> .el-dialog__body {
  padding: 0;
  overflow: hidden;
}

.dialog-title {
  display: flex;
  align-items: center;
  font-size: 16px;
}

.dialog-title i {
  margin-right: 8px;
  color: #409EFF;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 400px;
  color: #909399;
}

.loading-container i {
  font-size: 48px;
  margin-bottom: 16px;
}

.convert-prompt {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #f5f7fa;
  color: #606266;
}

.convert-prompt i {
  font-size: 24px;
  margin-right: 12px;
  color: #E6A23C;
}

.convert-prompt span {
  margin-right: 16px;
}

.preview-container {
  display: flex;
  flex-direction: column;
  height: calc(90vh - 120px);
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: #f5f7fa;
  border-bottom: 1px solid #e4e7ed;
}

.toolbar-left,
.toolbar-center,
.toolbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.annotation-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 20px;
  background: #ecf5ff;
  border-bottom: 1px solid #d9ecff;
}

.main-content {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.thumbnail-sidebar {
  width: 160px;
  background: #f5f7fa;
  border-right: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
}

.thumbnail-title {
  padding: 12px;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  border-bottom: 1px solid #e4e7ed;
  text-align: center;
}

.thumbnail-list {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.thumbnail-item {
  margin-bottom: 12px;
  cursor: pointer;
  border: 2px solid transparent;
  border-radius: 4px;
  overflow: hidden;
  transition: all 0.3s;
}

.thumbnail-item:hover {
  border-color: #c0c4cc;
}

.thumbnail-item.active {
  border-color: #409EFF;
}

.thumbnail-canvas {
  width: 100%;
  display: block;
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.thumbnail-page-num {
  text-align: center;
  font-size: 12px;
  color: #909399;
  padding: 4px;
  background: white;
}

.preview-area {
  flex: 1;
  overflow: auto;
  position: relative;
  background: #888;
  display: flex;
  justify-content: center;
  padding: 20px;
}

.watermark-layer {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  z-index: 10;
}

.pdf-container {
  position: relative;
  background: white;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.15);
}

.pdf-canvas {
  display: block;
  max-width: 100%;
}

.annotation-canvas {
  position: absolute;
  top: 0;
  left: 0;
  z-index: 5;
  cursor: crosshair;
}

.image-container {
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.15);
  padding: 20px;
}

.image-container img {
  max-width: 100%;
  max-height: 100%;
}

.code-container {
  background: #1e1e1e;
  color: #d4d4d4;
  padding: 20px;
  width: 100%;
  overflow: auto;
}

.code-content {
  margin: 0;
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 14px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-wrap: break-word;
}

.unsupported-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px;
  color: #909399;
}

.unsupported-container i {
  font-size: 64px;
  margin-bottom: 20px;
  color: #E6A23C;
}

.unsupported-container p {
  margin-bottom: 20px;
  font-size: 16px;
}

.dialog-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: #f5f7fa;
  border-top: 1px solid #e4e7ed;
}

.page-info,
.file-info {
  font-size: 14px;
  color: #606266;
}
</style>
