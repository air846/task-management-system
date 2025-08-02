# 前后端接口联调指南

## 概述

本文档描述了任务管理系统前后端接口联调的步骤、测试方法和常见问题解决方案。

## 环境准备

### 后端环境
1. **Java 17+** - 确保已安装并配置环境变量
2. **Maven 3.6+** - 用于构建和运行Spring Boot项目
3. **MySQL 8.0+** - 数据库服务
4. **Redis 6.0+** - 缓存服务

### 前端环境
1. **Node.js 16+** - JavaScript运行环境
2. **npm/yarn** - 包管理器

## 启动步骤

### 1. 数据库准备

```sql
-- 创建数据库
CREATE DATABASE task_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 导入初始化数据
mysql -u root -p task_management < database/init.sql
```

### 2. 启动Redis服务

```bash
# Windows
redis-server

# Linux/Mac
sudo systemctl start redis
# 或
redis-server /etc/redis/redis.conf
```

### 3. 启动后端服务

```bash
cd backend
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动，API基础路径为 `/api`

### 4. 启动前端服务

```bash
cd frontend
npm install
npm run dev
```

前端服务将在 `http://localhost:3000` 启动

## API接口测试

### 使用内置测试页面

1. 以管理员身份登录系统 (admin/admin123)
2. 访问 "API测试" 页面
3. 点击 "运行所有测试" 按钮
4. 查看测试结果

### 使用命令行测试

```bash
# 安装依赖
npm install

# 运行API测试脚本
npm test
```

### 手动测试关键接口

#### 1. 用户认证

```bash
# 登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 注册
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"test123456"}'
```

#### 2. 任务管理

```bash
# 获取任务列表
curl -X GET "http://localhost:8080/api/tasks?page=0&size=10" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# 创建任务
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{"title":"测试任务","description":"测试描述","status":"TODO","priority":"MEDIUM"}'
```

#### 3. 分类管理

```bash
# 获取分类列表
curl -X GET http://localhost:8080/api/categories \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# 创建分类
curl -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{"name":"新分类","description":"分类描述","color":"#ff0000"}'
```

## 常见问题及解决方案

### 1. 跨域问题

**问题**: 前端请求被CORS策略阻止

**解决方案**:
- 确保后端 `application.yml` 中的CORS配置正确
- 检查前端请求的Origin是否在允许列表中

### 2. 认证失败

**问题**: JWT Token验证失败

**解决方案**:
- 检查Token是否正确设置在请求头中
- 确认Token格式为 `Bearer <token>`
- 验证JWT密钥配置是否正确

### 3. 数据库连接失败

**问题**: 后端无法连接到MySQL数据库

**解决方案**:
- 检查MySQL服务是否启动
- 验证数据库连接配置（用户名、密码、端口）
- 确认数据库已创建

### 4. Redis连接失败

**问题**: 后端无法连接到Redis

**解决方案**:
- 检查Redis服务是否启动
- 验证Redis连接配置
- 确认Redis端口（默认6379）是否可访问

### 5. 前端API请求失败

**问题**: 前端无法调用后端API

**解决方案**:
- 检查后端服务是否正常启动
- 验证API基础URL配置
- 查看浏览器开发者工具的网络请求

## 接口文档

### 认证接口

| 方法 | 路径 | 描述 | 参数 |
|------|------|------|------|
| POST | /auth/login | 用户登录 | username, password |
| POST | /auth/register | 用户注册 | username, email, password |

### 任务接口

| 方法 | 路径 | 描述 | 参数 |
|------|------|------|------|
| GET | /tasks | 获取任务列表 | page, size, status, priority |
| POST | /tasks | 创建任务 | title, description, status, priority |
| GET | /tasks/{id} | 获取任务详情 | id |
| PUT | /tasks/{id} | 更新任务 | id, 任务数据 |
| DELETE | /tasks/{id} | 删除任务 | id |
| GET | /tasks/my-tasks | 获取我的任务 | type, page, size |

### 分类接口

| 方法 | 路径 | 描述 | 参数 |
|------|------|------|------|
| GET | /categories | 获取分类列表 | - |
| POST | /categories | 创建分类 | name, description, color |
| PUT | /categories/{id} | 更新分类 | id, 分类数据 |
| DELETE | /categories/{id} | 删除分类 | id |

### 用户接口

| 方法 | 路径 | 描述 | 参数 |
|------|------|------|------|
| GET | /users | 获取用户列表 | page, size |
| GET | /users/active | 获取活跃用户 | - |
| GET | /users/{id} | 获取用户详情 | id |
| PUT | /users/{id} | 更新用户信息 | id, 用户数据 |

## 性能优化建议

1. **缓存策略**: 合理使用Redis缓存热点数据
2. **分页查询**: 大数据量查询使用分页
3. **索引优化**: 数据库表添加适当索引
4. **连接池**: 配置合适的数据库连接池大小
5. **前端优化**: 使用防抖、节流等技术优化用户体验

## 部署注意事项

1. **环境变量**: 生产环境使用环境变量管理敏感配置
2. **HTTPS**: 生产环境启用HTTPS
3. **日志**: 配置适当的日志级别
4. **监控**: 添加应用监控和告警
5. **备份**: 定期备份数据库数据
