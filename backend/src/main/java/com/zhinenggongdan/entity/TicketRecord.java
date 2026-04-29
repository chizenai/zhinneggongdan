package com.zhinenggongdan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ticket_record")
public class TicketRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long ticketId;
    
    private String actionType;
    
    private String actionContent;
    
    private Long createUserId;
    
    private LocalDateTime createTime;
    
    private transient String createUserName;
}
