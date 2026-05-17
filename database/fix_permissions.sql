-- 修复缺失的权限菜单项（忽略已存在的记录）
USE book_management;

-- 菜单项（已存在则跳过）
INSERT IGNORE INTO sys_menu (id, parent_id, menu_name, path, component, icon, sort_order, menu_type, permission, visible, status) VALUES
(26, 10, '逾期提醒', NULL, NULL, NULL, 4, 3, 'borrow:remind', 1, 1),
(27, 14, '新增预约', NULL, NULL, NULL, 2, 3, 'reservation:add', 1, 1),
(28, 14, '通过预约', NULL, NULL, NULL, 3, 3, 'reservation:approve', 1, 1),
(29, 14, '驳回预约', NULL, NULL, NULL, 4, 3, 'reservation:reject', 1, 1),
(30, 16, '权限管理', NULL, NULL, NULL, 5, 3, 'user:permission', 1, 1);

-- 角色菜单关联（已存在则跳过）
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
-- 管理员: 所有新权限
(1, 26), (1, 27), (1, 28), (1, 29), (1, 30),
-- 馆员: 逾期提醒 + 预约审批
(2, 26), (2, 27), (2, 28), (2, 29),
-- 读者: 归还(12) + 续借(13) + 分类查看(6) + 借阅(11) + 取消预约(15) + 新增预约(27)
(3, 6), (3, 11), (3, 12), (3, 13), (3, 15), (3, 27);
