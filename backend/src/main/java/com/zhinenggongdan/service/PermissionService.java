package com.zhinenggongdan.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhinenggongdan.entity.Permission;

import java.util.List;

public interface PermissionService extends IService<Permission> {
    
    List<Permission> listWithChildren();
    
    List<Permission> getByUserId(Long userId);
    
    List<String> getPermissionKeysByUserId(Long userId);
}
