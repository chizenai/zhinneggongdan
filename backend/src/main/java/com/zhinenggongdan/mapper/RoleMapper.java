package com.zhinenggongdan.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhinenggongdan.entity.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RoleMapper extends BaseMapper<Role> {
    
    @Select("SELECT p.* FROM sys_permission p " +
            "INNER JOIN sys_role_permission rp ON p.id = rp.permission_id " +
            "WHERE rp.role_id = #{roleId} AND p.deleted = 0")
    List<com.zhinenggongdan.entity.Permission> selectPermissionsByRoleId(@Param("roleId") Long roleId);
    
    @Select("SELECT p.permission_key FROM sys_permission p " +
            "INNER JOIN sys_role_permission rp ON p.id = rp.permission_id " +
            "WHERE rp.role_id = #{roleId} AND p.deleted = 0")
    List<String> selectPermissionKeysByRoleId(@Param("roleId") Long roleId);
}
