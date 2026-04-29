package com.zhinenggongdan.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhinenggongdan.common.Result;
import com.zhinenggongdan.entity.User;
import com.zhinenggongdan.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Page<User>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) Integer status) {
        
        Page<User> page = new Page<>(pageNum, pageSize);
        Page<User> result = userService.pageList(page, userName, phone, deptId, status);
        
        for (User user : result.getRecords()) {
            user.setPassword(null);
        }
        
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('admin')")
    public Result<User> getById(@PathVariable Long id) {
        User user = userService.getInfoById(id);
        return Result.success(user);
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Void> save(@RequestBody User user) {
        boolean success = userService.saveUser(user);
        return success ? Result.success() : Result.error("保存失败");
    }
    
    @PutMapping
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Void> update(@RequestBody User user) {
        user.setPassword(null);
        boolean success = userService.updateUser(user);
        return success ? Result.success() : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Void> delete(@PathVariable Long id) {
        User user = new User();
        user.setId(id);
        user.setDeleted(1);
        boolean success = userService.updateById(user);
        return success ? Result.success() : Result.error("删除失败");
    }
    
    @PutMapping("/reset-password")
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Void> resetPassword(@RequestParam Long userId, @RequestParam String newPassword) {
        boolean success = userService.resetPassword(userId, newPassword);
        return success ? Result.success() : Result.error("重置密码失败");
    }
    
    @GetMapping("/profile")
    public Result<User> getProfile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getInfoById(userId);
        return Result.success(user);
    }
    
    @PutMapping("/profile")
    public Result<Void> updateProfile(HttpServletRequest request, @RequestBody User user) {
        Long userId = (Long) request.getAttribute("userId");
        user.setId(userId);
        user.setPassword(null);
        user.setStatus(null);
        user.setDeleted(null);
        boolean success = userService.updateUser(user);
        return success ? Result.success() : Result.error("更新失败");
    }
    
    @PutMapping("/change-password")
    public Result<Void> changePassword(HttpServletRequest request,
                                        @RequestParam String oldPassword,
                                        @RequestParam String newPassword) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getById(userId);
        
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        org.springframework.security.crypto.password.PasswordEncoder encoder = 
                new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
        
        if (!encoder.matches(oldPassword, user.getPassword())) {
            return Result.error("原密码错误");
        }
        
        boolean success = userService.resetPassword(userId, newPassword);
        return success ? Result.success() : Result.error("修改密码失败");
    }
}
