package com.zhinenggongdan.dto;

import com.zhinenggongdan.entity.Permission;
import com.zhinenggongdan.entity.Role;
import com.zhinenggongdan.entity.User;
import lombok.Data;

import java.util.List;

@Data
public class LoginResponseDTO {
    
    private String token;
    
    private User user;
    
    private List<Role> roles;
    
    private List<Permission> permissions;
    
    private List<String> roleKeys;
}
