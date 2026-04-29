package com.zhinenggongdan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("api_config")
public class ApiConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String configName;
    
    private String configKey;
    
    private String configValue;
    
    private String description;
    
    private Integer status;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
