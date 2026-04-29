USE zhinenggongdan;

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

-- 用户数据（密码：123456，BCrypt加密）
INSERT INTO sys_user (user_name, nick_name, email, phone, sex, password, dept_id, status) VALUES
('admin', '管理员', 'admin@company.com', '13800138000', 0, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 1, 1),
('operator1', '运维员小王', 'operator1@company.com', '13800138004', 0, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 3, 1),
('operator2', '运维员小李', 'operator2@company.com', '13800138005', 0, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 3, 1),
('user1', '普通用户张三', 'user1@company.com', '13800138006', 0, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 4, 1);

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
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10), (1, 11), (1, 12), (1, 13), (1, 14),
(2, 1), (2, 2), (2, 3), (2, 4), (2, 13), (2, 14),
(3, 1), (3, 2), (3, 3), (3, 4), (3, 13), (3, 14);
