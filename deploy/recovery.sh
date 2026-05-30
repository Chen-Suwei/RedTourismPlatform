#!/bin/bash
# ============================================
# 部署恢复脚本 - 在服务器重新连接后使用
# ============================================
set -e

PROJECT_DIR="/opt/bjredtourism"

echo "============================================"
echo "  部署恢复脚本"
echo "============================================"

# 1. 启动 Docker
echo ""
echo "[1] 启动 Docker..."
systemctl start docker 2>/dev/null || dockerd &>/dev/null &
sleep 3

# 2. 检查并增加 Swap（内存不足时）
if ! swapon --show | grep -q /swapfile; then
    echo "[!] 检测到内存可能不足，创建 Swap 文件..."
    fallocate -l 2G /swapfile 2>/dev/null || dd if=/dev/zero of=/swapfile bs=1M count=2048
    chmod 600 /swapfile
    mkswap /swapfile
    swapon /swapfile
fi

# 3. 构建前端
echo ""
echo "[2] 构建前端..."
cd "$PROJECT_DIR/vue"
if [ ! -d "node_modules" ]; then
    npm install --no-optional
fi
npm run build
mkdir -p /var/www/bjredtourism/frontend
cp -r dist /var/www/bjredtourism/frontend/
echo "  ✅ 前端构建完成"

# 4. 构建并启动 Docker 容器
echo ""
echo "[3] 构建并启动 Docker 后端..."
cd "$PROJECT_DIR/deploy"
docker compose down 2>/dev/null || true
docker compose build backend
docker compose up -d

# 等待后端启动
sleep 15
docker compose ps

# 5. 配置 Nginx
echo ""
echo "[4] 配置 Nginx..."
mkdir -p /etc/nginx/ssl/YOUR_DOMAIN
mkdir -p /var/www/bjredtourism/ssl-challenge

cp "$PROJECT_DIR/deploy/nginx.conf" /etc/nginx/sites-available/bjredtourism
if [ ! -L /etc/nginx/sites-enabled/bjredtourism ]; then
    ln -s /etc/nginx/sites-available/bjredtourism /etc/nginx/sites-enabled/
fi

nginx -t && systemctl reload nginx
echo "  ✅ Nginx 配置完成"

# 6. 申请 SSL
echo ""
echo "[5] 检查 SSL 证书..."
if [ -f "/etc/nginx/ssl/YOUR_DOMAIN/fullchain.pem" ]; then
    echo "  ✅ SSL 证书已存在"
else
    echo "  ⚠️  SSL 证书未安装，请手动申请："
    echo "     certbot certonly --webroot -w /var/www/bjredtourism/ssl-challenge -d YOUR_DOMAIN -d www.YOUR_DOMAIN"
fi

echo ""
echo "============================================"
echo "  恢复完成！"
echo "============================================"
echo ""
echo "  测试访问: curl -k https://YOUR_DOMAIN"
echo "  查看日志: docker compose -f $PROJECT_DIR/deploy/docker-compose.yml logs -f"
echo "============================================"
