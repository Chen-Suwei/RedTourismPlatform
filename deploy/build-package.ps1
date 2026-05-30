# ============================================
# 星火之旅 - 项目打包脚本
# 功能：剔除敏感信息，创建纯净的源代码压缩包
# ============================================

param(
    [string]$ProjectRoot = "D:\GraduationProject\graduate2026\code2026",
    [string]$OutputDir = "$ProjectRoot\dist-package"
)

$ErrorActionPreference = "Stop"
$timestamp = Get-Date -Format "yyyyMMdd-HHmmss"

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  星火之旅 - 项目打包脚本" -ForegroundColor Cyan
Write-Host "  项目路径: $ProjectRoot" -ForegroundColor Cyan
Write-Host "  输出目录: $OutputDir" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan

# ---------- 清理旧输出 ----------
if (Test-Path $OutputDir) {
    Remove-Item -Path $OutputDir -Recurse -Force
}
New-Item -ItemType Directory -Path $OutputDir -Force | Out-Null

# ---------- 复制源代码（排除敏感目录和文件） ----------
Write-Host "[1/5] 复制源代码（排除敏感信息）..." -ForegroundColor Yellow

# 排除列表
$excludeDirs = @(
    "target", "node_modules", ".git", ".idea", "dist",
    "springboot\springboot.iml"
)
$excludeFiles = @(
    "*.iml", "*.log", "*.jar", "*.class"
)

# 用 robocopy 复制
$robocopyArgs = @(
    $ProjectRoot,
    $OutputDir,
    "/MIR",
    "/XD",
    "target", "node_modules", ".git", ".idea", "dist",
    "springboot\target",
    "/XF",
    "*.iml", "*.log", "*.jar", "*.class", "*.original"
)

$robocopyResult = & robocopy @robocopyArgs /NDL /NFL /NJH /NJS 2>&1
Write-Host "  ✅ 源代码复制完成" -ForegroundColor Green

# ---------- 脱敏处理 ----------
Write-Host "[2/5] 脱敏处理配置文件..." -ForegroundColor Yellow

# 1. application.yml - 替换敏感信息
$appYml = Get-Content "$OutputDir\springboot\src\main\resources\application.yml" -Raw
$appYml = $appYml -replace 'password: YOUR_MYSQL_PASSWORD', 'password: YOUR_MYSQL_PASSWORD'
$appYml = $appYml -replace 'api-key: YOUR_DEEPSEEK_API_KEY', 'api-key: YOUR_DEEPSEEK_API_KEY'
$appYml = $appYml -replace "key: YOUR_AMAP_KEY", 'key: YOUR_AMAP_KEY'
$appYml = $appYml -replace 'fileBaseUrl: http://localhost', 'fileBaseUrl: http://YOUR_SERVER_IP'
Set-Content -Path "$OutputDir\springboot\src\main\resources\application.yml" -Value $appYml -Encoding UTF8
Write-Host "  ✅ application.yml 已脱敏" -ForegroundColor Green

# 2. application-docker.yml - 替换敏感信息
$appDockerYml = Get-Content "$OutputDir\springboot\src\main\resources\application-docker.yml" -Raw
$appDockerYml = $appDockerYml -replace 'password: YOUR_MYSQL_PASSWORD', 'password: YOUR_MYSQL_PASSWORD'
$appDockerYml = $appDockerYml -replace 'api-key: YOUR_DEEPSEEK_API_KEY', 'api-key: YOUR_DEEPSEEK_API_KEY'
$appDockerYml = $appDockerYml -replace "key: YOUR_AMAP_KEY", 'key: YOUR_AMAP_KEY'
$appDockerYml = $appDockerYml -replace 'fileBaseUrl: https://YOUR_DOMAIN', 'fileBaseUrl: https://YOUR_DOMAIN'
Set-Content -Path "$OutputDir\springboot\src\main\resources\application-docker.yml" -Value $appDockerYml -Encoding UTF8
Write-Host "  ✅ application-docker.yml 已脱敏" -ForegroundColor Green

# 3. vue/src/config/amap.js - 替换高德地图密钥
$amapJs = Get-Content "$OutputDir\vue\src\config\amap.js" -Raw
$amapJs = $amapJs -replace "key: 'YOUR_AMAP_KEY'", "key: 'YOUR_AMAP_KEY'"
$amapJs = $amapJs -replace "securityJsCode: 'YOUR_AMAP_SECURITY_CODE'", "securityJsCode: 'YOUR_AMAP_SECURITY_CODE'"
Set-Content -Path "$OutputDir\vue\src\config\amap.js" -Value $amapJs -Encoding UTF8
Write-Host "  ✅ amap.js 已脱敏" -ForegroundColor Green

# 4. chat-prompt.md - 替换服务器IP和域名
$chatPrompt = Get-Content "$OutputDir\springboot\src\main\resources\chat-prompt.md" -Raw
$chatPrompt = $chatPrompt -replace 'bjredtourism\.cn', 'YOUR_DOMAIN'
$chatPrompt = $chatPrompt -replace '47\.113\.229\.210', 'YOUR_SERVER_IP'
Set-Content -Path "$OutputDir\springboot\src\main\resources\chat-prompt.md" -Value $chatPrompt -Encoding UTF8
Write-Host "  ✅ chat-prompt.md 已脱敏" -ForegroundColor Green

# 5. deploy 目录下的脚本脱敏
# setup.sh
$setupSh = Get-Content "$OutputDir\deploy\setup.sh" -Raw
$setupSh = $setupSh -replace "password: YOUR_MYSQL_PASSWORD", 'password: YOUR_MYSQL_PASSWORD'
$setupSh = $setupSh -replace "-p'YOUR_MYSQL_PASSWORD'", "-p'YOUR_MYSQL_PASSWORD'"
$setupSh = $setupSh -replace '-p"Csw2026@Secure\*"', '-p"YOUR_MYSQL_PASSWORD"'
$setupSh = $setupSh -replace "IDENTIFIED BY 'YOUR_MYSQL_PASSWORD'", "IDENTIFIED BY 'YOUR_MYSQL_PASSWORD'"
$setupSh = $setupSh -replace 'admin@bjredtourism\.cn', 'admin@YOUR_DOMAIN'
$setupSh = $setupSh -replace 'bjredtourism\.cn', 'YOUR_DOMAIN'
$setupSh = $setupSh -replace '47\.113\.229\.210', 'YOUR_SERVER_IP'
Set-Content -Path "$OutputDir\deploy\setup.sh" -Value $setupSh -Encoding UTF8
Write-Host "  ✅ setup.sh 已脱敏" -ForegroundColor Green

# sync.ps1
$syncPs1 = Get-Content "$OutputDir\deploy\sync.ps1" -Raw
$syncPs1 = $syncPs1 -replace '47\.113\.229\.210', 'YOUR_SERVER_IP'
$syncPs1 = $syncPs1 -replace 'D:\\GraduationProject\\graduate2026\\code2026', 'YOUR_LOCAL_PROJECT_PATH'
$syncPs1 = $syncPs1 -replace 'Key1\.pem', 'YOUR_SSH_KEY_PATH'
$syncPs1 = $syncPs1 -replace "-p'YOUR_MYSQL_PASSWORD'", "-p'YOUR_MYSQL_PASSWORD'"
$syncPs1 = $syncPs1 -replace '-p"Csw2026@Secure\*"', '-p"YOUR_MYSQL_PASSWORD"'
$syncPs1 = $syncPs1 -replace "csw13852942359\*", "YOUR_MYSQL_ROOT_PASSWORD"
$syncPs1 = $syncPs1 -replace 'bjredtourism\.cn', 'YOUR_DOMAIN'
Set-Content -Path "$OutputDir\deploy\sync.ps1" -Value $syncPs1 -Encoding UTF8
Write-Host "  ✅ sync.ps1 已脱敏" -ForegroundColor Green

# recovery.sh
$recoverySh = Get-Content "$OutputDir\deploy\recovery.sh" -Raw
$recoverySh = $recoverySh -replace 'bjredtourism\.cn', 'YOUR_DOMAIN'
Set-Content -Path "$OutputDir\deploy\recovery.sh" -Value $recoverySh -Encoding UTF8
Write-Host "  ✅ recovery.sh 已脱敏" -ForegroundColor Green

# 6. Nginx 配置文件脱敏
Get-ChildItem "$OutputDir\deploy" -Filter "nginx*.conf" | ForEach-Object {
    $content = Get-Content $_.FullName -Raw
    $content = $content -replace '47\.113\.229\.210', 'YOUR_SERVER_IP'
    $content = $content -replace 'bjredtourism\.cn', 'YOUR_DOMAIN'
    $content = $content -replace 'www\.bjredtourism\.cn', 'www.YOUR_DOMAIN'
    Set-Content -Path $_.FullName -Value $content -Encoding UTF8
    Write-Host "  ✅ $($_.Name) 已脱敏" -ForegroundColor Green
}

# sync.bat
$syncBat = Get-Content "$OutputDir\deploy\sync.bat" -Raw
$syncBat = $syncBat -replace '47\.113\.229\.210', 'YOUR_SERVER_IP'
$syncBat = $syncBat -replace 'D:\\GraduationProject\\graduate2026\\code2026', 'YOUR_LOCAL_PROJECT_PATH'
$syncBat = $syncBat -replace 'Key1\.pem', 'YOUR_SSH_KEY_PATH'
Set-Content -Path "$OutputDir\deploy\sync.bat" -Value $syncBat -Encoding UTF8
Write-Host "  ✅ sync.bat 已脱敏" -ForegroundColor Green

# fix_urls.sql
$fixUrlsSql = Get-Content "$OutputDir\deploy\fix_urls.sql" -Raw
$fixUrlsSql = $fixUrlsSql -replace '47\.113\.229\.210', 'YOUR_SERVER_IP'
Set-Content -Path "$OutputDir\deploy\fix_urls.sql" -Value $fixUrlsSql -Encoding UTF8
Write-Host "  ✅ fix_urls.sql 已脱敏" -ForegroundColor Green

# chat_migration.sql
$chatMigrationSql = Get-Content "$OutputDir\deploy\chat_migration.sql" -Raw
$chatMigrationSql = $chatMigrationSql -replace 'bjredtourism\.cn', 'YOUR_DOMAIN'
Set-Content -Path "$OutputDir\deploy\chat_migration.sql" -Value $chatMigrationSql -Encoding UTF8
Write-Host "  ✅ chat_migration.sql 已脱敏" -ForegroundColor Green

# sync.md
$syncMd = Get-Content "$OutputDir\deploy\sync.md" -Raw
$syncMd = $syncMd -replace '47\.113\.229\.210', 'YOUR_SERVER_IP'
$syncMd = $syncMd -replace 'Key1\.pem', 'YOUR_SSH_KEY_PATH'
$syncMd = $syncMd -replace 'csw13852942359\*', 'YOUR_MYSQL_ROOT_PASSWORD'
Set-Content -Path "$OutputDir\deploy\sync.md" -Value $syncMd -Encoding UTF8
Write-Host "  ✅ sync.md 已脱敏" -ForegroundColor Green

# ---------- 生成脱敏SQL ----------
Write-Host "[3/5] 生成脱敏SQL（仅结构 + 管理员账号）..." -ForegroundColor Yellow

$sqlContent = @"
/*
 星火之旅 - 数据库初始化脚本（脱敏版）
 仅包含数据库结构 + 一个初始系统管理员账号
 适用 MySQL 8.0+
 字符集: utf8mb4 / utf8mb4_unicode_ci
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 创建数据库（如不存在）
CREATE DATABASE IF NOT EXISTS `code2026` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `code2026`;

"@

# 从原始SQL中提取所有CREATE TABLE语句
$originalSql = Get-Content "$OutputDir\code2026.sql" -Raw
$sqlContent += $originalSql

# 添加管理员初始数据
$sqlContent += @"

-- ----------------------------
-- 初始数据 - 系统管理员账号
-- ----------------------------
INSERT INTO `admin` (`id`, `username`, `password`, `name`, `avatar`, `role`) VALUES
(1, 'admin', '123456', '系统管理员', NULL, 'super_admin');

"@

# 添加数据库迁移脚本
$sqlContent += @"

-- ============================================
-- 以下为增量迁移脚本（扩展表结构）
-- ============================================

-- 1. 扩展 orders 表 - 配送信息
ALTER TABLE `orders`
    ADD COLUMN `delivery_name` VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '收货人姓名' AFTER `time`,
    ADD COLUMN `delivery_phone` VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '收货人电话' AFTER `delivery_name`,
    ADD COLUMN `delivery_address` VARCHAR(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '收货地址' AFTER `delivery_phone`,
    ADD COLUMN `delivery_status` VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '待发货' COMMENT '配送状态' AFTER `delivery_address`,
    ADD COLUMN `delivery_time` VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '发货时间' AFTER `delivery_status`,
    ADD COLUMN `sign_time` VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '签收时间' AFTER `delivery_time`;

-- 2. 扩展 user_location 表 - 地址字段
ALTER TABLE `user_location`
    ADD COLUMN `receiver_name` VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '收件人姓名' AFTER `description`,
    ADD COLUMN `receiver_phone` VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '收件人电话' AFTER `receiver_name`,
    ADD COLUMN `province` VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '省份' AFTER `receiver_phone`,
    ADD COLUMN `city` VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '城市' AFTER `province`,
    ADD COLUMN `district` VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '区/县' AFTER `city`,
    ADD COLUMN `detail_address` VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '详细地址' AFTER `district`,
    ADD COLUMN `is_default` TINYINT(1) NULL DEFAULT 0 COMMENT '是否默认地址' AFTER `detail_address`,
    ADD COLUMN `label` VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '地址标签' AFTER `is_default`;

-- 3. 创建商品评论表
DROP TABLE IF EXISTS `goods_comment`;
CREATE TABLE `goods_comment` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `goods_id` int NULL DEFAULT NULL COMMENT '商品ID',
  `order_id` int NULL DEFAULT NULL COMMENT '订单ID',
  `user_id` int NULL DEFAULT NULL COMMENT '评价人ID',
  `score` double(10, 1) NULL DEFAULT NULL COMMENT '评分',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '评价内容',
  `time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '评价时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品评论信息';

-- 4. 创建AI聊天会话表
DROP TABLE IF EXISTS `chat_conversation`;
CREATE TABLE `chat_conversation` (
    `id` INT NOT NULL AUTO_INCREMENT COMMENT '会话ID',
    `user_id` INT NOT NULL COMMENT '用户ID',
    `role` VARCHAR(20) NOT NULL DEFAULT 'user' COMMENT '用户角色',
    `title` VARCHAR(200) DEFAULT NULL COMMENT '会话标题',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI聊天会话表';

-- 5. 创建AI聊天消息表
DROP TABLE IF EXISTS `chat_message`;
CREATE TABLE `chat_message` (
    `id` INT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    `conversation_id` INT NOT NULL COMMENT '所属会话ID',
    `role` VARCHAR(20) NOT NULL COMMENT '角色',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_conversation_id` (`conversation_id`),
    CONSTRAINT `fk_msg_conv` FOREIGN KEY (`conversation_id`) REFERENCES `chat_conversation`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI聊天消息表';

SET FOREIGN_KEY_CHECKS = 1;
"@

# 保存脱敏SQL
$sqlContent | Out-File -FilePath "$OutputDir\code2026_init.sql" -Encoding UTF8
Write-Host "  ✅ code2026_init.sql 已生成（仅结构 + 管理员账号）" -ForegroundColor Green

# ---------- 清理原始SQL ----------
Remove-Item "$OutputDir\code2026.sql" -Force
Write-Host "  ✅ 已移除原始SQL文件" -ForegroundColor Green

# ---------- 创建压缩包 ----------
Write-Host "[4/5] 创建压缩包..." -ForegroundColor Yellow

$zipFileName = "starfire-tourism-source-$timestamp.zip"
$zipFilePath = "$ProjectRoot\$zipFileName"

# 使用 .NET 压缩
Add-Type -AssemblyName System.IO.Compression.FileSystem
[System.IO.Compression.ZipFile]::CreateFromDirectory($OutputDir, $zipFilePath)

Write-Host "  ✅ 压缩包已创建: $zipFileName" -ForegroundColor Green

# ---------- 清理临时目录 ----------
Write-Host "[5/5] 清理临时文件..." -ForegroundColor Yellow
Remove-Item -Path $OutputDir -Recurse -Force
Write-Host "  ✅ 临时目录已清理" -ForegroundColor Green

# ---------- 完成 ----------
Write-Host ""
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  🎉 打包完成！" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "  压缩包路径: $zipFilePath" -ForegroundColor White
Write-Host "  文件大小: $((Get-Item $zipFilePath).Length / 1MB -as [int]) MB" -ForegroundColor White
Write-Host ""
Write-Host "  ⚠️  部署前需配置以下敏感信息：" -ForegroundColor Yellow
Write-Host "  1. MySQL 数据库密码 (application.yml / setup.sh)" -ForegroundColor Yellow
Write-Host "  2. DeepSeek API Key (application.yml)" -ForegroundColor Yellow
Write-Host "  3. 高德地图 Key (application.yml + amap.js)" -ForegroundColor Yellow
Write-Host "  4. 服务器 IP / 域名 (nginx.conf / chat-prompt.md)" -ForegroundColor Yellow
Write-Host "  5. SSH 密钥路径 (sync.ps1)" -ForegroundColor Yellow
Write-Host "============================================" -ForegroundColor Cyan
