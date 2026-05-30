#!/bin/bash
# ============================================
# 星火之旅 一键部署脚本
# ============================================
# 使用方法：
#   1. 将本项目上传到服务器后，cd 到项目根目录
#   2. chmod +x deploy/setup.sh
#   3. sudo ./deploy/setup.sh
# ============================================

set -e

PROJECT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
echo "============================================"
echo "  星火之旅 - 部署脚本"
echo "  项目路径: $PROJECT_DIR"
echo "============================================"

# ---------- 1. 检查环境 ----------
echo ""
echo "[1/8] 检查环境..."

# Docker
if ! command -v docker &> /dev/null; then
    echo "❌ Docker 未安装，请先安装 Docker"
    exit 1
fi
echo "  ✅ Docker: $(docker --version)"

# Docker Compose
if ! docker compose version &> /dev/null; then
    echo "❌ Docker Compose 未安装"
    exit 1
fi
echo "  ✅ Docker Compose: $(docker compose version)"

# Node.js
if ! command -v node &> /dev/null; then
    echo "❌ Node.js 未安装"
    exit 1
fi
echo "  ✅ Node.js: $(node --version)"

# Nginx
if ! command -v nginx &> /dev/null; then
    echo "❌ Nginx 未安装"
    exit 1
fi
echo "  ✅ Nginx: $(nginx -v 2>&1)"

# ---------- 2. 配置 MySQL ----------
echo ""
echo "[2/8] 配置 MySQL 数据库..."

# 创建数据库和用户
mysql -u root <<EOF
CREATE DATABASE IF NOT EXISTS code2026 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'code2026_user'@'localhost' IDENTIFIED BY 'YOUR_MYSQL_PASSWORD';
GRANT ALL PRIVILEGES ON code2026.* TO 'code2026_user'@'localhost';
FLUSH PRIVILEGES;
EOF

echo "  ✅ 数据库 code2026 已就绪"
echo "  ✅ 用户 code2026_user 已创建"

# ---------- 3. 导入数据库 ----------
echo ""
echo "[3/8] 导入数据库数据..."

if [ -f "$PROJECT_DIR/code2026.sql" ]; then
    mysql -u code2026_user -p'YOUR_MYSQL_PASSWORD' code2026 < "$PROJECT_DIR/code2026.sql"
    echo "  ✅ 数据导入完成"
else
    echo "  ⚠️  未找到 code2026.sql，跳过数据导入（如数据库为空，后续可能报错）"
fi

# ---------- 4. 构建前端 ----------
echo ""
echo "[4/8] 构建前端项目..."

cd "$PROJECT_DIR/vue"
npm install
npm run build
echo "  ✅ 前端构建完成"
echo "  📁 输出目录: $PROJECT_DIR/vue/dist"

# ---------- 5. 部署前端到 Nginx 目录 ----------
echo ""
echo "[5/8] 部署前端静态文件..."

mkdir -p /var/www/bjredtourism/frontend
# 如果之前已有 dist，先清理
rm -rf /var/www/bjredtourism/frontend/dist
cp -r "$PROJECT_DIR/vue/dist" /var/www/bjredtourism/frontend/
echo "  ✅ 前端文件已部署到 /var/www/bjredtourism/frontend/dist"

# ---------- 6. 构建并启动 Docker 后端 ----------
echo ""
echo "[6/8] 构建并启动 Docker 后端服务..."

cd "$PROJECT_DIR/deploy"
docker compose down 2>/dev/null || true
docker compose build --no-cache
docker compose up -d
echo "  ✅ Docker 容器已启动"

# 等待后端启动
echo "  ⏳ 等待后端服务启动..."
sleep 10
if docker compose ps backend | grep -q "Up"; then
    echo "  ✅ 后端服务运行中"
else
    echo "  ⚠️  后端可能尚未完全启动，请稍后检查: docker compose logs backend"
fi

# ---------- 7. 配置 Nginx ----------
echo ""
echo "[7/8] 配置 Nginx..."

# 创建 SSL 证书目录
mkdir -p /etc/nginx/ssl/YOUR_DOMAIN
mkdir -p /var/www/bjredtourism/ssl-challenge

# 部署 Nginx 配置
cp "$PROJECT_DIR/deploy/nginx.conf" /etc/nginx/sites-available/bjredtourism

# 启用站点（如果尚未启用）
if [ ! -L /etc/nginx/sites-enabled/bjredtourism ]; then
    ln -s /etc/nginx/sites-available/bjredtourism /etc/nginx/sites-enabled/
fi

# 检查 Nginx 配置
if nginx -t 2>&1; then
    systemctl reload nginx || nginx -s reload
    echo "  ✅ Nginx 配置已生效"
else
    echo "  ⚠️  Nginx 配置检查失败，请手动检查: nginx -t"
fi

# ---------- 8. 申请 SSL 证书（可选） ----------
echo ""
echo "[8/8] 申请 SSL 证书..."

# 检查 certbot
if command -v certbot &> /dev/null; then
    echo "  检测到 certbot，正在申请 SSL 证书..."
    echo "  ⚠️  请确保域名 YOUR_DOMAIN 已解析到本服务器 IP"
    read -p "  是否现在申请 SSL 证书？(y/N): " -n 1 -r
    echo ""
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        # 停止 nginx 的 80 端口（如果被占用），或使用 webroot 方式
        certbot certonly --webroot -w /var/www/bjredtourism/ssl-challenge \
            -d YOUR_DOMAIN -d www.YOUR_DOMAIN \
            --non-interactive --agree-tos --email admin@YOUR_DOMAIN || true

        # 复制证书到 Nginx SSL 目录
        if [ -d "/etc/letsencrypt/live/YOUR_DOMAIN" ]; then
            cp /etc/letsencrypt/live/YOUR_DOMAIN/fullchain.pem /etc/nginx/ssl/YOUR_DOMAIN/
            cp /etc/letsencrypt/live/YOUR_DOMAIN/privkey.pem /etc/nginx/ssl/YOUR_DOMAIN/
            
            # 设置自动续期
            echo "0 3 * * * root certbot renew --quiet && cp /etc/letsencrypt/live/YOUR_DOMAIN/fullchain.pem /etc/nginx/ssl/YOUR_DOMAIN/ && cp /etc/letsencrypt/live/YOUR_DOMAIN/privkey.pem /etc/nginx/ssl/YOUR_DOMAIN/ && systemctl reload nginx" > /etc/cron.d/certbot-renew
            
            echo "  ✅ SSL 证书已安装"
            systemctl reload nginx
        fi
    else
        echo "  ⏭️  跳过 SSL 证书申请"
        echo "  ⚠️  请自行申请 SSL 证书并放置到:"
        echo "     /etc/nginx/ssl/YOUR_DOMAIN/fullchain.pem"
        echo "     /etc/nginx/ssl/YOUR_DOMAIN/privkey.pem"
    fi
else
    echo "  ⏭️  未安装 certbot，跳过 SSL 证书申请"
    echo "  请手动申请 SSL 证书或使用: apt install certbot python3-certbot-nginx"
fi

echo ""
echo "============================================"
echo "  ✅ 部署完成！"
echo "============================================"
echo ""
echo "  🌐 前端访问: https://YOUR_DOMAIN"
echo "  🔧 后端 API:  https://YOUR_DOMAIN (Nginx 反向代理)"
echo "  🗄️  MySQL:     localhost:3306 (宿主机)"
echo "  🗄️  Redis:     bjredtourism-redis:6379 (Docker 内网)"
echo "  📁 文件上传:   Docker 卷 bjredtourism-files"
echo ""
echo "  查看日志:"
echo "    docker compose -f "$PROJECT_DIR/deploy/docker-compose.yml" logs -f"
echo ""
echo "  重启服务:"
echo "    docker compose -f "$PROJECT_DIR/deploy/docker-compose.yml" restart"
echo ""
echo "============================================"
