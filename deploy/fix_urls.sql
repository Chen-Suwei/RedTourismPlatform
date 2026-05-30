-- 主要业务表：localhost:9090 -> http://YOUR_SERVER_IP (兼容HTTP和HTTPS)
UPDATE admin SET avatar = REPLACE(avatar, 'http://localhost:9090', 'http://YOUR_SERVER_IP') WHERE avatar LIKE '%localhost:9090%';
UPDATE user SET avatar = REPLACE(avatar, 'http://localhost:9090', 'http://YOUR_SERVER_IP') WHERE avatar LIKE '%localhost:9090%';
UPDATE scenic SET cover = REPLACE(cover, 'http://localhost:9090', 'http://YOUR_SERVER_IP') WHERE cover LIKE '%localhost:9090%';
UPDATE scenic_carousel SET img = REPLACE(img, 'http://localhost:9090', 'http://YOUR_SERVER_IP') WHERE img LIKE '%localhost:9090%';
UPDATE goods SET img = REPLACE(img, 'http://localhost:9090', 'http://YOUR_SERVER_IP') WHERE img LIKE '%localhost:9090%';
UPDATE article SET cover = REPLACE(cover, 'http://localhost:9090', 'http://YOUR_SERVER_IP') WHERE cover LIKE '%localhost:9090%';
UPDATE article_carousel SET cover = REPLACE(cover, 'http://localhost:9090', 'http://YOUR_SERVER_IP') WHERE cover LIKE '%localhost:9090%';
UPDATE goods_carousel SET img = REPLACE(img, 'http://localhost:9090', 'http://YOUR_SERVER_IP') WHERE img LIKE '%localhost:9090%';
UPDATE check_in SET img = REPLACE(img, 'http://localhost:9090', 'http://YOUR_SERVER_IP') WHERE img LIKE '%localhost:9090%';
UPDATE scenic SET content = REPLACE(content, 'http://localhost:9090', 'http://YOUR_SERVER_IP') WHERE content LIKE '%localhost:9090%';
UPDATE goods SET content = REPLACE(content, 'http://localhost:9090', 'http://YOUR_SERVER_IP') WHERE content LIKE '%localhost:9090%';
UPDATE article SET content = REPLACE(content, 'http://localhost:9090', 'http://YOUR_SERVER_IP') WHERE content LIKE '%localhost:9090%';

-- 订单详情表（商品快照图片和门票快照图片）
UPDATE goods_order_detail SET goods_img = REPLACE(goods_img, 'http://localhost:9090', 'http://YOUR_SERVER_IP') WHERE goods_img LIKE '%localhost:9090%';
UPDATE ticket_order_detail SET scenic_cover = REPLACE(scenic_cover, 'http://localhost:9090', 'http://YOUR_SERVER_IP') WHERE scenic_cover LIKE '%localhost:9090%';

-- 统计
SELECT 'admin' AS tbl, COUNT(*) AS fixed FROM admin WHERE avatar LIKE '%YOUR_SERVER_IP%'
UNION ALL SELECT 'user', COUNT(*) FROM user WHERE avatar LIKE '%YOUR_SERVER_IP%'
UNION ALL SELECT 'scenic', COUNT(*) FROM scenic WHERE cover LIKE '%YOUR_SERVER_IP%'
UNION ALL SELECT 'scenic_carousel', COUNT(*) FROM scenic_carousel WHERE img LIKE '%YOUR_SERVER_IP%'
UNION ALL SELECT 'goods', COUNT(*) FROM goods WHERE img LIKE '%YOUR_SERVER_IP%'
UNION ALL SELECT 'article', COUNT(*) FROM article WHERE cover LIKE '%YOUR_SERVER_IP%'
UNION ALL SELECT 'article_carousel', COUNT(*) FROM article_carousel WHERE cover LIKE '%YOUR_SERVER_IP%'
UNION ALL SELECT 'goods_carousel', COUNT(*) FROM goods_carousel WHERE img LIKE '%YOUR_SERVER_IP%'
UNION ALL SELECT 'goods_order_detail', COUNT(*) FROM goods_order_detail WHERE goods_img LIKE '%YOUR_SERVER_IP%'
UNION ALL SELECT 'ticket_order_detail', COUNT(*) FROM ticket_order_detail WHERE scenic_cover LIKE '%YOUR_SERVER_IP%';
