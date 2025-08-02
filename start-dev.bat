@echo off
echo ========================================
echo 任务管理系统开发环境启动脚本
echo ========================================

echo.
echo 1. 检查Java环境...
java -version
if %errorlevel% neq 0 (
    echo 错误: 未找到Java环境，请确保已安装Java 17+
    pause
    exit /b 1
)

echo.
echo 2. 检查Node.js环境...
node --version
if %errorlevel% neq 0 (
    echo 错误: 未找到Node.js环境，请确保已安装Node.js 16+
    pause
    exit /b 1
)

echo.
echo 3. 检查MySQL服务...
mysql --version
if %errorlevel% neq 0 (
    echo 警告: 未找到MySQL命令，请确保MySQL服务正在运行
)

echo.
echo 4. 检查Redis服务...
redis-cli --version
if %errorlevel% neq 0 (
    echo 警告: 未找到Redis命令，请确保Redis服务正在运行
)

echo.
echo ========================================
echo 选择启动模式:
echo 1. 启动后端服务 (Spring Boot)
echo 2. 启动前端服务 (Vue.js)
echo 3. 同时启动前后端服务
echo 4. 退出
echo ========================================

set /p choice=请输入选择 (1-4):

if "%choice%"=="1" goto start_backend
if "%choice%"=="2" goto start_frontend
if "%choice%"=="3" goto start_both
if "%choice%"=="4" goto exit
goto invalid_choice

:start_backend
echo.
echo 启动后端服务...
cd backend
mvn spring-boot:run
goto end

:start_frontend
echo.
echo 启动前端服务...
cd frontend
npm install
npm run dev
goto end

:start_both
echo.
echo 同时启动前后端服务...
echo 启动后端服务...
start "Backend" cmd /c "cd backend && mvn spring-boot:run"
timeout /t 10
echo 启动前端服务...
cd frontend
npm install
npm run dev
goto end

:invalid_choice
echo 无效选择，请重新运行脚本
pause
goto end

:exit
echo 退出脚本
goto end

:end
pause
