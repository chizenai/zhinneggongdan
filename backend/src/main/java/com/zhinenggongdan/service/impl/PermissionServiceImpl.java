package com.zhinenggongdan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhinenggongdan.entity.Permission;
import com.zhinenggongdan.entity.Role;
import com.zhinenggongdan.entity.User;
import com.zhinenggongdan.mapper.PermissionMapper;
import com.zhinenggongdan.mapper.RoleMapper;
import com.zhinenggongdan.mapper.UserMapper;
import com.zhinenggongdan.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private RoleMapper roleMapper;
    
    @Override
    public List<Permission> listWithChildren() {
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Permission::getDeleted, 0).eq(Permission::getStatus, 1);
        wrapper.orderByAsc(Permission::getOrderNum);
        List<Permission> allPermissions = this.list(wrapper);
        
        Map<Long, List<Permission>> parentMap = allPermissions.stream()
                .collect(Collectors.groupingBy(Permission::getParentId));
        
        allPermissions.forEach(perm -> perm.setChildren(parentMap.getOrDefault(perm.getId(), new ArrayList<>())));
        
        return allPermissions.stream()
                .filter(perm -> perm.getParentId() == 0)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Permission> getByUserId(Long userId) {
        List<String> permissionKeys = getPermissionKeysByUserId(userId);
        if (permissionKeys.isEmpty()) {
            return new ArrayList<>();
        }
        
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Permission::getPermissionKey, permissionKeys);
        wrapper.eq(Permission::getDeleted, 0).eq(Permission::getStatus, 1);
        wrapper.orderByAsc(Permission::getOrderNum);
        List<Permission> allPermissions = this.list(wrapper);
        
        Set<Long> allIds = new HashSet<>();
        collectParentIds(allPermissions, allIds);
        
        if (!allIds.isEmpty()) {
            LambdaQueryWrapper<Permission> parentWrapper = new LambdaQueryWrapper<>();
            parentWrapper.in(Permission::getId, allIds);
            parentWrapper.eq(Permission::getDeleted, 0).eq(Permission::getStatus, 1);
            List<Permission> parentPermissions = this.list(parentWrapper);
            allPermissions.addAll(parentPermissions);
        }
        
        allPermissions = allPermissions.stream()
                .distinct()
                .sorted((p1, p2) -> p1.getOrderNum() - p2.getOrderNum())
                .collect(Collectors.toList());
        
        Map<Long, List<Permission>> parentMap = allPermissions.stream()
                .collect(Collectors.groupingBy(Permission::getParentId));
        
        allPermissions.forEach(perm -> perm.setChildren(parentMap.getOrDefault(perm.getId(), new ArrayList<>())));
        
        return allPermissions.stream()
                .filter(perm -> perm.getParentId() == 0)
                .collect(Collectors.toList());
    }
    
    private void collectParentIds(List<Permission> permissions, Set<Long> allIds) {
        for (Permission perm : permissions) {
            if (perm.getParentId() != null && perm.getParentId() > 0) {
                allIds.add(perm.getParentId());
            }
        }
    }
    
    @Override
    public List<String> getPermissionKeysByUserId(Long userId) {
        return userMapper.selectPermissionsByUserId(userId);
    }
}
