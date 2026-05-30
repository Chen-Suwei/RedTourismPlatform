-- ============================================
-- 管理员权限系统 - 数据库迁移
-- ============================================

-- 给 admin 表添加角色和权限字段
ALTER TABLE `admin`
    ADD COLUMN `role_type` VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'super_admin' COMMENT '管理员角色类型: super_admin=系统管理员 scenic_admin=景点管理员 content_reviewer=内容审核员' AFTER `role`,
    ADD COLUMN `scenic_id` INT NULL DEFAULT NULL COMMENT '关联景点ID（景点管理员专用）' AFTER `role_type`,
    ADD INDEX `idx_role_type` (`role_type` ASC) USING BTREE;

-- 更新现有管理员的角色
UPDATE `admin` SET `role_type` = 'super_admin' WHERE `role_type` IS NULL;
