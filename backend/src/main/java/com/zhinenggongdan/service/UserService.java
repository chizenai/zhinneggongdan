package com.zhinenggongdan.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhinenggongdan.entity.User;

public interface UserService extends IService<User> {
    
    User getByUserName(String userName);
    
    User getInfoById(Long userId);
    
    Page<User> pageList(Page<User> page, String userName, String phone, Long deptId, Integer status);
    
    boolean saveUser(User user);
    
    boolean updateUser(User user);
    
    boolean resetPassword(Long userId, String newPassword);
}
