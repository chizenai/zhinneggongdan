-- 创建数据库
CREATE DATABASE IF NOT EXISTS zhinenggongdan DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE zhinenggongdan;

-- 部门表
CREATE TABLE IF NOT EXISTS sys_dept (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '部门ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父部门ID',
    dept_name VARCHAR(50) NOT NULL COMMENT '部门名称',
    order_num INT DEFAULT 0 COMMENT '显示顺序',
    leader VARCHAR(20) COMMENT '负责人',
    phone VARCHAR(11) COMMENT '联系电话',
    email VARCHAR(50) COMMENT '邮箱',
    status TINYINT DEFAULT 1 COMMENT '状态（0停用 1正常）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(30) NOT NULL COMMENT '角色名称',
    role_key VARCHAR(100) NOT NULL COMMENT '角色权限字符串',
    role_sort INT DEFAULT 0 COMMENT '显示顺序',
    status TINYINT DEFAULT 1 COMMENT '状态（0停用 1正常）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    user_name VARCHAR(30) NOT NULL COMMENT '用户账号',
    nick_name VARCHAR(30) NOT NULL COMMENT '用户昵称',
    email VARCHAR(50) DEFAULT '' COMMENT '用户邮箱',
    phone VARCHAR(11) DEFAULT '' COMMENT '手机号码',
    sex TINYINT DEFAULT 0 COMMENT '用户性别（0男 1女 2未知）',
    avatar VARCHAR(255) DEFAULT '' COMMENT '头像地址',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    dept_id BIGINT COMMENT '部门ID',
    status TINYINT DEFAULT 1 COMMENT '帐号状态（0停用 1正常）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    UNIQUE KEY uk_user_name (user_name, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户和角色关联表';

-- 权限表
CREATE TABLE IF NOT EXISTS sys_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '权限ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父权限ID',
    permission_name VARCHAR(50) NOT NULL COMMENT '权限名称',
    permission_key VARCHAR(100) COMMENT '权限标识',
    component VARCHAR(255) COMMENT '组件路径',
    path VARCHAR(255) COMMENT '路由地址',
    icon VARCHAR(100) DEFAULT '#' COMMENT '图标',
    order_num INT DEFAULT 0 COMMENT '显示顺序',
    permission_type TINYINT DEFAULT 0 COMMENT '权限类型（0目录 1菜单 2按钮）',
    visible TINYINT DEFAULT 1 COMMENT '菜单状态（0隐藏 1显示）',
    status TINYINT DEFAULT 1 COMMENT '菜单状态（0停用 1正常）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS sys_role_permission (
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    PRIMARY KEY (role_id, permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色和权限关联表';

-- 工单类型表
CREATE TABLE IF NOT EXISTS ticket_type (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '类型ID',
    type_name VARCHAR(50) NOT NULL COMMENT '类型名称',
    type_code VARCHAR(50) NOT NULL COMMENT '类型编码',
    description VARCHAR(255) COMMENT '类型描述',
    status TINYINT DEFAULT 1 COMMENT '状态（0停用 1正常）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单类型表';

-- 工单表
CREATE TABLE IF NOT EXISTS ticket (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '工单ID',
    ticket_no VARCHAR(50) NOT NULL COMMENT '工单编号',
    title VARCHAR(100) NOT NULL COMMENT '工单标题',
    content TEXT COMMENT '工单内容',
    type_id BIGINT COMMENT '工单类型ID',
    priority TINYINT DEFAULT 1 COMMENT '优先级（1低 2中 3高 4紧急）',
    status TINYINT DEFAULT 0 COMMENT '状态（0待分配 1待处理 2处理中 3已完成 4已关闭）',
    customer_name VARCHAR(50) COMMENT '客户名称',
    customer_phone VARCHAR(11) COMMENT '客户电话',
    customer_email VARCHAR(50) COMMENT '客户邮箱',
    customer_address VARCHAR(255) COMMENT '客户地址',
    submit_user_id BIGINT COMMENT '提交用户ID',
    submit_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    handle_user_id BIGINT COMMENT '处理用户ID',
    handle_time DATETIME COMMENT '处理时间',
    complete_time DATETIME COMMENT '完成时间',
    expected_time DATETIME COMMENT '期望完成时间',
    ai_analysis TEXT COMMENT 'AI分析结果',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    UNIQUE KEY uk_ticket_no (ticket_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单表';

-- 工单处理记录表
CREATE TABLE IF NOT EXISTS ticket_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    ticket_id BIGINT NOT NULL COMMENT '工单ID',
    action_type VARCHAR(50) NOT NULL COMMENT '操作类型',
    action_content TEXT COMMENT '操作内容',
    create_user_id BIGINT COMMENT '操作用户ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单处理记录表';

-- 工单附件表
CREATE TABLE IF NOT EXISTS ticket_attachment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '附件ID',
    ticket_id BIGINT NOT NULL COMMENT '工单ID',
    file_name VARCHAR(255) NOT NULL COMMENT '文件名',
    file_path VARCHAR(255) NOT NULL COMMENT '文件路径',
    file_size BIGINT COMMENT '文件大小',
    file_type VARCHAR(50) COMMENT '文件类型',
    create_user_id BIGINT COMMENT '上传用户ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单附件表';

-- API配置表
CREATE TABLE IF NOT EXISTS api_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    config_name VARCHAR(50) NOT NULL COMMENT '配置名称',
    config_key VARCHAR(100) NOT NULL COMMENT '配置键',
    config_value VARCHAR(500) COMMENT '配置值',
    description VARCHAR(255) COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态（0停用 1正常）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='API配置表';

-- 初始化数据
-- 部门数据
INSERT INTO sys_dept (parent_id, dept_name, order_num, leader, phone, email) VALUES
(0, '总公司', 0, '张总', '13800138000', 'admin@company.com'),
(1, '技术部', 1, '李经理', '13800138001', 'tech@company.com'),
(1, '运维部', 2, '王经理', '13800138002', 'ops@company.com'),
(1, '客服部', 3, '赵经理', '13800138003', 'customer@company.com');

-- 角色数据
INSERT INTO sys_role (role_name, role_key, role_sort) VALUES
('超级管理员', 'admin', 1),
('运维员', 'operator', 2),
('普通用户', 'user', 3);

-- 用户数据（密码：123456，使用BCrypt加密）
INSERT INTO sys_user (user_name, nick_name, email, phone, sex, password, dept_id, status) VALUES
('admin', '管理员', 'admin@company.com', '13800138000', 0, '$2a$10$Eq/gSSj537VgRg/8M9V.kuZ0hGqg1bNk3Lp5QmR8h9s2t4u6v8y0', 1, 1),
('operator1', '运维员小王', 'operator1@company.com', '13800138004', 0, '$2a$10$Eq/gSSj537VgRg/8M9V.kuZ0hGqg1bNk3Lp5QmR8h9s2t4u6v8y0', 3, 1),
('operator2', '运维员小李', 'operator2@company.com', '13800138005', 0, '$2a$10$Eq/gSSj537VgRg/8M9V.kuZ0hGqg1bNk3Lp5QmR8h9s2t4u6v8y0', 3, 1),
('user1', '普通用户张三', 'user1@company.com', '13800138006', 0, '$2a$10$Eq/gSSj537VgRg/8M9V.kuZ0hGqg1bNk3Lp5QmR8h9s2t4u6v8y0', 4, 1);

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),
(2, 2),
(3, 2),
(4, 3);

-- 工单类型数据
INSERT INTO ticket_type (type_name, type_code, description) VALUES
('设备故障', 'device_fault', '设备运行异常或故障'),
('软件问题', 'software_issue', '软件安装、配置或使用问题'),
('网络问题', 'network_issue', '网络连接、配置或故障问题'),
('服务请求', 'service_request', '服务申请或咨询'),
('其他', 'other', '其他类型的问题');

-- API配置
INSERT INTO api_config (config_name, config_key, config_value, description, status) VALUES
('智谱AI API密钥', 'zhipu_api_key', 'addd08212e6a4c5bac910ff38829df27.EJIxlK6HRpZqG0yN', '智谱AI开放平台API密钥', 1),
('智谱AI Base URL', 'zhipu_base_url', 'https://open.bigmodel.cn/api/paas/v4', '智谱AI API基础URL', 1);

-- 权限数据
INSERT INTO sys_permission (parent_id, permission_name, permission_key, component, path, icon, order_num, permission_type, visible, status) VALUES
(0, '首页', 'home', 'Home/index', '/home', 'home', 1, 1, 1, 1),
(0, '工单管理', 'ticket', 'Layout', '/ticket', 'ticket', 2, 0, 1, 1),
(2, '工单列表', 'ticket:list', 'Ticket/List', '/ticket/list', 'list', 1, 1, 1, 1),
(2, '新建工单', 'ticket:add', 'Ticket/Add', '/ticket/add', 'add', 2, 1, 1, 1),
(0, '系统管理', 'system', 'Layout', '/system', 'system', 3, 0, 1, 1),
(5, '用户管理', 'system:user', 'System/User', '/system/user', 'user', 1, 1, 1, 1),
(5, '角色管理', 'system:role', 'System/Role', '/system/role', 'role', 2, 1, 1, 1),
(5, '部门管理', 'system:dept', 'System/Dept', '/system/dept', 'dept', 3, 1, 1, 1),
(5, 'API配置', 'system:api', 'System/ApiConfig', '/system/api', 'api', 4, 1, 1, 1),
(0, '数据统计', 'statistics', 'Layout', '/statistics', 'chart', 4, 0, 1, 1),
(10, '数据看板', 'statistics:dashboard', 'Statistics/Dashboard', '/statistics/dashboard', 'dashboard', 1, 1, 1, 1),
(10, '大屏展示', 'statistics:screen', 'Statistics/Screen', '/statistics/screen', 'screen', 2, 1, 1, 1),
(0, '个人中心', 'profile', 'Layout', '/profile', 'user', 5, 0, 1, 1),
(13, '个人信息', 'profile:info', 'Profile/Info', '/profile/info', 'info', 1, 1, 1, 1);

-- 角色权限关联
-- 管理员拥有所有权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission;

-- 运维员权限
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(2, 1), (2, 2), (2, 3), (2, 4), (2, 13), (2, 14);

-- 普通用户权限
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(3, 1), (3, 2), (3, 3), (3, 4), (3, 13), (3, 14);
