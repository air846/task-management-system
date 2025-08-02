# 任务管理系统故障排除指南

## 🔍 常见问题及解决方案

### 1. 数据库连接问题

#### 问题：`Access denied for user 'root'@'localhost'`

**原因**：MySQL用户密码不正确

**解决方案**：
```bash
# 方案1：重置MySQL root密码
mysql -u root -p
ALTER USER 'root'@'localhost' IDENTIFIED BY '123456';
FLUSH PRIVILEGES;

# 方案2：修改应用配置
# 编辑 backend/src/main/resources/application.yml
# 将password改为您的实际密码
```

#### 问题：`Unknown database 'task_management'`

**解决方案**：
```sql
-- 创建数据库
CREATE DATABASE task_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 或运行初始化脚本
mysql -u root -p < database/init.sql
```

#### 问题：MySQL服务未启动

**解决方案**：
```bash
# Windows
net start mysql
# 或
net start mysql80

# 检查服务状态
sc query mysql
```

### 2. Hibernate配置问题

#### 问题：`MySQL8Dialect has been deprecated`

**已修复**：更新为 `org.hibernate.dialect.MySQLDialect`

#### 问题：表结构不匹配

**解决方案**：
```yaml
# 在application.yml中设置
spring:
  jpa:
    hibernate:
      ddl-auto: update  # 自动更新表结构
```

### 3. Redis连接问题

#### 问题：Redis连接失败

**解决方案**：
```bash
# 启动Redis服务
redis-server

# 测试连接
redis-cli ping
```

### 4. 端口占用问题

#### 问题：端口8080已被占用

**解决方案**：
```bash
# 查找占用进程
netstat -ano | findstr :8080

# 结束进程
taskkill /PID <进程ID> /F

# 或修改端口
# 在application.yml中修改server.port
```

### 5. 前端问题

#### 问题：前端无法连接后端

**解决方案**：
1. 确认后端服务已启动（http://localhost:8080）
2. 检查代理配置（vite.config.js）
3. 确认CORS配置正确

#### 问题：npm install失败

**解决方案**：
```bash
# 清理缓存
npm cache clean --force

# 删除node_modules重新安装
rm -rf node_modules package-lock.json
npm install

# 使用淘宝镜像
npm install --registry https://registry.npm.taobao.org
```

## 🛠️ 诊断工具

### 1. 环境检查
```bash
# 运行环境检查脚本
check-environment.bat
```

### 2. 数据库诊断
```bash
# 运行数据库诊断脚本
diagnose-database.bat
```

### 3. 健康检查
```bash
# 访问健康检查接口
curl http://localhost:8080/api/health
```

## 📋 启动检查清单

### 启动前检查
- [ ] Java 17+ 已安装
- [ ] Maven 3.6+ 已安装
- [ ] MySQL服务正在运行
- [ ] Redis服务正在运行
- [ ] task_management数据库已创建
- [ ] MySQL用户密码正确（root/123456）

### 启动步骤
1. **启动MySQL和Redis服务**
2. **启动后端服务**
   ```bash
   cd backend
   mvn spring-boot:run
   ```
3. **启动前端服务**
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

### 验证步骤
- [ ] 后端健康检查：http://localhost:8080/api/health
- [ ] 前端页面访问：http://localhost:3000
- [ ] 登录功能测试：admin/admin123

## 🔧 配置文件说明

### application.yml
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/task_management?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&createDatabaseIfNotExist=true
    username: root
    password: 123456  # 修改为您的MySQL密码
```

### application-dev.yml
开发环境专用配置，包含更详细的日志和调试信息。

## 📞 获取帮助

### 日志查看
- **后端日志**：控制台输出
- **前端日志**：浏览器开发者工具Console
- **MySQL日志**：MySQL错误日志文件

### 常用命令
```bash
# 查看Java版本
java -version

# 查看Maven版本
mvn -version

# 查看MySQL状态
mysql -u root -p -e "SELECT VERSION();"

# 查看Redis状态
redis-cli info server

# 查看端口占用
netstat -ano | findstr :8080
netstat -ano | findstr :3306
```

### 重置环境
如果问题严重，可以重置整个环境：

1. **停止所有服务**
2. **删除数据库**
   ```sql
   DROP DATABASE IF EXISTS task_management;
   ```
3. **重新运行初始化脚本**
   ```bash
   mysql -u root -p < database/init.sql
   ```
4. **重新启动应用**

## 📝 问题报告

如果问题仍未解决，请提供以下信息：
- 操作系统版本
- Java版本
- MySQL版本
- 完整的错误日志
- 已尝试的解决方案
