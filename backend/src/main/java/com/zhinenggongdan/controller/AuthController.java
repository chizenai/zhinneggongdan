package com.zhinenggongdan.controller;

import com.zhinenggongdan.common.Result;
import com.zhinenggongdan.dto.LoginDTO;
import com.zhinenggongdan.dto.LoginResponseDTO;
import com.zhinenggongdan.entity.Permission;
import com.zhinenggongdan.entity.User;
import com.zhinenggongdan.service.PermissionService;
import com.zhinenggongdan.service.UserService;
import com.zhinenggongdan.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PermissionService permissionService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping("/login")
    public Result<LoginResponseDTO> login(@Valid @RequestBody LoginDTO loginDTO) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword())
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        User user = userService.getByUserName(loginDTO.getUsername());
        
        String token = jwtUtil.generateToken(user.getId(), user.getUserName());
        
        List<Permission> permissions = permissionService.getByUserId(user.getId());
        
        LoginResponseDTO response = new LoginResponseDTO();
        response.setToken(token);
        user.setPassword(null);
        response.setUser(user);
        response.setRoles(user.getRoles());
        response.setRoleKeys(user.getRoleKeys());
        response.setPermissions(permissions);
        
        return Result.success(response);
    }
    
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        return Result.success();
    }
    
    @GetMapping("/info")
    public Result<LoginResponseDTO> getInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        User user = userService.getInfoById(userId);
        if (user == null) {
            return Result.error(401, "用户不存在");
        }
        
        List<Permission> permissions = permissionService.getByUserId(userId);
        
        LoginResponseDTO response = new LoginResponseDTO();
        response.setUser(user);
        response.setRoles(user.getRoles());
        response.setRoleKeys(user.getRoleKeys());
        response.setPermissions(permissions);
        
        return Result.success(response);
    }
}
