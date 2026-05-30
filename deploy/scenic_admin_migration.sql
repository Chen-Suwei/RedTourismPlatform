-- ============================================
-- 景点-管理员关联 + 管理员日志 - 数据库迁移
-- ============================================

-- 1. 景点管理员关联表（冗余关联，支持多管理员管理同一景点）
DROP TABLE IF EXISTS `scenic_admin_link`;
CREATE TABLE `scenic_admin_link` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `scenic_id` int NOT NULL COMMENT '景点ID',
  `admin_id` int NOT NULL COMMENT '管理员ID',
  `create_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '关联时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_scenic_admin` (`scenic_id`, `admin_id`) USING BTREE,
  KEY `idx_admin_id` (`admin_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '景点管理员关联表' ROW_FORMAT = Dynamic;

-- 2. 管理员日志表
DROP TABLE IF EXISTS `admin_log`;
CREATE TABLE `admin_log` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `admin_id` int NOT NULL COMMENT '管理员ID',
  `admin_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '管理员名称',
  `action` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作类型(如: 新增景点、修改门票、删除评论等)',
  `target` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作对象描述',
  `detail` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '操作详情',
  `ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作IP',
  `create_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_admin_id` (`admin_id`) USING BTREE,
  KEY `idx_create_time` (`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '管理员操作日志表' ROW_FORMAT = Dynamic;
