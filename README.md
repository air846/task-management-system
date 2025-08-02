# 任务管理系统

一个基于 Spring Boot + Vue.js + MySQL + Redis 的现代化任务管理系统。

## 技术栈

### 后端
- **Spring Boot 3.2.0** - 主框架
- **Spring Security** - 安全认证
- **Spring Data JPA** - 数据访问
- **MySQL 8.0** - 主数据库
- **Redis** - 缓存数据库
- **JWT** - 身份认证
- **Maven** - 依赖管理

### 前端
- **Vue 3** - 前端框架
- **Vue Router 4** - 路由管理
- **Pinia** - 状态管理
- **Element Plus** - UI组件库
- **Axios** - HTTP客户端
- **Vite** - 构建工具

## 功能特性

### 用户管理
- 用户注册/登录
- JWT身份认证
- 角色权限控制（管理员/项目经理/普通用户）
- 用户资料管理

### 任务管理
- 任务创建/编辑/删除
- 任务状态管理（待办/进行中/待审核/已完成/已取消）
- 任务优先级设置（低/中/高/紧急）
- 任务分配和协作
- 任务搜索和筛选
- 任务截止日期提醒

### 分类管理
- 任务分类创建/管理
- 分类颜色标识
- 分类统计

### 系统功能
- 仪表板数据统计
- Redis缓存优化
- 响应式设计
- 国际化支持

## 项目结构

```
task-management-system/
├── backend/                 # 后端Spring Boot项目
│   ├── src/main/java/
│   │   └── com/taskmanager/
│   │       ├── controller/  # 控制器层
│   │       ├── service/     # 业务逻辑层
│   │       ├── repository/  # 数据访问层
│   │       ├── entity/      # 实体类
│   │       ├── dto/         # 数据传输对象
│   │       ├── config/      # 配置类
│   │       ├── security/    # 安全相关
│   │       ├── enums/       # 枚举类
│   │       └── utils/       # 工具类
│   └── src/main/resources/
│       └── application.yml  # 应用配置
├── frontend/                # 前端Vue项目
│   ├── src/
│   │   ├── api/            # API接口
│   │   ├── components/     # 公共组件
│   │   ├── layout/         # 布局组件
│   │   ├── router/         # 路由配置
│   │   ├── stores/         # 状态管理
│   │   ├── styles/         # 样式文件
│   │   ├── utils/          # 工具函数
│   │   └── views/          # 页面组件
│   ├── package.json
│   └── vite.config.js
├── database/
│   └── init.sql            # 数据库初始化脚本
└── README.md
```

## 快速开始

### 环境要求

- Java 17+
- Node.js 16+
- MySQL 8.0+
- Redis 6.0+
- Maven 3.6+

### 1. 数据库配置

#### MySQL
```sql
# 创建数据库
CREATE DATABASE task_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 导入初始化脚本
mysql -u root -p task_management < database/init.sql
```

#### Redis
确保Redis服务正在运行：
```bash
redis-server
```

### 2. 后端启动

```bash
cd backend

# 修改配置文件
# 编辑 src/main/resources/application.yml
# 配置数据库连接信息

# 启动应用
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

### 3. 前端启动

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端应用将在 http://localhost:3000 启动

### 4. 默认账户

系统预置了以下测试账户：

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 管理员 |
| manager1 | user123 | 项目经理 |
| user1 | user123 | 普通用户 |

## API文档

### 认证接口
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册

### 任务接口
- `GET /api/tasks` - 获取任务列表
- `POST /api/tasks` - 创建任务
- `GET /api/tasks/{id}` - 获取任务详情
- `PUT /api/tasks/{id}` - 更新任务
- `DELETE /api/tasks/{id}` - 删除任务
- `GET /api/tasks/my-tasks` - 获取我的任务
- `GET /api/tasks/search` - 搜索任务

### 分类接口
- `GET /api/categories` - 获取分类列表
- `POST /api/categories` - 创建分类
- `PUT /api/categories/{id}` - 更新分类
- `DELETE /api/categories/{id}` - 删除分类

### 用户接口
- `GET /api/users` - 获取用户列表（需要管理员权限）
- `GET /api/users/{id}` - 获取用户详情
- `PUT /api/users/{id}` - 更新用户信息

## 开发说明

### 后端开发
- 使用Spring Boot 3.x最新特性
- 遵循RESTful API设计规范
- 使用JWT进行身份认证
- 集成Redis缓存提升性能
- 使用JPA进行数据访问

### 前端开发
- 使用Vue 3 Composition API
- 采用Element Plus组件库
- 使用Pinia进行状态管理
- 支持响应式设计
- 集成Axios进行HTTP请求

### 数据库设计
- 用户表（users）
- 任务表（tasks）
- 分类表（categories）
- 任务评论表（task_comments）

## 部署说明

### 后端部署
```bash
# 打包
mvn clean package

# 运行
java -jar target/task-management-system-1.0.0.jar
```

### 前端部署
```bash
# 构建
npm run build

# 部署dist目录到Web服务器
```

## 贡献指南

1. Fork 项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

## 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 联系方式

如有问题或建议，请通过以下方式联系：

- 邮箱: your-email@example.com
- 项目地址: https://github.com/your-username/task-management-system

## 更新日志

### v1.0.0 (2024-01-01)
- 初始版本发布
- 实现基础的任务管理功能
- 用户认证和权限控制
- 分类管理
- 仪表板统计
