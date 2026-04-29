package com.zhinenggongdan.security;

import com.zhinenggongdan.entity.Role;
import com.zhinenggongdan.entity.User;
import com.zhinenggongdan.mapper.UserMapper;
import com.zhinenggongdan.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    
    @Autowired
    private UserService userService;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userService.getByUserName(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }
        
        if (user.getStatus() == 0) {
            throw new UsernameNotFoundException("用户已被禁用");
        }
        
        List<GrantedAuthority> authorities = new ArrayList<>();
        if (user.getRoleKeys() != null) {
            for (String roleKey : user.getRoleKeys()) {
                authorities.add(new SimpleGrantedAuthority("ROLE_" + roleKey));
            }
        }
        
        return new org.springframework.security.core.userdetails.User(
                user.getUserName(),
                user.getPassword(),
                authorities
        );
    }
}
