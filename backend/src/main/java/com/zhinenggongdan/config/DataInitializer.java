package com.zhinenggongdan.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhinenggongdan.entity.Role;
import com.zhinenggongdan.entity.User;
import com.zhinenggongdan.mapper.RoleMapper;
import com.zhinenggongdan.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private RoleMapper roleMapper;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Override
    @Transactional
    public void run(String... args) {
        initRoles();
        initAdminUser();
        initUserRoleRelations();
    }
    
    private void initRoles() {
        LambdaQueryWrapper<Role> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(Role::getRoleKey, "admin");
        Role adminRole = roleMapper.selectOne(roleWrapper);
        
        if (adminRole == null) {
            adminRole = new Role();
            adminRole.setRoleName("SuperAdmin");
            adminRole.setRoleKey("admin");
            adminRole.setRoleSort(1);
            adminRole.setStatus(1);
            adminRole.setCreateTime(LocalDateTime.now());
            adminRole.setUpdateTime(LocalDateTime.now());
            adminRole.setDeleted(0);
            roleMapper.insert(adminRole);
        }
        
        LambdaQueryWrapper<Role> operatorRoleWrapper = new LambdaQueryWrapper<>();
        operatorRoleWrapper.eq(Role::getRoleKey, "operator");
        Role operatorRole = roleMapper.selectOne(operatorRoleWrapper);
        
        if (operatorRole == null) {
            operatorRole = new Role();
            operatorRole.setRoleName("Operator");
            operatorRole.setRoleKey("operator");
            operatorRole.setRoleSort(2);
            operatorRole.setStatus(1);
            operatorRole.setCreateTime(LocalDateTime.now());
            operatorRole.setUpdateTime(LocalDateTime.now());
            operatorRole.setDeleted(0);
            roleMapper.insert(operatorRole);
        }
        
        LambdaQueryWrapper<Role> userRoleWrapper = new LambdaQueryWrapper<>();
        userRoleWrapper.eq(Role::getRoleKey, "user");
        Role userRole = roleMapper.selectOne(userRoleWrapper);
        
        if (userRole == null) {
            userRole = new Role();
            userRole.setRoleName("NormalUser");
            userRole.setRoleKey("user");
            userRole.setRoleSort(3);
            userRole.setStatus(1);
            userRole.setCreateTime(LocalDateTime.now());
            userRole.setUpdateTime(LocalDateTime.now());
            userRole.setDeleted(0);
            roleMapper.insert(userRole);
        }
    }
    
    private void initAdminUser() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(User::getUserName, "admin");
        User adminUser = userMapper.selectOne(userWrapper);
        
        String encodedPassword = encoder.encode("123456");
        System.out.println("========================================");
        System.out.println("Generated password hash for '123456': " + encodedPassword);
        System.out.println("========================================");
        
        if (adminUser == null) {
            adminUser = new User();
            adminUser.setUserName("admin");
            adminUser.setNickName("Admin");
            adminUser.setPassword(encodedPassword);
            adminUser.setEmail("admin@company.com");
            adminUser.setPhone("13800138000");
            adminUser.setSex(0);
            adminUser.setAvatar("");
            adminUser.setDeptId(1L);
            adminUser.setStatus(1);
            adminUser.setCreateTime(LocalDateTime.now());
            adminUser.setUpdateTime(LocalDateTime.now());
            adminUser.setDeleted(0);
            userMapper.insert(adminUser);
            System.out.println("========================================");
            System.out.println("Default admin user created:");
            System.out.println("Username: admin");
            System.out.println("Password: 123456");
            System.out.println("========================================");
        } else {
            adminUser.setPassword(encodedPassword);
            adminUser.setUpdateTime(LocalDateTime.now());
            userMapper.updateById(adminUser);
            System.out.println("========================================");
            System.out.println("Admin user password updated to: 123456");
            System.out.println("========================================");
        }
        
        LambdaQueryWrapper<User> operator1Wrapper = new LambdaQueryWrapper<>();
        operator1Wrapper.eq(User::getUserName, "operator1");
        User operator1 = userMapper.selectOne(operator1Wrapper);
        
        if (operator1 == null) {
            operator1 = new User();
            operator1.setUserName("operator1");
            operator1.setNickName("Operator1");
            operator1.setPassword(encodedPassword);
            operator1.setEmail("operator1@company.com");
            operator1.setPhone("13800138004");
            operator1.setSex(0);
            operator1.setAvatar("");
            operator1.setDeptId(3L);
            operator1.setStatus(1);
            operator1.setCreateTime(LocalDateTime.now());
            operator1.setUpdateTime(LocalDateTime.now());
            operator1.setDeleted(0);
            userMapper.insert(operator1);
        } else {
            operator1.setPassword(encodedPassword);
            operator1.setUpdateTime(LocalDateTime.now());
            userMapper.updateById(operator1);
        }
        
        LambdaQueryWrapper<User> user1Wrapper = new LambdaQueryWrapper<>();
        user1Wrapper.eq(User::getUserName, "user1");
        User user1 = userMapper.selectOne(user1Wrapper);
        
        if (user1 == null) {
            user1 = new User();
            user1.setUserName("user1");
            user1.setNickName("User1");
            user1.setPassword(encodedPassword);
            user1.setEmail("user1@company.com");
            user1.setPhone("13800138006");
            user1.setSex(0);
            user1.setAvatar("");
            user1.setDeptId(4L);
            user1.setStatus(1);
            user1.setCreateTime(LocalDateTime.now());
            user1.setUpdateTime(LocalDateTime.now());
            user1.setDeleted(0);
            userMapper.insert(user1);
        } else {
            user1.setPassword(encodedPassword);
            user1.setUpdateTime(LocalDateTime.now());
            userMapper.updateById(user1);
        }
    }
    
    private void initUserRoleRelations() {
        LambdaQueryWrapper<Role> adminRoleWrapper = new LambdaQueryWrapper<>();
        adminRoleWrapper.eq(Role::getRoleKey, "admin");
        Role adminRole = roleMapper.selectOne(adminRoleWrapper);
        
        LambdaQueryWrapper<Role> operatorRoleWrapper = new LambdaQueryWrapper<>();
        operatorRoleWrapper.eq(Role::getRoleKey, "operator");
        Role operatorRole = roleMapper.selectOne(operatorRoleWrapper);
        
        LambdaQueryWrapper<Role> userRoleWrapper = new LambdaQueryWrapper<>();
        userRoleWrapper.eq(Role::getRoleKey, "user");
        Role userRole = roleMapper.selectOne(userRoleWrapper);
        
        LambdaQueryWrapper<User> adminUserWrapper = new LambdaQueryWrapper<>();
        adminUserWrapper.eq(User::getUserName, "admin");
        User adminUser = userMapper.selectOne(adminUserWrapper);
        
        LambdaQueryWrapper<User> operator1Wrapper = new LambdaQueryWrapper<>();
        operator1Wrapper.eq(User::getUserName, "operator1");
        User operator1 = userMapper.selectOne(operator1Wrapper);
        
        LambdaQueryWrapper<User> user1Wrapper = new LambdaQueryWrapper<>();
        user1Wrapper.eq(User::getUserName, "user1");
        User user1 = userMapper.selectOne(user1Wrapper);
        
        if (adminRole != null && adminUser != null) {
            addUserRoleRelation(adminUser.getId(), adminRole.getId());
        }
        
        if (operatorRole != null && operator1 != null) {
            addUserRoleRelation(operator1.getId(), operatorRole.getId());
        }
        
        if (userRole != null && user1 != null) {
            addUserRoleRelation(user1.getId(), userRole.getId());
        }
        
        System.out.println("========================================");
        System.out.println("User role relations initialized");
        System.out.println("========================================");
    }
    
    private void addUserRoleRelation(Long userId, Long roleId) {
        try {
            String checkSql = "SELECT COUNT(*) FROM sys_user_role WHERE user_id = ? AND role_id = ?";
            Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class, userId, roleId);
            
            if (count == null || count == 0) {
                String insertSql = "INSERT INTO sys_user_role (user_id, role_id) VALUES (?, ?)";
                jdbcTemplate.update(insertSql, userId, roleId);
                System.out.println("Added user-role relation: user_id=" + userId + ", role_id=" + roleId);
            } else {
                System.out.println("User-role relation already exists: user_id=" + userId + ", role_id=" + roleId);
            }
        } catch (Exception e) {
            System.err.println("Error adding user-role relation: " + e.getMessage());
        }
    }
}
