package com.zhinenggongdan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhinenggongdan.entity.Role;
import com.zhinenggongdan.entity.User;
import com.zhinenggongdan.mapper.RoleMapper;
import com.zhinenggongdan.mapper.UserMapper;
import com.zhinenggongdan.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private RoleMapper roleMapper;
    
    @Override
    public User getByUserName(String userName) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUserName, userName).eq(User::getDeleted, 0);
        User user = this.getOne(wrapper);
        if (user != null) {
            user.setRoles(userMapper.selectRolesByUserId(user.getId()));
            user.setRoleKeys(userMapper.selectRoleKeysByUserId(user.getId()));
        }
        return user;
    }
    
    @Override
    public User getInfoById(Long userId) {
        User user = this.getById(userId);
        if (user != null) {
            user.setPassword(null);
            user.setRoles(userMapper.selectRolesByUserId(user.getId()));
            user.setRoleKeys(userMapper.selectRoleKeysByUserId(user.getId()));
        }
        return user;
    }
    
    @Override
    public Page<User> pageList(Page<User> page, String userName, String phone, Long deptId, Integer status) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getDeleted, 0);
        if (StringUtils.isNotBlank(userName)) {
            wrapper.like(User::getUserName, userName);
        }
        if (StringUtils.isNotBlank(phone)) {
            wrapper.like(User::getPhone, phone);
        }
        if (deptId != null) {
            wrapper.eq(User::getDeptId, deptId);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreateTime);
        return this.page(page, wrapper);
    }
    
    @Override
    public boolean saveUser(User user) {
        user.setPassword(new BCryptPasswordEncoder().encode(user.getPassword()));
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setDeleted(0);
        return this.save(user);
    }
    
    @Override
    public boolean updateUser(User user) {
        user.setUpdateTime(LocalDateTime.now());
        return this.updateById(user);
    }
    
    @Override
    public boolean resetPassword(Long userId, String newPassword) {
        User user = new User();
        user.setId(userId);
        user.setPassword(new BCryptPasswordEncoder().encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        return this.updateById(user);
    }
}
