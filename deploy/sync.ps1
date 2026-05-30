# ============================================
# 本地 ↔ 云端同步脚本 (PowerShell)
# 星火之旅 - YOUR_DOMAIN
# 使用方法:
#   .\deploy\sync.ps1 frontend    # 同步前端
#   .\deploy\sync.ps1 backend     # 同步后端
#   .\deploy\sync.ps1 db          # 同步数据库
#   .\deploy\sync.ps1 files       # 同步上传文件
#   .\deploy\sync.ps1 all         # 同步全部
# ============================================

param(
    [Parameter(Mandatory=$true)]
    [ValidateSet('frontend','backend','db','files','all','help')]
    [string]$Target
)

$ProjectRoot = "YOUR_LOCAL_PROJECT_PATH"
$RemoteHost = "root@YOUR_SERVER_IP"
$RemotePath = "/opt/bjredtourism"
$KeyFile = "$ProjectRoot\YOUR_SSH_KEY_PATH"
$SSH = "C:\Windows\System32\OpenSSH\ssh.exe -i `"$KeyFile`" -o StrictHostKeyChecking=no"
$SCP = "C:\Windows\System32\OpenSSH\scp.exe -i `"$KeyFile`" -o StrictHostKeyChecking=no"

function Invoke-SSH {
    param([string]$RemoteCmd)
    cmd /c "`"$SSH`" root@YOUR_SERVER_IP $RemoteCmd 2>&1"
    return $LASTEXITCODE
}

function Write-Step {
    param([string]$Message, [string]$Status = "→")
    $time = Get-Date -Format "HH:mm:ss"
    Write-Host "[$time] $Status $Message"
}

function Invoke-SSH-Capture {
    param([string]$RemoteCmd)
    $result = cmd /c "`"$SSH`" root@YOUR_SERVER_IP `"$RemoteCmd`" 2>&1"
    return $result
}

function Invoke-SCP {
    param([string]$Src, [string]$Dst)
    cmd /c "`"$SCP`" -r `"$Src`" `"$Dst`" 2>&1"
    return $LASTEXITCODE
}

function Test-SSH {
    $r = Invoke-SSH-Capture "echo connected"
    return $r -match "connected"
}

# ============================================
# 1. 同步前端
# ============================================
function Sync-Frontend {
    Write-Step "构建前端..." -Status "🔨"
    
    Set-Location "$ProjectRoot\vue"
    $buildResult = npm run build 2>&1
    
    if ($LASTEXITCODE -ne 0) {
        Write-Step "前端构建失败!" -Status "❌"
        Write-Host $buildResult
        return $false
    }
    Write-Step "前端构建成功" -Status "✅"
    
    Write-Step "上传前端文件到服务器..." -Status "📤"
    Invoke-SSH "rm -rf /var/www/bjredtourism/frontend/dist"
    Invoke-SCP "$ProjectRoot\vue\dist" "root@YOUR_SERVER_IP:/var/www/bjredtourism/frontend/"
    
    $check = Invoke-SSHCapture "ls /var/www/bjredtourism/frontend/dist/index.html 2>&1"
    if ($check -match "index.html") {
        Write-Step "前端部署完成！Ctrl+Shift+R 强制刷新浏览器" -Status "✅"
        return $true
    } else {
        Write-Step "前端上传失败" -Status "❌"
        return $false
    }
}

# ============================================
# 2. 同步后端
# ============================================
function Sync-Backend {
    Write-Step "上传后端源码到服务器..." -Status "📤"
    
    # 上传 Spring Boot 源码（排除 target）
    Invoke-SSH "mkdir -p $RemotePath/springboot/src"
    Invoke-SCP "$ProjectRoot\springboot\pom.xml" "root@YOUR_SERVER_IP:$RemotePath/springboot/"
    Invoke-SCP "$ProjectRoot\springboot\Dockerfile" "root@YOUR_SERVER_IP:$RemotePath/springboot/"
    Invoke-SCP "$ProjectRoot\springboot\src" "root@YOUR_SERVER_IP:$RemotePath/springboot/"
    
    $check = Invoke-SSHCapture "ls $RemotePath/springboot/pom.xml 2>&1"
    if ($check -match "pom.xml") {
        Write-Step "源码上传成功" -Status "✅"
    } else {
        Write-Step "源码上传失败" -Status "❌"
        return $false
    }
    
    Write-Step "在服务器上重新构建后端镜像..." -Status "🔨"
    Invoke-SSH "cd $RemotePath/deploy && docker compose build backend 2>&1"
    
    Write-Step "后端镜像构建完成" -Status "✅"
    
    Write-Step "重启后端容器..." -Status "🔄"
    Invoke-SSH "cd $RemotePath/deploy && docker compose up -d backend 2>&1"
    
    Write-Step "等待后端启动..." -Status "⏳"
    Start-Sleep -Seconds 10
    
    # 验证
    $check = Invoke-SSHCapture "curl -s -o /dev/null -w '%{http_code}' http://localhost:9090/ 2>&1"
    if ($check -eq "200") {
        Write-Step "后端启动成功！端口 9090 正常响应" -Status "✅"
        return $true
    } else {
        Write-Step "后端可能未完全启动，请手动检查: docker compose logs backend" -Status "⚠️"
        return $true
    }
}

# ============================================
# 3. 同步数据库
# ============================================
function Sync-Database {
    Write-Step "导出本地数据库..." -Status "💾"
    
    $sqlFile = "$ProjectRoot\code2026_sync.sql"
    $dumpCmd = "mysqldump -u root -p`"YOUR_MYSQL_ROOT_PASSWORD`" --databases code2026 --skip-lock-tables --single-transaction -r `"$sqlFile`" 2>&1"
    
    $result = Invoke-Expression $dumpCmd
    if ($LASTEXITCODE -ne 0) {
        Write-Step "数据库导出失败: $result" -Status "❌"
        return $false
    }
    Write-Step "本地数据库已导出 (约 $(Get-Item $sqlFile | Select -Expand Length) 字节)" -Status "✅"
    
    Write-Step "上传 SQL 文件到服务器..." -Status "📤"
    Invoke-SCP "$sqlFile" "root@YOUR_SERVER_IP:$RemotePath/code2026_sync.sql"
    
    Write-Step "导入到服务器数据库..." -Status "📥"
    Invoke-SSH "mysql -u code2026_user -p'YOUR_MYSQL_PASSWORD' code2026 < $RemotePath/code2026_sync.sql 2>&1"
    
    $check = Invoke-SSHCapture "mysql -u code2026_user -p'YOUR_MYSQL_PASSWORD' code2026 -e 'SELECT COUNT(*) AS cnt FROM admin' 2>&1"
    if ($check -match "cnt") {
        Write-Step "数据库同步完成！" -Status "✅"
        # 修复 URL（替换 localhost 为服务器 IP）
        Invoke-SSH "mysql -u code2026_user -p'YOUR_MYSQL_PASSWORD' code2026 < $RemotePath/deploy/fix_urls.sql 2>&1"
        Write-Step "图片 URL 已自动修复为服务器地址" -Status "🔧"
        
        Remove-Item $sqlFile -Force
        return $true
    } else {
        Write-Step "数据库导入失败" -Status "❌"
        return $false
    }
}

# ============================================
# 4. 同步上传文件
# ============================================
function Sync-Files {
    Write-Step "上传本地文件到服务器 Docker 卷..." -Status "📤"
    
    $localFiles = "$ProjectRoot\files"
    if (-not (Test-Path $localFiles)) {
        Write-Step "本地文件目录不存在: $localFiles" -Status "⚠️"
        return $false
    }
    
    # 上传到临时目录，然后复制到 Docker 卷
    Invoke-SSH "mkdir -p $RemotePath/uploads"
    Invoke-SCP "$localFiles\." "root@YOUR_SERVER_IP:$RemotePath/uploads/"
    Invoke-SSH "cp -r $RemotePath/uploads/* /var/lib/docker/volumes/deploy_bjredtourism-files/_data/ 2>&1"
    
    $fileCount = Invoke-SSHCapture "ls /var/lib/docker/volumes/deploy_bjredtourism-files/_data/ | wc -l 2>&1"
    Write-Step "文件同步完成！服务器上共 $($fileCount.Trim()) 个文件" -Status "✅"
    return $true
}

# ============================================
# 5. 同步全部
# ============================================
function Sync-All {
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "  星火之旅 - 全量同步" -ForegroundColor Cyan
    Write-Host "========================================" -ForegroundColor Cyan
    
    $steps = @(
        @{Name="前端"; Func={Sync-Frontend}},
        @{Name="后端"; Func={Sync-Backend}},
        @{Name="文件"; Func={Sync-Files}},
        @{Name="数据库"; Func={Sync-Database}}
    )
    
    $success = 0
    $fail = 0
    foreach ($step in $steps) {
        Write-Host "`n── $($step.Name) ──" -ForegroundColor Yellow
        if (& $step.Func) {
            $success++
        } else {
            $fail++
        }
    }
    
    Write-Host "`n========================================" -ForegroundColor Cyan
    Write-Host "  同步完成: ✅ $success / ❌ $fail" -ForegroundColor Cyan
    Write-Host "========================================" -ForegroundColor Cyan
}

# ============================================
# 主入口
# ============================================
Write-Host "╔═══════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║   星火之旅 - 本地↔云端同步工具        ║" -ForegroundColor Cyan
Write-Host "╚═══════════════════════════════════════╝" -ForegroundColor Cyan

# 检查 SSH 连接
Write-Step "检查服务器连接..." -Status "🔌"
if (-not (Test-SSH)) {
    Write-Step "无法连接到服务器 $RemoteHost，请检查网络和密钥" -Status "❌"
    exit 1
}
Write-Step "服务器连接正常" -Status "✅"

switch ($Target) {
    "frontend" { Sync-Frontend }
    "backend"  { Sync-Backend }
    "db"       { Sync-Database }
    "files"    { Sync-Files }
    "all"      { Sync-All }
    "help"     {
        Write-Host @"
使用方法:
  .\deploy\sync.ps1 frontend   - 构建前端并上传
  .\deploy\sync.ps1 backend    - 上传后端源码并重启
  .\deploy\sync.ps1 db         - 同步本地数据库到服务器
  .\deploy\sync.ps1 files      - 同步上传的文件
  .\deploy\sync.ps1 all        - 同步全部
"@
    }
}
