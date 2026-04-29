package com.zhinenggongdan.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhinenggongdan.common.Result;
import com.zhinenggongdan.entity.Role;
import com.zhinenggongdan.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/role")
public class RoleController {
    
    @Autowired
    private RoleService roleService;
    
    @GetMapping("/all")
    public Result<List<Role>> listAll() {
        List<Role> roles = roleService.listAll();
        return Result.success(roles);
    }
    
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Page<Role>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) Integer status) {
        
        Page<Role> page = new Page<>(pageNum, pageSize);
        Page<Role> result = roleService.pageList(page, roleName, status);
        return Result.success(result, result.getTotal());
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Role> getById(@PathVariable Long id) {
        Role role = roleService.getById(id);
        return Result.success(role);
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Void> save(@RequestBody Role role) {
        boolean success = roleService.save(role);
        return success ? Result.success() : Result.error("保存失败");
    }
    
    @PutMapping
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Void> update(@RequestBody Role role) {
        boolean success = roleService.updateById(role);
        return success ? Result.success() : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Void> delete(@PathVariable Long id) {
        Role role = new Role();
        role.setId(id);
        role.setDeleted(1);
        boolean success = roleService.updateById(role);
        return success ? Result.success() : Result.error("删除失败");
    }
}
