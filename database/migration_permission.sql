-- ============================================
-- 权限数据迁移脚本 (最终版)
-- 角色定义:
--   管理员: 系统管理(用户/通知/AI配置)，监督查看
--   馆员: 图书/分类/借阅/预约的日常管理
--   读者: 借阅图书、预约图书、查看自己的记录
-- ============================================

USE book_management;

-- 插入菜单权限数据
INSERT IGNORE INTO sys_menu (id, parent_id, menu_name, path, component, icon, sort_order, menu_type, permission, visible, status) VALUES
-- 仪表盘 (所有角色)
(1, 0, '仪表盘', '/dashboard', 'dashboard/index', 'StatsChartOutline', 1, 2, 'dashboard:view', 1, 1),

-- 图书管理 (馆员管理，读者查看)
(2, 0, '图书管理', '/book', 'book/index', 'BookOutline', 2, 2, 'book:view', 1, 1),
(3, 2, '新增图书', NULL, NULL, NULL, 1, 3, 'book:add', 1, 1),
(4, 2, '编辑图书', NULL, NULL, NULL, 2, 3, 'book:edit', 1, 1),
(5, 2, '删除图书', NULL, NULL, NULL, 3, 3, 'book:delete', 1, 1),

-- 分类管理 (馆员管理，读者查看)
(6, 0, '分类管理', '/category', 'category/index', 'FolderOutline', 3, 2, 'category:view', 1, 1),
(7, 6, '新增分类', NULL, NULL, NULL, 1, 3, 'category:add', 1, 1),
(8, 6, '编辑分类', NULL, NULL, NULL, 2, 3, 'category:edit', 1, 1),
(9, 6, '删除分类', NULL, NULL, NULL, 3, 3, 'category:delete', 1, 1),

-- 借阅管理
(10, 0, '借阅管理', '/borrow', 'borrow/index', 'SwapHorizontalOutline', 4, 2, 'borrow:view', 1, 1),
(11, 10, '借阅图书', NULL, NULL, NULL, 1, 3, 'borrow:add', 1, 1),
(12, 10, '归还图书', NULL, NULL, NULL, 2, 3, 'borrow:return', 1, 1),
(13, 10, '续借图书', NULL, NULL, NULL, 3, 3, 'borrow:renew', 1, 1),
(14, 10, '发送提醒', NULL, NULL, NULL, 4, 3, 'borrow:remind', 1, 1),

-- 预约管理
(15, 0, '预约管理', '/reservation', 'reservation/index', 'CalendarOutline', 5, 2, 'reservation:view', 1, 1),
(16, 15, '预约图书', NULL, NULL, NULL, 1, 3, 'reservation:add', 1, 1),
(17, 15, '取消预约', NULL, NULL, NULL, 2, 3, 'reservation:cancel', 1, 1),
(18, 15, '通过预约', NULL, NULL, NULL, 3, 3, 'reservation:approve', 1, 1),
(19, 15, '驳回预约', NULL, NULL, NULL, 4, 3, 'reservation:reject', 1, 1),

-- 用户管理 (仅管理员)
(20, 0, '用户管理', '/user', 'user/index', 'PeopleOutline', 6, 2, 'user:view', 1, 1),
(21, 20, '新增用户', NULL, NULL, NULL, 1, 3, 'user:add', 1, 1),
(22, 20, '编辑用户', NULL, NULL, NULL, 2, 3, 'user:edit', 1, 1),
(23, 20, '删除用户', NULL, NULL, NULL, 3, 3, 'user:delete', 1, 1),
(24, 20, '重置密码', NULL, NULL, NULL, 4, 3, 'user:resetpwd', 1, 1),
(25, 20, '权限管理', NULL, NULL, NULL, 5, 3, 'user:permission', 1, 1),

-- 通知管理
(26, 0, '通知管理', '/notification', 'notification/index', 'NotificationsOutline', 7, 2, 'notification:view', 1, 1),
(27, 26, '发布通知', NULL, NULL, NULL, 1, 3, 'notification:publish', 1, 1),
(28, 26, '删除通知', NULL, NULL, NULL, 2, 3, 'notification:delete', 1, 1),

-- AI配置 (仅管理员)
(29, 0, 'AI配置', '/ai-config', 'ai/config', 'SettingsOutline', 8, 2, 'ai:config', 1, 1),

-- 个人信息 (所有角色)
(30, 0, '个人信息', '/profile', 'profile/index', 'PersonOutline', 9, 2, 'profile:view', 1, 0);

-- 清除旧关联
DELETE FROM sys_role_menu;

-- 管理员: 系统管理 + 监督查看(仪表盘/图书查看/借阅查看/预约查看)
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1,1),
(1,2),
(1,10),
(1,15),
(1,20),(1,21),(1,22),(1,23),(1,24),(1,25),
(1,26),(1,27),(1,28),
(1,29),
(1,30);

-- 馆员: 图书/分类管理 + 借阅管理(查看+归还+续借+提醒) + 预约管理(查看+通过+驳回)
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2,1),
(2,2),(2,3),(2,4),(2,5),
(2,6),(2,7),(2,8),(2,9),
(2,10),(2,12),(2,13),(2,14),
(2,15),(2,18),(2,19),
(2,30);

-- 读者: 仪表盘 + 图书查看 + 借阅(借阅+归还+续借) + 预约(预约+取消)
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3,1),
(3,2),
(3,10),(3,11),(3,12),(3,13),
(3,15),(3,16),(3,17),
(3,30);
