package com.zhinenggongdan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ticket")
public class Ticket {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String ticketNo;
    
    private String title;
    
    private String content;
    
    private Long typeId;
    
    private Integer priority;
    
    private Integer status;
    
    private String customerName;
    
    private String customerPhone;
    
    private String customerEmail;
    
    private String customerAddress;
    
    private Long submitUserId;
    
    private LocalDateTime submitTime;
    
    private Long handleUserId;
    
    private LocalDateTime handleTime;
    
    private LocalDateTime completeTime;
    
    private LocalDateTime expectedTime;
    
    private String aiAnalysis;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private Integer deleted;
    
    private transient String typeName;
    
    private transient String submitUserName;
    
    private transient String handleUserName;
    
    private transient String statusName;
    
    private transient String priorityName;
}
