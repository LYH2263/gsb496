# 作业提交系统

基于 Spring Boot 3.3.3 + Vue2 + MySQL + JWT + Docker Compose + Nginx 的现代化作业提交系统。

## 原始需求

> 1.系统概述
> 作业提交系统是一个基于 Web 的应用程序，旨在简化学生作业提交流程和教师 / 班长的作业管理工作。该系统通过整合 Web 开发、数据库操作、文件上传、会话管理和权限控制等核心技术点，为教育场景提供高效、便捷的作业提交与管理解决方案，同时为开发者提供了实践完整 Web 项目开发的机会。2.技术栈与知识点应用
> Web 开发：采用 Java Web 技术栈（如 Servlet、JSP 或 Spring Boot 框架）构建前后端交互，实现页面展示与业务逻辑处理
> 数据库操作：使用关系型数据库（如 MySQL）存储用户信息、作业数据和提交记录，应用 JDBC 或 ORM 框架进行数据访问
> 文件上传：实现安全的文件上传机制，处理不同类型的作业文件
> 会话管理：通过 Session 机制维护用户登录状态，确保操作的连续性和安全性
> 权限控制：设计基于角色的访问控制 (RBAC)，区分学生和管理员 (班长) 的操作权限 3.基本功能说明
> 用户登录功能
> 提供安全的身份验证机制
> 支持不同角色用户登录系统
> 多角色支持
> 学生：使用学号作为唯一标识登录系统
> 班长 (管理员)：使用特殊管理员账号登录，拥有全局管理权限
> 作业提交功能
> 学生可上传多种格式的作业文件（PDF、Word、Zip 等）
> 系统自动记录提交时间和文件元信息
> 实现防文件名冲突机制，确保文件存储安全
> 提交状态查看
> 学生视角：仅能查看本人的作业提交记录和状态
> 班长视角：可查看全班同学的提交情况，包括已提交和未提交学生名单
> 安全机制
> 防止恶意文件上传，保障服务器安全
> 实现数据访问权限控制，保护用户数据隐私
> 进阶功能说明
> 作业截止时间管理
> 支持设置作业提交截止时间
> 自动判断提交是否超时并进行标记
> 文件上传限制
> 按文件类型进行过滤，只允许指定格式文件上传
> 设置单个文件大小上限，防止超大文件占用过多存储空间
> 提交次数控制
> 可配置作业提交次数限制（如每人仅限提交一次）
> 防止重复提交或恶意提交
> 作业信息展示
> 提供作业描述和要求展示页面
> 支持富文本格式的作业说明

> 上面是一个作业管理系统的要求，你帮我生成出这样一个系统，要求有数据库，使用spirngboot3.3.3,和vue2，进阶功能可以选择性慈实现

## 功能特性

### 学生端

- 📊 实时统计：已提交次数、剩余提交次数、最大提交次数
- 📤 作业提交：拖拽上传、文件类型验证、大小限制
- 📝 提交历史：查看所有提交记录、下载已提交文件
- 🎨 现代化UI：渐变主题、毛玻璃效果、流畅动画

### 管理员端

- ✏️ 发布作业：编辑作业标题、说明、文件类型、大小限制、提交次数
- 📋 作业管理：表格展示所有作业、查看提交情况
- 👥 提交统计：班级总人数、已提交人数、未提交人数
- 📥 文件下载：下载学生最新提交的作业文件
- 🔍 详细记录：查看每个学生的完整提交历史

### 安全特性

- 🔐 JWT身份认证：无状态认证、Token过期自动跳转
- 🛡️ 权限控制：基于角色的访问控制（RBAC）
- 🔒 密码加密：BCrypt加密存储
- 🚫 路径遍历防护：文件名安全验证
- 🔄 事务管理：文件上传与数据库操作原子性保证
- 🔀 并发控制：synchronized防止提交次数竞态条件

## 技术栈

### 后端技术

- **框架**: Spring Boot 3.3.3
- **安全**: Spring Security + JWT (jjwt 0.11.5)
- **数据访问**: Spring Data JPA + Hibernate
- **数据库**: MySQL 8.0
- **验证**: Spring Validation
- **监控**: Spring Boot Actuator
- **工具**: Lombok、BCrypt

### 前端技术

- **框架**: Vue 2.6.14
- **UI组件**: Element UI 2.15.14
- **HTTP客户端**: Axios
- **路由**: Vue Router 3.5.1
- **构建工具**: Vue CLI + Webpack

### 部署技术

- **容器化**: Docker + Docker Compose
- **Web服务器**: Nginx (反向代理 + 静态文件服务)
- **多阶段构建**: Maven + Node.js
- **健康检查**: Docker healthcheck

## 快速开始

### 前置要求

- Docker 20.10+
- Docker Compose 2.0+

### 启动步骤

1. 克隆项目到本地

2. （可选）配置环境变量：

```bash
# 复制环境变量模板
cp .env.example .env

# 编辑 .env 文件，设置安全的密码和密钥
# 特别是生产环境，务必修改默认值
```

3. 在项目根目录执行：

```bash
docker-compose up -d
```

4. 等待所有服务启动完成（首次启动需要构建镜像，可能需要几分钟）

5. 访问系统：http://localhost:3000

### 测试账号

**管理员账号：**

- 用户名：admin
- 密码：admin123

**学生账号：**

- 用户名：20260001 ~ 20260020
- 密码：123456

⚠️ **安全提示**：生产环境部署前，请务必修改默认密码和密钥。详见 [SECURITY.md](SECURITY.md)。

## 代码架构

### 整体架构

```
┌─────────────────────────────────────────────────────────────┐
│                         Browser                              │
│                    (http://localhost:3000)                   │
└────────────────────────────┬────────────────────────────────┘
                             │
                             ↓
┌─────────────────────────────────────────────────────────────┐
│                    Nginx (Port 80)                           │
│  - 静态文件服务 (Vue SPA)                                     │
│  - 反向代理 /api/* → Backend                                 │
│  - 安全头部 (X-Frame-Options, CSP, etc.)                     │
└────────────────────────────┬────────────────────────────────┘
                             │ /api/*
                             ↓
┌─────────────────────────────────────────────────────────────┐
│              Spring Boot Backend (Port 8080)                 │
│  ┌─────────────────────────────────────────────────────┐    │
│  │  Controller Layer                                    │    │
│  │  - AuthController (登录认证)                         │    │
│  │  - AssignmentController (作业管理)                   │    │
│  │  - SubmissionController (学生提交)                   │    │
│  │  - AdminController (管理员功能)                      │    │
│  └────────────────┬────────────────────────────────────┘    │
│                   ↓                                          │
│  ┌─────────────────────────────────────────────────────┐    │
│  │  Security Layer                                      │    │
│  │  - JwtAuthenticationFilter (JWT验证)                 │    │
│  │  - SecurityConfig (权限配置)                         │    │
│  └────────────────┬────────────────────────────────────┘    │
│                   ↓                                          │
│  ┌─────────────────────────────────────────────────────┐    │
│  │  Service Layer                                       │    │
│  │  - AuthService (认证服务)                            │    │
│  │  - AssignmentService (作业服务)                      │    │
│  │  - SubmissionService (提交服务)                      │    │
│  │  - AdminService (管理服务)                           │    │
│  └────────────────┬────────────────────────────────────┘    │
│                   ↓                                          │
│  ┌─────────────────────────────────────────────────────┐    │
│  │  Repository Layer (Spring Data JPA)                 │    │
│  │  - UserRepository                                    │    │
│  │  - AssignmentRepository                              │    │
│  │  - SubmissionRepository                              │    │
│  └────────────────┬────────────────────────────────────┘    │
└───────────────────┼──────────────────────────────────────────┘
                    │
                    ↓
┌─────────────────────────────────────────────────────────────┐
│                    MySQL 8.0 (Port 3306)                     │
│  - homework_db (数据库)                                       │
│  - utf8mb4 字符集                                            │
│  - 自动初始化脚本 (init.sql)                                  │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                    Docker Volumes                            │
│  - mysql-data (数据库持久化)                                 │
│  - upload-data (文件上传持久化)                              │
└─────────────────────────────────────────────────────────────┘
```

### 前端架构

```
frontend/
├── src/
│   ├── api/                    # API接口封装
│   │   ├── auth.js            # 认证接口
│   │   ├── assignment.js      # 作业接口
│   │   ├── submission.js      # 提交接口
│   │   └── admin.js           # 管理接口
│   ├── router/                # 路由配置
│   │   └── index.js           # 路由定义 + 导航守卫
│   ├── utils/                 # 工具函数
│   │   └── request.js         # Axios封装 + 拦截器
│   ├── views/                 # 页面组件
│   │   ├── Login.vue          # 登录页
│   │   ├── StudentHome.vue    # 学生主页
│   │   └── AdminHome.vue      # 管理员主页
│   ├── App.vue                # 根组件 + 全局样式
│   └── main.js                # 入口文件
├── public/                    # 静态资源
├── nginx.conf                 # Nginx配置
├── Dockerfile                 # 多阶段构建
└── package.json               # 依赖管理
```

### 后端架构

```
backend/
├── src/main/java/com/homework/
│   ├── controller/            # 控制器层
│   │   ├── AuthController.java
│   │   ├── AssignmentController.java
│   │   ├── SubmissionController.java
│   │   └── AdminController.java
│   ├── service/               # 服务层
│   │   ├── AuthService.java
│   │   ├── AssignmentService.java
│   │   ├── SubmissionService.java
│   │   └── AdminService.java
│   ├── repository/            # 数据访问层
│   │   ├── UserRepository.java
│   │   ├── AssignmentRepository.java
│   │   └── SubmissionRepository.java
│   ├── entity/                # 实体类
│   │   ├── User.java
│   │   ├── Assignment.java
│   │   └── Submission.java
│   ├── dto/                   # 数据传输对象
│   │   ├── LoginRequest.java
│   │   ├── ApiResponse.java
│   │   └── ...
│   ├── config/                # 配置类
│   │   ├── SecurityConfig.java
│   │   └── DataInitializer.java
│   ├── security/              # 安全组件
│   │   ├── JwtUtil.java
│   │   └── JwtAuthenticationFilter.java
│   ├── exception/             # 异常处理
│   │   ├── BusinessException.java
│   │   ├── GlobalExceptionHandler.java
│   │   └── ...
│   └── HomeworkApplication.java
├── src/main/resources/
│   └── application.yml        # 应用配置
├── pom.xml                    # Maven依赖
└── Dockerfile                 # 多阶段构建
```

## 技术细节

### 1. JWT认证流程

```
1. 用户登录 → AuthController.login()
2. 验证用户名密码 → AuthService.login()
3. 生成JWT Token → JwtUtil.generateToken()
4. 返回Token给前端
5. 前端存储Token到localStorage
6. 后续请求携带Token → Authorization: Bearer <token>
7. JwtAuthenticationFilter拦截请求
8. 验证Token有效性 → JwtUtil.validateToken()
9. 设置SecurityContext → 放行请求
10. Token过期 → 返回401 → 前端跳转登录页
```

### 2. 文件上传流程

```
1. 前端选择文件 → 验证类型和大小
2. FormData封装 → POST /api/submission/upload
3. 后端接收 → SubmissionService.uploadSubmission()
4. synchronized加锁 → 防止并发提交
5. 检查提交次数 → 是否超过限制
6. 验证文件类型 → allowedTypes匹配
7. 验证文件大小 → maxFileSizeMb限制
8. 生成唯一文件名 → UUID + 原始扩展名
9. 保存文件到磁盘 → /data/uploads/
10. @Transactional开启事务
11. 保存提交记录到数据库
12. 提交事务 → 成功返回
13. 异常回滚 → 删除已保存文件
```

### 3. 权限控制

```java
// 方法级权限控制
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public ApiResponse<?> adminOnlyMethod() { ... }

// 路由守卫
router.beforeEach((to, from, next) => {
  if (to.meta.requiresAuth) {
    if (!token) next('/login')
    else if (to.meta.role !== userRole) next('/login')
    else next()
  }
})
```

### 4. 异常处理

```java
// 全局异常处理器
@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(BusinessException.class)
  public ApiResponse<?> handleBusinessException(BusinessException e) {
    return ApiResponse.error(e.getCode(), e.getMessage());
  }

  @ExceptionHandler(Exception.class)
  public ApiResponse<?> handleException(Exception e) {
    log.error("Unexpected error", e);
    return ApiResponse.error("INTERNAL_ERROR", "系统错误");
  }
}
```

### 5. 数据库设计

```sql
-- 用户表
CREATE TABLE user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,  -- BCrypt加密
  name VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL        -- ROLE_STUDENT / ROLE_ADMIN
);

-- 作业表
CREATE TABLE assignment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  description TEXT,
  allowed_types VARCHAR(100),      -- 逗号分隔: pdf,doc,docx
  max_file_size_mb INT,
  max_submit_times INT,
  publish_time DATETIME,
  update_time DATETIME
);

-- 提交记录表
CREATE TABLE submission (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  assignment_id BIGINT,
  student_id BIGINT,
  file_original_name VARCHAR(255),
  file_stored_name VARCHAR(255),   -- UUID文件名
  file_size BIGINT,
  submit_count INT,                -- 第几次提交
  submit_time DATETIME,
  FOREIGN KEY (assignment_id) REFERENCES assignment(id),
  FOREIGN KEY (student_id) REFERENCES user(id)
);
```

## 目录结构

```
.
├── backend/                  # 后端代码
│   ├── src/
│   │   └── main/
│   │       ├── java/com/homework/
│   │       └── resources/
│   ├── pom.xml
│   └── Dockerfile
├── frontend/                 # 前端代码
│   ├── src/
│   │   ├── api/
│   │   ├── router/
│   │   ├── utils/
│   │   ├── views/
│   │   ├── App.vue
│   │   └── main.js
│   ├── public/
│   ├── package.json
│   ├── nginx.conf
│   └── Dockerfile
├── database/                 # 数据库初始化
│   └── init.sql
├── docker-compose.yml        # 容器编排
├── .env.example              # 环境变量模板
├── README.md                 # 项目文档
├── SECURITY.md               # 安全指南
├── FIXES.md                  # 修复记录
└── check.md                  # 验收清单
```

## 环境变量配置

系统支持通过环境变量配置敏感信息，避免硬编码：

```bash
# MySQL配置
MYSQL_ROOT_PASSWORD=your_secure_password
MYSQL_DATABASE=homework_db

# 数据源配置
SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/homework_db
SPRING_DATASOURCE_USERNAME=root
SPRING_DATASOURCE_PASSWORD=your_secure_password

# JWT密钥（生产环境必须修改）
JWT_SECRET=your_jwt_secret_key_at_least_256_bits

# CORS配置
CORS_ALLOWED_ORIGINS=http://localhost:3000

# 文件上传路径
FILE_UPLOAD_PATH=/data/uploads
```

## 停止服务

```bash
docker-compose down
```

## 清理数据

```bash
# 停止并删除容器、网络、卷
docker-compose down -v
```

## 开发说明

### 后端开发

```bash
cd backend
mvn spring-boot:run
```

后端将在 http://localhost:8080 启动

### 前端开发

```bash
cd frontend
npm ci
npm run serve
```

前端将在 http://localhost:8081 启动

### 数据库访问

```bash
# 连接MySQL
docker exec -it homework-mysql mysql -uroot -p123456 homework_db

# 或使用MySQL客户端
Host: localhost
Port: 3308
User: root
Password: 123456
Database: homework_db
```

## 验收标准

- ✅ docker-compose up 一键启动
- ✅ 学生/管理员可正常登录获取JWT
- ✅ 学生可上传作业文件
- ✅ 文件类型限制生效
- ✅ 文件大小限制生效
- ✅ 提交次数限制生效
- ✅ 学生仅能查看自己的提交记录
- ✅ 管理员可查看全班提交情况
- ✅ 文件名冲突不会覆盖（UUID命名）
- ✅ 可下载最新提交
- ✅ 所有文案使用中文
- ✅ 字符编码正确，无乱码
- ✅ 现代化UI设计（渐变、动画、响应式）
- ✅ 安全防护（JWT、BCrypt、路径遍历防护）
- ✅ 异常处理（全局异常处理器）
- ✅ 事务管理（文件上传原子性）
- ✅ 并发控制（synchronized防止竞态）

## 性能优化

- **前端**：
  - Nginx gzip压缩
  - 静态资源缓存
  - Vue生产模式构建
  - 懒加载路由

- **后端**：
  - JPA二级缓存
  - 连接池配置
  - 异步日志
  - Actuator健康检查

- **数据库**：
  - 索引优化（username, assignment_id, student_id）
  - 字符集utf8mb4
  - InnoDB引擎

## 安全加固

详见 [SECURITY.md](SECURITY.md)

- JWT Token认证
- BCrypt密码加密
- CORS跨域限制
- 路径遍历防护
- SQL注入防护（JPA参数化查询）
- XSS防护（Nginx安全头部）
- 文件类型白名单
- 文件大小限制

## 故障排查

### 容器启动失败

```bash
# 查看容器日志
docker-compose logs backend
docker-compose logs frontend
docker-compose logs mysql

# 查看容器状态
docker-compose ps
```

### 数据库连接失败

```bash
# 检查MySQL是否健康
docker-compose ps mysql

# 查看MySQL日志
docker-compose logs mysql

# 手动连接测试
docker exec -it homework-mysql mysql -uroot -p123456
```

### 前端无法访问后端

```bash
# 检查Nginx配置
docker exec -it homework-frontend cat /etc/nginx/conf.d/default.conf

# 检查后端健康状态
curl http://localhost:8088/actuator/health
```

## 许可证

MIT

## 贡献指南

欢迎提交Issue和Pull Request！

## 联系方式

如有问题，请提交Issue。
