package com.zhinenggongdan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ticket_attachment")
public class TicketAttachment {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long ticketId;
    
    private String fileName;
    
    private String filePath;
    
    private Long fileSize;
    
    private String fileType;
    
    private Long createUserId;
    
    private LocalDateTime createTime;
}
