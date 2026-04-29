USE zhinenggongdan;

-- 检查用户角色关联
SELECT u.id, u.user_name, r.id as role_id, r.role_name, r.role_key
FROM sys_user u
LEFT JOIN sys_user_role ur ON u.id = ur.user_id
LEFT JOIN sys_role r ON ur.role_id = r.id;

-- 检查角色表
SELECT * FROM sys_role;

-- 检查用户角色关联表
SELECT * FROM sys_user_role;
