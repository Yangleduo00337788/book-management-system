-- ============================================
-- 图书管理系统数据库脚本
-- 项目: book-management
-- 数据库: MySQL 8.x
-- 创建时间: 2026-05-16
-- ============================================

CREATE DATABASE IF NOT EXISTS book_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE book_management;

-- ============================================
-- 1. 用户表
-- ============================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    real_name VARCHAR(50) COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像URL',
    gender TINYINT DEFAULT 0 COMMENT '性别: 0-未知 1-男 2-女',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    max_borrow_count INT DEFAULT 5 COMMENT '最大借阅数量',
    borrow_day_limit INT DEFAULT 30 COMMENT '借阅天数限制',
    last_login_time DATETIME COMMENT '最后登录时间',
    last_login_ip VARCHAR(50) COMMENT '最后登录IP',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除 1-已删除',
    INDEX idx_username (username),
    INDEX idx_phone (phone),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ============================================
-- 2. 角色表
-- ============================================
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL UNIQUE COMMENT '角色名称',
    role_key VARCHAR(50) NOT NULL UNIQUE COMMENT '角色标识',
    description VARCHAR(200) COMMENT '角色描述',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- ============================================
-- 3. 用户角色关联表
-- ============================================
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    UNIQUE KEY uk_user_role (user_id, role_id),
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- ============================================
-- 4. 菜单权限表
-- ============================================
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜单ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    path VARCHAR(200) COMMENT '路由路径',
    component VARCHAR(200) COMMENT '组件路径',
    icon VARCHAR(100) COMMENT '菜单图标',
    sort_order INT DEFAULT 0 COMMENT '排序',
    menu_type TINYINT DEFAULT 1 COMMENT '菜单类型: 1-目录 2-菜单 3-按钮',
    permission VARCHAR(100) COMMENT '权限标识',
    visible TINYINT DEFAULT 1 COMMENT '是否可见: 0-隐藏 1-显示',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜单权限表';

-- ============================================
-- 5. 角色菜单关联表
-- ============================================
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    UNIQUE KEY uk_role_menu (role_id, menu_id),
    INDEX idx_role_id (role_id),
    INDEX idx_menu_id (menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色菜单关联表';

-- ============================================
-- 5-1. 用户个人权限表
-- ============================================
DROP TABLE IF EXISTS sys_user_permission;
CREATE TABLE sys_user_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_menu (user_id, menu_id),
    INDEX idx_user_id (user_id),
    INDEX idx_menu_id (menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户个人权限表';

-- ============================================
-- 6. 图书分类表
-- ============================================
DROP TABLE IF EXISTS book_category;
CREATE TABLE book_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    category_name VARCHAR(50) NOT NULL COMMENT '分类名称',
    description VARCHAR(200) COMMENT '分类描述',
    icon VARCHAR(100) COMMENT '分类图标',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除 1-已删除',
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书分类表';

-- ============================================
-- 7. 图书信息表
-- ============================================
DROP TABLE IF EXISTS book_info;
CREATE TABLE book_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '图书ID',
    isbn VARCHAR(20) UNIQUE COMMENT 'ISBN编号',
    title VARCHAR(200) NOT NULL COMMENT '书名',
    author VARCHAR(100) COMMENT '作者',
    publisher VARCHAR(100) COMMENT '出版社',
    publish_date DATE COMMENT '出版日期',
    category_id BIGINT COMMENT '分类ID',
    cover_image VARCHAR(255) COMMENT '封面图片URL',
    description TEXT COMMENT '图书简介',
    price DECIMAL(10,2) COMMENT '定价',
    page_count INT COMMENT '页数',
    language VARCHAR(20) DEFAULT '中文' COMMENT '语言',
    total_count INT DEFAULT 0 COMMENT '总数量',
    available_count INT DEFAULT 0 COMMENT '可借数量',
    borrowed_count INT DEFAULT 0 COMMENT '已借数量',
    location VARCHAR(100) COMMENT '存放位置',
    tags VARCHAR(500) COMMENT '标签(逗号分隔)',
    rating DECIMAL(3,1) DEFAULT 0.0 COMMENT '评分',
    rating_count INT DEFAULT 0 COMMENT '评分人数',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-下架 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除 1-已删除',
    INDEX idx_isbn (isbn),
    INDEX idx_title (title),
    INDEX idx_author (author),
    INDEX idx_category_id (category_id),
    INDEX idx_status (status),
    FULLTEXT INDEX ft_title_author (title, author)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书信息表';

-- ============================================
-- 8. 借阅记录表
-- ============================================
DROP TABLE IF EXISTS borrow_record;
CREATE TABLE borrow_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    borrow_time DATETIME NOT NULL COMMENT '借阅时间',
    due_time DATETIME NOT NULL COMMENT '应还时间',
    return_time DATETIME COMMENT '实际归还时间',
    renew_count INT DEFAULT 0 COMMENT '续借次数',
    max_renew_count INT DEFAULT 2 COMMENT '最大续借次数',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-已取消 1-借阅中 2-已归还 3-已逾期 4-预约中',
    overdue_days INT DEFAULT 0 COMMENT '逾期天数',
    overdue_fee DECIMAL(10,2) DEFAULT 0.00 COMMENT '逾期罚款',
    fee_paid TINYINT DEFAULT 0 COMMENT '罚款是否已缴: 0-未缴 1-已缴',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_book_id (book_id),
    INDEX idx_status (status),
    INDEX idx_borrow_time (borrow_time),
    INDEX idx_due_time (due_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='借阅记录表';

-- ============================================
-- 9. 预约记录表
-- ============================================
DROP TABLE IF EXISTS reservation_record;
CREATE TABLE reservation_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '预约ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    reservation_time DATETIME NOT NULL COMMENT '预约时间',
    expire_time DATETIME NOT NULL COMMENT '预约过期时间',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-已取消 1-预约中 2-已通知 3-已取书 4-已过期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_book_id (book_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约记录表';

-- ============================================
-- 10. 系统配置表
-- ============================================
DROP TABLE IF EXISTS sys_config;
CREATE TABLE sys_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    config_name VARCHAR(100) COMMENT '配置名称',
    config_type VARCHAR(50) COMMENT '配置类型',
    description VARCHAR(500) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- ============================================
-- 11. AI配置表
-- ============================================
DROP TABLE IF EXISTS ai_config;
CREATE TABLE ai_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    provider VARCHAR(50) NOT NULL COMMENT '服务商: openai/claude/wenxin/tongyi/zhipu/custom',
    provider_name VARCHAR(100) COMMENT '服务商名称',
    api_key VARCHAR(500) COMMENT 'API Key(加密存储)',
    api_url VARCHAR(500) COMMENT 'API地址',
    model_name VARCHAR(100) COMMENT '模型名称',
    temperature DECIMAL(3,2) DEFAULT 0.7 COMMENT '温度参数',
    max_tokens INT DEFAULT 2048 COMMENT '最大Token数',
    top_p DECIMAL(3,2) DEFAULT 0.9 COMMENT 'Top P参数',
    system_prompt TEXT COMMENT '系统提示词',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认: 0-否 1-是',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_provider (provider),
    INDEX idx_is_default (is_default)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI配置表';

-- ============================================
-- 12. AI对话历史表
-- ============================================
DROP TABLE IF EXISTS ai_chat_history;
CREATE TABLE ai_chat_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    session_id VARCHAR(64) NOT NULL COMMENT '会话ID',
    role VARCHAR(20) NOT NULL COMMENT '角色: user/assistant/system',
    content TEXT NOT NULL COMMENT '消息内容',
    token_count INT DEFAULT 0 COMMENT 'Token消耗',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_session_id (session_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI对话历史表';

-- ============================================
-- 13. 操作日志表
-- ============================================
DROP TABLE IF EXISTS sys_operation_log;
CREATE TABLE sys_operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id BIGINT COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '用户名',
    operation VARCHAR(50) COMMENT '操作类型',
    method VARCHAR(200) COMMENT '请求方法',
    params TEXT COMMENT '请求参数',
    ip VARCHAR(50) COMMENT 'IP地址',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-失败 1-成功',
    error_msg TEXT COMMENT '错误信息',
    duration BIGINT COMMENT '执行时长(毫秒)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- ============================================
-- 14. 通知消息表
-- ============================================
DROP TABLE IF EXISTS sys_notification;
CREATE TABLE sys_notification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '通知ID',
    user_id BIGINT NOT NULL COMMENT '接收用户ID',
    title VARCHAR(200) NOT NULL COMMENT '通知标题',
    content TEXT COMMENT '通知内容',
    type TINYINT DEFAULT 1 COMMENT '类型: 1-系统通知 2-借阅提醒 3-逾期提醒 4-预约通知',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读: 0-未读 1-已读',
    related_id BIGINT COMMENT '关联ID',
    related_type VARCHAR(50) COMMENT '关联类型',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_is_read (is_read),
    INDEX idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知消息表';

-- ============================================
-- 初始数据
-- ============================================

-- 初始化角色
INSERT INTO sys_role (role_name, role_key, description) VALUES
('管理员', 'admin', '系统管理员，拥有所有权限'),
('馆员', 'librarian', '图书管理员，管理图书和借阅'),
('读者', 'reader', '普通读者，借阅图书');

-- 初始化管理员用户 (密码: admin123 BCrypt加密)
INSERT INTO sys_user (username, password, real_name, status) VALUES
('admin', '$2a$10$EqKcp1WFKVQIShMPC7B3kuznX9gAZMsVnSNjN0ABNuHVBCpzqABae', '系统管理员', 1);

-- 管理员角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 初始化菜单权限
INSERT INTO sys_menu (id, parent_id, menu_name, path, component, icon, sort_order, menu_type, permission, visible, status) VALUES
-- 仪表盘
(1, 0, '仪表盘', '/dashboard', 'dashboard/index', 'StatsChartOutline', 1, 2, 'dashboard:view', 1, 1),
-- 图书管理
(2, 0, '图书管理', '/book', 'book/index', 'BookOutline', 2, 2, 'book:view', 1, 1),
(3, 2, '新增图书', NULL, NULL, NULL, 1, 3, 'book:add', 1, 1),
(4, 2, '编辑图书', NULL, NULL, NULL, 2, 3, 'book:edit', 1, 1),
(5, 2, '删除图书', NULL, NULL, NULL, 3, 3, 'book:delete', 1, 1),
-- 分类管理
(6, 0, '分类管理', '/category', 'category/index', 'FolderOutline', 3, 2, 'category:view', 1, 1),
(7, 6, '新增分类', NULL, NULL, NULL, 1, 3, 'category:add', 1, 1),
(8, 6, '编辑分类', NULL, NULL, NULL, 2, 3, 'category:edit', 1, 1),
(9, 6, '删除分类', NULL, NULL, NULL, 3, 3, 'category:delete', 1, 1),
-- 借阅管理
(10, 0, '借阅管理', '/borrow', 'borrow/index', 'SwapHorizontalOutline', 4, 2, 'borrow:view', 1, 1),
(11, 10, '借阅图书', NULL, NULL, NULL, 1, 3, 'borrow:add', 1, 1),
(12, 10, '归还图书', NULL, NULL, NULL, 2, 3, 'borrow:return', 1, 1),
(13, 10, '续借图书', NULL, NULL, NULL, 3, 3, 'borrow:renew', 1, 1),
-- 预约管理
(14, 0, '预约管理', '/reservation', 'reservation/index', 'CalendarOutline', 5, 2, 'reservation:view', 1, 1),
(15, 14, '取消预约', NULL, NULL, NULL, 1, 3, 'reservation:cancel', 1, 1),
-- 用户管理
(16, 0, '用户管理', '/user', 'user/index', 'PeopleOutline', 6, 2, 'user:view', 1, 1),
(17, 16, '新增用户', NULL, NULL, NULL, 1, 3, 'user:add', 1, 1),
(18, 16, '编辑用户', NULL, NULL, NULL, 2, 3, 'user:edit', 1, 1),
(19, 16, '删除用户', NULL, NULL, NULL, 3, 3, 'user:delete', 1, 1),
(20, 16, '重置密码', NULL, NULL, NULL, 4, 3, 'user:resetpwd', 1, 1),
-- 通知管理
(21, 0, '通知管理', '/notification', 'notification/index', 'NotificationsOutline', 7, 2, 'notification:view', 1, 1),
(22, 21, '发布通知', NULL, NULL, NULL, 1, 3, 'notification:publish', 1, 1),
(23, 21, '删除通知', NULL, NULL, NULL, 2, 3, 'notification:delete', 1, 1),
-- AI配置
(24, 0, 'AI配置', '/ai-config', 'ai/config', 'SettingsOutline', 8, 2, 'ai:config', 1, 1),
-- 个人信息
(25, 0, '个人信息', '/profile', 'profile/index', 'PersonOutline', 9, 2, 'profile:view', 1, 0);

-- 角色菜单关联 - 管理员拥有所有权限
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),(1,10),
(1,11),(1,12),(1,13),(1,14),(1,15),(1,16),(1,17),(1,18),(1,19),(1,20),
(1,21),(1,22),(1,23),(1,24),(1,25);

-- 角色菜单关联 - 馆员: 图书/分类/借阅/预约管理
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2,1),(2,2),(2,3),(2,4),(2,6),(2,7),(2,8),(2,10),(2,11),(2,12),(2,13),(2,14),(2,15),(2,25);

-- 角色菜单关联 - 读者: 仪表盘/图书查看/借阅查看/预约查看/个人信息
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3,1),(3,2),(3,10),(3,14),(3,25);

-- 初始化图书分类
INSERT INTO book_category (category_name, description, sort_order) VALUES
('文学小说', '中外文学小说作品', 1),
('科幻奇幻', '科幻与奇幻类作品', 2),
('历史传记', '历史书籍与人物传记', 3),
('科学技术', '自然科学与技术类', 4),
('经济管理', '经济学与管理学', 5),
('哲学思想', '哲学与思想类作品', 6),
('艺术设计', '艺术与设计类', 7),
('计算机科学', '计算机与编程相关', 8),
('教育考试', '教育与考试用书', 9),
('生活百科', '生活常识与百科', 10);

-- 初始化AI配置(默认OpenAI)
INSERT INTO ai_config (provider, provider_name, api_url, model_name, temperature, max_tokens, system_prompt, is_default, status) VALUES
('openai', 'OpenAI', 'https://api.openai.com/v1/chat/completions', 'gpt-4', 0.70, 2048, '你是一个智能图书管理助手，可以帮助用户查询图书、推荐书籍、解答借阅相关问题。请用友好专业的语气回答用户问题。', 1, 1);

-- 初始化系统配置
INSERT INTO sys_config (config_key, config_value, config_name, config_type) VALUES
('borrow_max_count', '5', '最大借阅数量', 'borrow'),
('borrow_day_limit', '30', '借阅天数限制', 'borrow'),
('renew_max_count', '2', '最大续借次数', 'borrow'),
('overdue_fee_per_day', '0.50', '每日逾期罚款(元)', 'borrow'),
('reservation_expire_hours', '48', '预约保留时间(小时)', 'borrow');

-- ============================================
-- 测试数据
-- ============================================

-- 测试用户 (密码都是 123456)
INSERT INTO sys_user (username, password, real_name, email, phone, gender, status) VALUES
('librarian', '$2a$10$EqKcp1WFKVQIShMPC7B3kuznX9gAZMsVnSNjN0ABNuHVBCpzqABae', '张馆员', 'librarian@library.com', '13800138001', 1, 1),
('reader1', '$2a$10$EqKcp1WFKVQIShMPC7B3kuznX9gAZMsVnSNjN0ABNuHVBCpzqABae', '李小明', 'reader1@library.com', '13800138002', 1, 1),
('reader2', '$2a$10$EqKcp1WFKVQIShMPC7B3kuznX9gAZMsVnSNjN0ABNuHVBCpzqABae', '王小红', 'reader2@library.com', '13800138003', 2, 1),
('reader3', '$2a$10$EqKcp1WFKVQIShMPC7B3kuznX9gAZMsVnSNjN0ABNuHVBCpzqABae', '赵小刚', 'reader3@library.com', '13800138004', 1, 1),
('reader4', '$2a$10$EqKcp1WFKVQIShMPC7B3kuznX9gAZMsVnSNjN0ABNuHVBCpzqABae', '刘小芳', 'reader4@library.com', '13800138005', 2, 1);

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(2, 2),  -- librarian -> 馆员
(3, 3),  -- reader1 -> 读者
(4, 3),  -- reader2 -> 读者
(5, 3),  -- reader3 -> 读者
(6, 3);  -- reader4 -> 读者

-- 测试图书数据
INSERT INTO book_info (isbn, title, author, publisher, publish_date, category_id, price, page_count, total_count, available_count, borrowed_count, location, rating, rating_count, status) VALUES
-- 文学小说 (分类1)
('978-7-02-000001-1', '活着', '余华', '作家出版社', '2012-08-01', 1, 29.00, 191, 5, 3, 2, 'A-01-01', 9.4, 156, 1),
('978-7-02-000001-2', '百年孤独', '加西亚·马尔克斯', '南海出版公司', '2011-06-01', 1, 39.50, 360, 4, 2, 2, 'A-01-02', 9.2, 128, 1),
('978-7-02-000001-3', '三体', '刘慈欣', '重庆出版社', '2008-01-01', 2, 23.00, 302, 6, 4, 2, 'A-02-01', 9.3, 245, 1),
('978-7-02-000001-4', '红楼梦', '曹雪芹', '人民文学出版社', '1996-12-01', 1, 59.70, 1606, 3, 2, 1, 'A-01-03', 9.6, 189, 1),
('978-7-02-000001-5', '围城', '钱钟书', '人民文学出版社', '1991-02-01', 1, 19.00, 359, 4, 3, 1, 'A-01-04', 8.9, 98, 1),

-- 科幻奇幻 (分类2)
('978-7-02-000002-1', '哈利·波特与魔法石', 'J.K.罗琳', '人民文学出版社', '2000-09-01', 2, 25.00, 191, 5, 3, 2, 'A-02-02', 9.1, 167, 1),
('978-7-02-000002-2', '基地', '艾萨克·阿西莫夫', '江苏文艺出版社', '2012-10-01', 2, 32.00, 256, 3, 2, 1, 'A-02-03', 9.0, 89, 1),

-- 历史传记 (分类3)
('978-7-02-000003-1', '明朝那些事儿', '当年明月', '浙江人民出版社', '2011-11-01', 3, 178.00, 1694, 4, 3, 1, 'B-01-01', 9.1, 234, 1),
('978-7-02-000003-2', '人类简史', '尤瓦尔·赫拉利', '中信出版社', '2014-11-01', 3, 68.00, 440, 5, 4, 1, 'B-01-02', 9.0, 178, 1),

-- 科学技术 (分类4)
('978-7-02-000004-1', '时间简史', '斯蒂芬·霍金', '湖南科学技术出版社', '2010-04-01', 4, 45.00, 246, 3, 2, 1, 'B-02-01', 8.8, 145, 1),
('978-7-02-000004-2', '万物简史', '比尔·布莱森', '接力出版社', '2005-02-01', 4, 36.00, 438, 4, 3, 1, 'B-02-02', 8.9, 112, 1),

-- 经济管理 (分类5)
('978-7-02-000005-1', '经济学原理', '曼昆', '北京大学出版社', '2015-05-01', 5, 88.00, 546, 3, 2, 1, 'C-01-01', 8.7, 67, 1),
('978-7-02-000005-2', '从0到1', '彼得·蒂尔', '中信出版社', '2015-01-01', 5, 45.00, 264, 5, 4, 1, 'C-01-02', 8.5, 89, 1),

-- 计算机科学 (分类8)
('978-7-02-000008-1', '深入理解计算机系统', 'Randal E. Bryant', '机械工业出版社', '2016-07-01', 8, 139.00, 738, 4, 2, 2, 'D-01-01', 9.5, 234, 1),
('978-7-02-000008-2', '算法导论', 'Thomas H. Cormen', '机械工业出版社', '2013-01-01', 8, 128.00, 780, 3, 2, 1, 'D-01-02', 9.3, 189, 1),
('978-7-02-000008-3', 'Spring实战', 'Craig Walls', '人民邮电出版社', '2016-04-01', 8, 79.00, 482, 5, 3, 2, 'D-01-03', 8.8, 145, 1),
('978-7-02-000008-4', 'JavaScript高级程序设计', 'Nicholas C. Zakas', '人民邮电出版社', '2020-01-01', 8, 129.00, 888, 6, 4, 2, 'D-01-04', 9.2, 267, 1),

-- 哲学思想 (分类6)
('978-7-02-000006-1', '苏菲的世界', '乔斯坦·贾德', '作家出版社', '2007-10-01', 6, 26.00, 528, 4, 3, 1, 'C-02-01', 8.6, 78, 1),

-- 生活百科 (分类10)
('978-7-02-000010-1', '断舍离', '山下英子', '广西科学技术出版社', '2014-01-01', 10, 32.00, 192, 5, 4, 1, 'E-01-01', 7.8, 56, 1);

-- 测试借阅记录
INSERT INTO borrow_record (user_id, book_id, borrow_time, due_time, return_time, status, overdue_days, overdue_fee) VALUES
-- 当前借阅中
(3, 1, '2026-05-01 10:00:00', '2026-05-31 10:00:00', NULL, 1, 0, 0),
(3, 3, '2026-05-05 14:00:00', '2026-06-04 14:00:00', NULL, 1, 0, 0),
(4, 6, '2026-05-10 09:00:00', '2026-06-09 09:00:00', NULL, 1, 0, 0),
(4, 14, '2026-05-12 11:00:00', '2026-06-11 11:00:00', NULL, 1, 0, 0),
(5, 17, '2026-05-08 15:00:00', '2026-06-07 15:00:00', NULL, 1, 0, 0),
(5, 18, '2026-05-14 10:00:00', '2026-06-13 10:00:00', NULL, 1, 0, 0),
(6, 2, '2026-05-03 09:00:00', '2026-06-02 09:00:00', NULL, 1, 0, 0),

-- 已归还的记录
(3, 8, '2026-03-01 10:00:00', '2026-03-31 10:00:00', '2026-03-25 14:00:00', 2, 0, 0),
(3, 10, '2026-03-15 09:00:00', '2026-04-14 09:00:00', '2026-04-10 11:00:00', 2, 0, 0),
(4, 1, '2026-02-01 10:00:00', '2026-03-02 10:00:00', '2026-02-28 15:00:00', 2, 0, 0),
(4, 15, '2026-03-10 14:00:00', '2026-04-09 14:00:00', '2026-04-05 10:00:00', 2, 0, 0),
(5, 4, '2026-01-15 09:00:00', '2026-02-14 09:00:00', '2026-02-20 11:00:00', 2, 6, 3.00),
(5, 9, '2026-04-01 10:00:00', '2026-05-01 10:00:00', '2026-04-28 14:00:00', 2, 0, 0),
(6, 16, '2026-04-10 11:00:00', '2026-05-10 11:00:00', '2026-05-15 09:00:00', 3, 5, 2.50),

-- 逾期未还
(6, 19, '2026-04-01 10:00:00', '2026-05-01 10:00:00', NULL, 3, 15, 7.50);

-- 测试预约记录
INSERT INTO reservation_record (user_id, book_id, reservation_time, expire_time, status) VALUES
(3, 16, '2026-05-15 10:00:00', '2026-05-17 10:00:00', 1),
(4, 4, '2026-05-16 09:00:00', '2026-05-18 09:00:00', 1);

-- 更新图书的借阅次数（根据借阅记录统计）
UPDATE book_info SET borrowed_count = 2 WHERE id = 1;
UPDATE book_info SET borrowed_count = 2 WHERE id = 2;
UPDATE book_info SET borrowed_count = 2 WHERE id = 3;
UPDATE book_info SET borrowed_count = 1 WHERE id = 4;
UPDATE book_info SET borrowed_count = 1 WHERE id = 6;
UPDATE book_info SET borrowed_count = 1 WHERE id = 8;
UPDATE book_info SET borrowed_count = 1 WHERE id = 9;
UPDATE book_info SET borrowed_count = 1 WHERE id = 10;
UPDATE book_info SET borrowed_count = 1 WHERE id = 14;
UPDATE book_info SET borrowed_count = 1 WHERE id = 15;
UPDATE book_info SET borrowed_count = 2 WHERE id = 16;
UPDATE book_info SET borrowed_count = 1 WHERE id = 17;
UPDATE book_info SET borrowed_count = 2 WHERE id = 18;
UPDATE book_info SET borrowed_count = 1 WHERE id = 19;
