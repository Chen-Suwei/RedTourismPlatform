@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

REM ============================================
REM 本地 ↔ 云端同步脚本 (批处理)
REM 星火之旅 - YOUR_DOMAIN
REM ============================================

set "KEY=YOUR_LOCAL_PROJECT_PATH\YOUR_SSH_KEY_PATH"
set "HOST=root@YOUR_SERVER_IP"
set "SSH=C:\Windows\System32\OpenSSH\ssh.exe -i "%KEY%" -o StrictHostKeyChecking=no"
set "SCP=C:\Windows\System32\OpenSSH\scp.exe -i "%KEY%" -o StrictHostKeyChecking=no"
set "PROJECT=YOUR_LOCAL_PROJECT_PATH"
set "REMOTE=/opt/bjredtourism"
set "TARGET=%1"

if "%TARGET%"=="" set TARGET=help

echo ╔═══════════════════════════════════════╗
echo ║   星火之旅 - 本地↔云端同步工具        ║
echo ╚═══════════════════════════════════════╝

echo [%time:~0,5%] 🔌 检查服务器连接...
%SSH% %HOST% "echo connected" >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo [%time:~0,5%] ❌ 无法连接到服务器，请检查网络和密钥
    exit /b 1
)
echo [%time:~0,5%] ✅ 服务器连接正常
echo.

if /i "%TARGET%"=="frontend" goto :sync_frontend
if /i "%TARGET%"=="backend" goto :sync_backend
if /i "%TARGET%"=="db" goto :sync_db
if /i "%TARGET%"=="files" goto :sync_files
if /i "%TARGET%"=="all" goto :sync_all
goto :help

REM ============================================
:sync_frontend
echo [%time:~0,5%] 🔨 构建前端...
cd /d "%PROJECT%\vue"
call npm run build
if %ERRORLEVEL% neq 0 (
    echo [%time:~0,5%] ❌ 前端构建失败
    exit /b 1
)
echo [%time:~0,5%] ✅ 前端构建成功

echo [%time:~0,5%] 📤 上传前端文件到服务器...
%SSH% %HOST% "rm -rf /var/www/bjredtourism/frontend/dist" >nul 2>&1
%SCP% -r "%PROJECT%\vue\dist" %HOST%:/var/www/bjredtourism/frontend/
echo [%time:~0,5%] ✅ 前端部署完成！请在浏览器 Ctrl+Shift+R 强制刷新
goto :end

REM ============================================
:sync_backend
echo [%time:~0,5%] 📤 上传后端源码到服务器...
%SSH% %HOST% "mkdir -p %REMOTE%/springboot/src" >nul 2>&1
%SCP% "%PROJECT%\springboot\pom.xml" %HOST%:%REMOTE%/springboot/
%SCP% "%PROJECT%\springboot\Dockerfile" %HOST%:%REMOTE%/springboot/
%SCP% -r "%PROJECT%\springboot\src" %HOST%:%REMOTE%/springboot/
echo [%time:~0,5%] ✅ 源码上传成功

echo [%time:~0,5%] 🔨 在服务器上重新构建后端镜像...
%SSH% %HOST% "cd %REMOTE%/deploy && docker compose build backend 2>&1"
echo [%time:~0,5%] ✅ 后端镜像构建完成

echo [%time:~0,5%] 🔄 重启后端容器...
%SSH% %HOST% "cd %REMOTE%/deploy && docker compose up -d backend 2>&1" >nul 2>&1

echo [%time:~0,5%] ⏳ 等待后端启动...
timeout /t 10 /nobreak >nul

%SSH% %HOST% "curl -s -o /dev/null -w '%%{http_code}' http://localhost:9090/" > "%TEMP%\backend_check.txt" 2>&1
set /p BACKEND_CHECK=<"%TEMP%\backend_check.txt"
if "%BACKEND_CHECK%"=="200" (
    echo [%time:~0,5%] ✅ 后端启动成功！
) else (
    echo [%time:~0,5%] ⚠️ 后端状态码: %BACKEND_CHECK%，请手动检查: docker compose logs backend
)
goto :end

REM ============================================
:sync_db
echo [%time:~0,5%] � 执行数据库迁移脚本...
mysql -u root -p"csw13852942359*" code2026 < "%PROJECT%\deploy\migration.sql" 2>&1
if %ERRORLEVEL% equ 0 (
    echo [%time:~0,5%] ✅ 数据库迁移成功
) else (
    echo [%time:~0,5%] ⚠️ 迁移可能存在重复执行，继续同步...
)

echo [%time:~0,5%] �💾 导出本地数据库...
mysqldump -u root -p"csw13852942359*" --databases code2026 --skip-lock-tables --single-transaction -r "%PROJECT%\code2026_sync.sql" 2>&1
if %ERRORLEVEL% neq 0 (
    echo [%time:~0,5%] ❌ 数据库导出失败
    exit /b 1
)
echo [%time:~0,5%] ✅ 本地数据库已导出

echo [%time:~0,5%] 📤 上传 SQL 文件到服务器...
%SCP% "%PROJECT%\code2026_sync.sql" %HOST%:%REMOTE%/code2026_sync.sql

echo [%time:~0,5%] 📥 导入到服务器数据库...
%SSH% %HOST% "mysql -u code2026_user -p'YOUR_MYSQL_PASSWORD' code2026 < %REMOTE%/code2026_sync.sql 2>&1"
if %ERRORLEVEL% equ 0 (
    echo [%time:~0,5%] ✅ 数据库同步完成！
    echo [%time:~0,5%] 🔧 修复图片 URL...
    %SSH% %HOST% "mysql -u code2026_user -p'YOUR_MYSQL_PASSWORD' code2026 < %REMOTE%/deploy/fix_urls.sql 2>&1"
    echo [%time:~0,5%] ✅ 图片 URL 已修复
    del "%PROJECT%\code2026_sync.sql" >nul 2>&1
) else (
    echo [%time:~0,5%] ❌ 数据库导入失败
)
goto :end

REM ============================================
:sync_files
echo [%time:~0,5%] 📤 上传本地文件到服务器 Docker 卷...
if not exist "%PROJECT%\files\" (
    echo [%time:~0,5%] ⚠️ 本地文件目录不存在
    exit /b 1
)
%SSH% %HOST% "mkdir -p %REMOTE%/uploads" >nul 2>&1
%SCP% -r "%PROJECT%\files\." %HOST%:%REMOTE%/uploads/
%SSH% %HOST% "cp -r %REMOTE%/uploads/* /var/lib/docker/volumes/deploy_bjredtourism-files/_data/ 2>&1" >nul 2>&1
%SSH% %HOST% "ls /var/lib/docker/volumes/deploy_bjredtourism-files/_data/ | wc -l" > "%TEMP%\file_count.txt" 2>&1
set /p FILE_COUNT=<"%TEMP%\file_count.txt"
echo [%time:~0,5%] ✅ 文件同步完成！服务器上共 %FILE_COUNT% 个文件
goto :end

REM ============================================
:sync_all
echo ========================================
echo   星火之旅 - 全量同步
echo ========================================
call :sync_frontend
call :sync_backend
call :sync_files
call :sync_db
echo ========================================
echo   全量同步完成！
echo ========================================
goto :end

REM ============================================
:help
echo.
echo 使用方法:
echo   deploy\sync.bat frontend   - 构建前端并上传
echo   deploy\sync.bat backend    - 上传后端源码并重启
echo   deploy\sync.bat db         - 同步本地数据库到服务器
echo   deploy\sync.bat files      - 同步上传的文件
echo   deploy\sync.bat all        - 同步全部
echo.
goto :end

:end
echo.
