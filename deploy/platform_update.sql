-- ============================================
-- 平台升级 - 流水表+管理员余额+新角色
-- ============================================

-- 1. 管理员加余额字段
ALTER TABLE `admin`
    ADD COLUMN `account` decimal(10,2) NULL DEFAULT 0.00 COMMENT '账户余额' AFTER `scenic_id`;

-- 2. 新建流水表
DROP TABLE IF EXISTS `transaction_flow`;
CREATE TABLE `transaction_flow` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '流水类型: recharge(充值)/payment(支付)/settle(结算)',
  `user_id` int NULL DEFAULT NULL COMMENT '用户ID',
  `user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '用户名',
  `admin_id` int NULL DEFAULT NULL COMMENT '管理员ID(结算时)',
  `admin_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '管理员名',
  `order_id` int NULL DEFAULT NULL COMMENT '关联订单ID',
  `order_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '订单编号',
  `amount` decimal(10,2) NOT NULL COMMENT '金额',
  `balance_before` decimal(10,2) NULL DEFAULT NULL COMMENT '操作前余额',
  `balance_after` decimal(10,2) NULL DEFAULT NULL COMMENT '操作后余额',
  `status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '成功' COMMENT '状态',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE,
  KEY `idx_admin_id` (`admin_id`) USING BTREE,
  KEY `idx_order_id` (`order_id`) USING BTREE,
  KEY `idx_type` (`type`) USING BTREE,
  KEY `idx_create_time` (`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '平台流水表' ROW_FORMAT = Dynamic;

-- 3. 迁移充值记录到流水表
INSERT INTO transaction_flow (type, user_id, amount, status, remark, create_time)
SELECT 'recharge', user_id, money, '成功', CONCAT('用户充值-', type), time FROM recharge;

-- 4. 删除旧充值表
DROP TABLE IF EXISTS `recharge`;

-- 5. 修复密码为null的管理员
UPDATE `admin` SET password = '123' WHERE password IS NULL OR password = '';

-- 6. 更新管理员密码为3位景点ID(如果不符合则设为123)
-- 仅修复那些密码明显不正确的
UPDATE `admin` SET password = '123' WHERE password IS NULL OR password = '' OR LENGTH(password) < 3;
