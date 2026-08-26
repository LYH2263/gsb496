<template>
  <div class="login-container">
    <div class="login-background">
      <div class="shape shape-1"></div>
      <div class="shape shape-2"></div>
      <div class="shape shape-3"></div>
    </div>

    <el-card class="login-card fade-in">
      <div slot="header" class="card-header">
        <div class="logo-container">
          <div class="logo-icon">
            <i class="el-icon-document"></i>
          </div>
          <h2>作业提交系统</h2>
          <p class="subtitle">欢迎登录</p>
        </div>
      </div>

      <el-form :model="loginForm" :rules="rules" ref="loginForm" label-position="top" class="login-form">
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            prefix-icon="el-icon-user"
            size="large">
          </el-input>
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="el-icon-lock"
            size="large"
            @keyup.enter.native="handleLogin"
            show-password>
          </el-input>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            @click="handleLogin"
            :loading="loading"
            size="large"
            class="login-button">
            <span v-if="!loading">登录</span>
            <span v-else>登录中...</span>
          </el-button>
        </el-form-item>
      </el-form>

      <div class="tips">
        <el-divider>测试账号</el-divider>
        <div class="tip-item">
          <i class="el-icon-user-solid"></i>
          <span>管理员：admin / admin123</span>
        </div>
        <div class="tip-item">
          <i class="el-icon-user"></i>
          <span>学生：20260001 / 123456</span>
        </div>
      </div>
    </el-card>

    <div class="footer">
      <p>© 2026 作业提交系统 - 安全 · 高效 · 便捷</p>
    </div>
  </div>
</template>

<script>
import { login } from '@/api/auth'

export default {
  name: 'Login',
  data() {
    return {
      loginForm: {
        username: '',
        password: ''
      },
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码长度至少6位', trigger: 'blur' }
        ]
      },
      loading: false
    }
  },
  mounted() {
    // 如果已登录，自动跳转到对应页面
    const token = localStorage.getItem('token')
    const role = localStorage.getItem('role')
    if (token && role) {
      if (role === 'ROLE_ADMIN') {
        this.$router.replace('/admin')
      } else {
        this.$router.replace('/student')
      }
    }
  },
  methods: {
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (valid) {
          this.loading = true
          login(this.loginForm).then(res => {
            localStorage.setItem('token', res.data.token)
            localStorage.setItem('role', res.data.role)
            localStorage.setItem('username', res.data.username)
            localStorage.setItem('name', res.data.name)

            this.$message.success('登录成功，欢迎回来！')

            setTimeout(() => {
              if (res.data.role === 'ROLE_ADMIN') {
                this.$router.push('/admin')
              } else {
                this.$router.push('/student')
              }
            }, 500)
          }).catch(() => {
            this.loading = false
          }).finally(() => {
            setTimeout(() => {
              this.loading = false
            }, 500)
          })
        }
      })
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  padding: 20px;
}

.login-background {
  position: absolute;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.shape {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  animation: float 20s infinite ease-in-out;
}

.shape-1 {
  width: 300px;
  height: 300px;
  top: -150px;
  left: -150px;
  animation-delay: 0s;
}

.shape-2 {
  width: 200px;
  height: 200px;
  bottom: -100px;
  right: -100px;
  animation-delay: 5s;
}

.shape-3 {
  width: 150px;
  height: 150px;
  top: 50%;
  right: 10%;
  animation-delay: 10s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-30px) rotate(180deg);
  }
}

.login-card {
  width: 450px;
  max-width: 100%;
  backdrop-filter: blur(10px);
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  z-index: 1;
}

.card-header {
  text-align: center;
  padding: 10px 0;
}

.logo-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.logo-icon {
  width: 80px;
  height: 80px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
  color: white;
  margin-bottom: 10px;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
}

.card-header h2 {
  margin: 0;
  color: white;
  font-size: 28px;
  font-weight: 700;
  letter-spacing: 1px;
}

.subtitle {
  margin: 5px 0 0 0;
  color: rgba(255, 255, 255, 0.9);
  font-size: 14px;
  font-weight: 400;
}

.login-form {
  padding: 20px 0;
}

.login-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 2px;
  margin-top: 10px;
}

.tips {
  margin-top: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 12px;
}

.tip-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
  font-size: 14px;
  color: #606266;
}

.tip-item i {
  font-size: 18px;
  color: #667eea;
}

.footer {
  position: absolute;
  bottom: 20px;
  text-align: center;
  color: rgba(255, 255, 255, 0.8);
  font-size: 12px;
  z-index: 1;
}

.footer p {
  margin: 0;
  letter-spacing: 1px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-card {
    width: 100%;
    margin: 0 10px;
  }

  .card-header h2 {
    font-size: 24px;
  }

  .logo-icon {
    width: 60px;
    height: 60px;
    font-size: 30px;
  }
}
</style>
