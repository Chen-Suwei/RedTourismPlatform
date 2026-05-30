-- ============================================
-- 星火之旅 - 数据库迁移脚本
-- 新增配送地址、商品评论功能
-- ============================================

-- 1. 扩展 user_location 表，添加地址字段
ALTER TABLE `user_location`
    ADD COLUMN `receiver_name` VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '收件人姓名' AFTER `description`,
    ADD COLUMN `receiver_phone` VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '收件人电话' AFTER `receiver_name`,
    ADD COLUMN `province` VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '省份' AFTER `receiver_phone`,
    ADD COLUMN `city` VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '城市' AFTER `province`,
    ADD COLUMN `district` VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '区/县' AFTER `city`,
    ADD COLUMN `detail_address` VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '详细地址' AFTER `district`,
    ADD COLUMN `is_default` TINYINT(1) NULL DEFAULT 0 COMMENT '是否默认地址(1=是,0=否)' AFTER `detail_address`,
    ADD COLUMN `label` VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '地址标签(家/公司/学校)' AFTER `is_default`;

-- 2. 扩展 orders 表，添加配送信息和配送状态
ALTER TABLE `orders`
    ADD COLUMN `delivery_name` VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '收货人姓名' AFTER `time`,
    ADD COLUMN `delivery_phone` VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '收货人电话' AFTER `delivery_name`,
    ADD COLUMN `delivery_address` VARCHAR(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '收货地址' AFTER `delivery_phone`,
    ADD COLUMN `delivery_status` VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '待发货' COMMENT '配送状态(待发货/已发货/已签收)' AFTER `delivery_address`,
    ADD COLUMN `delivery_time` VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '发货时间' AFTER `delivery_status`,
    ADD COLUMN `sign_time` VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '签收时间' AFTER `delivery_time`;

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
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品评论信息' ROW_FORMAT = Dynamic;
