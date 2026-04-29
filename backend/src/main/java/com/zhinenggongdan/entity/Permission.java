package com.zhinenggongdan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("sys_permission")
public class Permission {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long parentId;
    
    private String permissionName;
    
    private String permissionKey;
    
    private String component;
    
    private String path;
    
    private String icon;
    
    private Integer orderNum;
    
    private Integer permissionType;
    
    private Integer visible;
    
    private Integer status;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private Integer deleted;
    
    private transient List<Permission> children;
}
