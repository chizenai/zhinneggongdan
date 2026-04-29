package com.zhinenggongdan.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhinenggongdan.entity.Role;

import java.util.List;

public interface RoleService extends IService<Role> {
    
    List<Role> listAll();
    
    Page<Role> pageList(Page<Role> page, String roleName, Integer status);
}
