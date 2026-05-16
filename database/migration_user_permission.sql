-- ============================================
-- 用户个人权限表迁移脚本
-- 用于管理员给特定用户分配额外权限
-- ============================================

USE book_management;

-- 创建用户个人权限表
CREATE TABLE IF NOT EXISTS `sys_user_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID(对应sys_menu.id)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_menu` (`user_id`, `menu_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户个人权限表';

-- 示例: 给某个读者额外分配图书管理的编辑权限
-- INSERT INTO sys_user_permission (user_id, menu_id) VALUES (用户ID, 菜单ID);
