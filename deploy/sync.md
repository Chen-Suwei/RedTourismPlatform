# 本地 ↔ 云端同步机制

## 概述

为了方便开发调试，建立了本地项目与阿里云服务器之间的同步机制，支持按需同步前端、后端、数据库或上传文件。

## 前置要求

| 工具 | 说明 |
|------|------|
| SSH 密钥 | `YOUR_SSH_KEY_PATH`（项目根目录） |
| 服务器 | `root@YOUR_SERVER_IP` |
| 本地 MySQL | 可访问，root 密码 `YOUR_MYSQL_ROOT_PASSWORD` |

## 同步脚本

在项目根目录执行 `deploy\sync.ps1`：

### 同步前端

```powershell
.\deploy\sync.ps1 frontend
```

流程：
1. 在本地执行 `npm run build` 构建 Vue 项目
2. 将 `dist/` 目录通过 SCP 上传到服务器
3. Nginx 自动加载新文件（不需要重启）

> 浏览器需要 `Ctrl+Shift+R` 强制刷新清除缓存

### 同步后端

```powershell
.\deploy\sync.ps1 backend
```

流程：
1. 将 `springboot/` 源码（含 pom.xml）通过 SCP 上传到服务器
2. 在服务器上用 `docker compose build backend` 重新构建 Docker 镜像
3. 重启后端容器
4. 自动验证后端是否启动成功（等待 10 秒后检查端口）

> 注意：Maven 构建在服务器上执行（约 2-5 分钟），如需修改 Java 代码后快速验证，请使用此命令

### 同步数据库

```powershell
.\deploy\sync.ps1 db
```

流程：
1. 用 `mysqldump` 导出本地 `code2026` 数据库
2. 将 SQL 文件上传到服务器
3. 导入到服务器的 MySQL
4. 自动修复所有图片 URL（`localhost:9090` → `YOUR_SERVER_IP`）

> ⚠️ 此操作会**覆盖**服务器数据库，请谨慎使用

### 同步上传文件

```powershell
.\deploy\sync.ps1 files
```

将本地的 `files/` 目录（用户上传的图片等）同步到服务器的 Docker 卷中。

### 全量同步

```powershell
.\deploy\sync.ps1 all
```

依次执行：前端 → 后端 → 文件 → 数据库

## 开发工作流建议

### 日常前端开发

```
修改 Vue 代码 → .\deploy\sync.ps1 frontend → Ctrl+Shift+R 验证
```

### 后端开发

```
修改 Java 代码 → .\deploy\sync.ps1 backend → 等待构建完成 → 验证 API
```

### 数据修改

```
本地操作数据库 → .\deploy\sync.ps1 db
```

### 增删图片

```
添加图片到 files/ → .\deploy\sync.ps1 files
```

## 手动操作（SSH 到服务器）

### 查看后端日志

```bash
cd /opt/bjredtourism/deploy && docker compose logs -f backend
```

### 仅重启后端（不重新构建）

```bash
cd /opt/bjredtourism/deploy && docker compose restart backend
```

### 手动构建后端

```bash
cd /opt/bjredtourism/deploy && docker compose build backend && docker compose up -d backend
```
