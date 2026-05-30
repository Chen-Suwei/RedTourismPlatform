@echo off
chcp 65001 >nul
REM ============================================
REM 恢复本地开发配置
REM 将 config/local/ 中的真实配置恢复到工作目录
REM ============================================

set "PROJECT=%~dp0.."

echo ╔═══════════════════════════════════════╗
echo ║   星火之旅 - 本地配置恢复工具         ║
echo ╚═══════════════════════════════════════╝

if not exist "%PROJECT%\config\local\application.yml" (
    echo ❌ 未找到备份配置 (config/local/ 为空)
    echo   请手动配置 springboot/src/main/resources/application.yml
    exit /b 1
)

echo [1/3] 恢复 application.yml...
copy /y "%PROJECT%\config\local\application.yml" "%PROJECT%\springboot\src\main\resources\application.yml" >nul
echo   ✅ 已恢复

echo [2/3] 恢复 application-docker.yml...
copy /y "%PROJECT%\config\local\application-docker.yml" "%PROJECT%\springboot\src\main\resources\application-docker.yml" >nul
echo   ✅ 已恢复

echo [3/3] 恢复 amap.js...
copy /y "%PROJECT%\config\local\amap.js" "%PROJECT%\vue\src\config\amap.js" >nul
echo   ✅ 已恢复

echo.
echo 🎉 本地开发配置已恢复！
echo 修改后的配置文件不会被 Git 追踪（已在 .gitignore 中排除）
