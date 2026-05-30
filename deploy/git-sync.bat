@echo off
chcp 65001 >nul
REM ============================================
REM Git 自动同步脚本
REM 星火之旅 → GitHub (RedTourismPlatform)
REM 用法:
REM   deploy\git-sync          # 交互式提交
REM   deploy\git-sync "提交信息"  # 快速提交
REM ============================================

set "PROJECT=%~dp0.."
set "BRANCH=main"
set "REMOTE=origin"

cd /d "%PROJECT%"

REM 检查是否有未提交的更改
git status --porcelain >nul 2>&1
if errorlevel 1 (
    echo [%time:~0,5%] ❌ Git 仓库未初始化，请先运行: git init
    exit /b 1
)

REM 生成提交信息
set "COMMIT_MSG=%~1"
if "%COMMIT_MSG%"=="" (
    set /p COMMIT_MSG="请输入提交信息: "
    if "%COMMIT_MSG%"=="" set COMMIT_MSG=chore: 日常更新 %date%
)

echo [%time:~0,5%] 📦 添加更改...
git add -A

echo [%time:~0,5%] 💬 提交: %COMMIT_MSG%
git commit -m "%COMMIT_MSG%"
if errorlevel 1 (
    echo [%time:~0,5%] ℹ️  没有新更改需要提交
    exit /b 0
)

echo [%time:~0,5%] 📤 推送到 GitHub (%BRANCH%)...
git push %REMOTE% %BRANCH%
if errorlevel 1 (
    echo [%time:~0,5%] ❌ 推送失败
    echo   可能原因:
    echo   1. GitHub 认证未配置 — 请先登录 GitHub
    echo   2. 网络连接问题
    exit /b 1
)

echo [%time:~0,5%] ✅ 同步完成！https://github.com/Chen-Suwei/RedTourismPlatform
