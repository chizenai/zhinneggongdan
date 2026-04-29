USE zhinenggongdan;

-- 部门数据
INSERT INTO sys_dept (parent_id, dept_name, order_num, leader, phone, email) VALUES
(0, 'HeadOffice', 0, 'CEO', '13800138000', 'admin@company.com'),
(1, 'TechDept', 1, 'ManagerLi', '13800138001', 'tech@company.com'),
(1, 'OpsDept', 2, 'ManagerWang', '13800138002', 'ops@company.com'),
(1, 'CustomerDept', 3, 'ManagerZhao', '13800138003', 'customer@company.com');

-- 角色数据
INSERT INTO sys_role (role_name, role_key, role_sort) VALUES
('SuperAdmin', 'admin', 1),
('Operator', 'operator', 2),
('NormalUser', 'user', 3);

-- 用户数据（密码：123456，BCrypt加密 - $2a$10$Eq/gSSj537VgRg/8M9V.kuZ0hGqg1bNk3Lp5QmR8h9s2t4u6v8y0）
-- 为了简化，先使用简单的测试密码，实际部署时应使用正确的BCrypt加密
INSERT INTO sys_user (user_name, nick_name, email, phone, sex, password, dept_id, status) VALUES
('admin', 'Admin', 'admin@company.com', '13800138000', 0, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 1, 1),
('operator1', 'Operator1', 'operator1@company.com', '13800138004', 0, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 3, 1),
('operator2', 'Operator2', 'operator2@company.com', '13800138005', 0, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 3, 1),
('user1', 'User1', 'user1@company.com', '13800138006', 0, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 4, 1);

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),
(2, 2),
(3, 2),
(4, 3);

-- 工单类型数据
INSERT INTO ticket_type (type_name, type_code, description) VALUES
('DeviceFault', 'device_fault', 'Device running exception or fault'),
('SoftwareIssue', 'software_issue', 'Software installation, configuration or usage issues'),
('NetworkIssue', 'network_issue', 'Network connection, configuration or fault issues'),
('ServiceRequest', 'service_request', 'Service application or consultation'),
('Other', 'other', 'Other types of issues');

-- API配置
INSERT INTO api_config (config_name, config_key, config_value, description, status) VALUES
('ZhipuAI API Key', 'zhipu_api_key', 'addd08212e6a4c5bac910ff38829df27.EJIxlK6HRpZqG0yN', 'Zhipu AI Open Platform API Key', 1),
('ZhipuAI Base URL', 'zhipu_base_url', 'https://open.bigmodel.cn/api/paas/v4', 'Zhipu AI API Base URL', 1);

-- 权限数据
INSERT INTO sys_permission (parent_id, permission_name, permission_key, component, path, icon, order_num, permission_type, visible, status) VALUES
(0, 'Home', 'home', 'Home/index', '/home', 'home', 1, 1, 1, 1),
(0, 'TicketManagement', 'ticket', 'Layout', '/ticket', 'ticket', 2, 0, 1, 1),
(2, 'TicketList', 'ticket:list', 'Ticket/List', '/ticket/list', 'list', 1, 1, 1, 1),
(2, 'CreateTicket', 'ticket:add', 'Ticket/Add', '/ticket/add', 'add', 2, 1, 1, 1),
(0, 'SystemManagement', 'system', 'Layout', '/system', 'system', 3, 0, 1, 1),
(5, 'UserManagement', 'system:user', 'System/User', '/system/user', 'user', 1, 1, 1, 1),
(5, 'RoleManagement', 'system:role', 'System/Role', '/system/role', 'role', 2, 1, 1, 1),
(5, 'DeptManagement', 'system:dept', 'System/Dept', '/system/dept', 'dept', 3, 1, 1, 1),
(5, 'APIConfig', 'system:api', 'System/ApiConfig', '/system/api', 'api', 4, 1, 1, 1),
(0, 'Statistics', 'statistics', 'Layout', '/statistics', 'chart', 4, 0, 1, 1),
(10, 'Dashboard', 'statistics:dashboard', 'Statistics/Dashboard', '/statistics/dashboard', 'dashboard', 1, 1, 1, 1),
(10, 'DataScreen', 'statistics:screen', 'Statistics/Screen', '/statistics/screen', 'screen', 2, 1, 1, 1),
(0, 'Profile', 'profile', 'Layout', '/profile', 'user', 5, 0, 1, 1),
(13, 'PersonalInfo', 'profile:info', 'Profile/Info', '/profile/info', 'info', 1, 1, 1, 1);

-- 角色权限关联
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10), (1, 11), (1, 12), (1, 13), (1, 14),
(2, 1), (2, 2), (2, 3), (2, 4), (2, 13), (2, 14),
(3, 1), (3, 2), (3, 3), (3, 4), (3, 13), (3, 14);
