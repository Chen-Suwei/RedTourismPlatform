-- ============================================
-- AI 聊天记录功能 - 数据库迁移脚本
-- 星火之旅 - YOUR_DOMAIN
-- ============================================

-- 1. 聊天会话表
CREATE TABLE IF NOT EXISTS `chat_conversation` (
    `id` INT NOT NULL AUTO_INCREMENT COMMENT '会话ID',
    `user_id` INT NOT NULL COMMENT '用户ID',
    `role` VARCHAR(20) NOT NULL DEFAULT 'user' COMMENT '用户角色: user/admin',
    `title` VARCHAR(200) DEFAULT NULL COMMENT '会话标题（根据首条消息自动生成）',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI聊天会话表';

-- 2. 聊天消息表
CREATE TABLE IF NOT EXISTS `chat_message` (
    `id` INT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    `conversation_id` INT NOT NULL COMMENT '所属会话ID',
    `role` VARCHAR(20) NOT NULL COMMENT '角色: user/assistant/system',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_conversation_id` (`conversation_id`),
    CONSTRAINT `fk_msg_conv` FOREIGN KEY (`conversation_id`) REFERENCES `chat_conversation`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI聊天消息表';
