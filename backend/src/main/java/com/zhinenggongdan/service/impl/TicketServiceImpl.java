package com.zhinenggongdan.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhinenggongdan.entity.Ticket;
import com.zhinenggongdan.entity.TicketRecord;
import com.zhinenggongdan.entity.TicketType;
import com.zhinenggongdan.entity.User;
import com.zhinenggongdan.mapper.TicketMapper;
import com.zhinenggongdan.service.TicketRecordService;
import com.zhinenggongdan.service.TicketService;
import com.zhinenggongdan.service.TicketTypeService;
import com.zhinenggongdan.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class TicketServiceImpl extends ServiceImpl<TicketMapper, Ticket> implements TicketService {
    
    @Autowired
    private TicketMapper ticketMapper;
    
    @Autowired
    private TicketTypeService ticketTypeService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private TicketRecordService ticketRecordService;
    
    @Override
    public Page<Ticket> pageList(Page<Ticket> page, String ticketNo, String title, Long typeId,
                                  Integer status, Integer priority, Long submitUserId, Long handleUserId) {
        LambdaQueryWrapper<Ticket> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Ticket::getDeleted, 0);
        if (StringUtils.isNotBlank(ticketNo)) {
            wrapper.like(Ticket::getTicketNo, ticketNo);
        }
        if (StringUtils.isNotBlank(title)) {
            wrapper.like(Ticket::getTitle, title);
        }
        if (typeId != null) {
            wrapper.eq(Ticket::getTypeId, typeId);
        }
        if (status != null) {
            wrapper.eq(Ticket::getStatus, status);
        }
        if (priority != null) {
            wrapper.eq(Ticket::getPriority, priority);
        }
        if (submitUserId != null) {
            wrapper.eq(Ticket::getSubmitUserId, submitUserId);
        }
        if (handleUserId != null) {
            wrapper.eq(Ticket::getHandleUserId, handleUserId);
        }
        wrapper.orderByDesc(Ticket::getCreateTime);
        Page<Ticket> resultPage = this.page(page, wrapper);
        
        for (Ticket ticket : resultPage.getRecords()) {
            enrichTicketInfo(ticket);
        }
        
        return resultPage;
    }
    
    @Override
    public String generateTicketNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randomStr = IdUtil.randomUUID().substring(0, 6).toUpperCase();
        return "TK" + dateStr + randomStr;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createTicket(Ticket ticket) {
        ticket.setTicketNo(generateTicketNo());
        ticket.setStatus(0);
        ticket.setSubmitTime(LocalDateTime.now());
        ticket.setCreateTime(LocalDateTime.now());
        ticket.setUpdateTime(LocalDateTime.now());
        ticket.setDeleted(0);
        
        boolean saved = this.save(ticket);
        
        if (saved) {
            TicketRecord record = new TicketRecord();
            record.setTicketId(ticket.getId());
            record.setActionType("创建工单");
            record.setActionContent("用户创建了工单");
            record.setCreateUserId(ticket.getSubmitUserId());
            record.setCreateTime(LocalDateTime.now());
            ticketRecordService.save(record);
        }
        
        return saved;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateTicket(Ticket ticket) {
        ticket.setUpdateTime(LocalDateTime.now());
        return this.updateById(ticket);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean takeTicket(Long ticketId, Long userId) {
        Ticket ticket = this.getById(ticketId);
        if (ticket == null || ticket.getStatus() != 0) {
            return false;
        }
        
        ticket.setStatus(1);
        ticket.setHandleUserId(userId);
        ticket.setHandleTime(LocalDateTime.now());
        ticket.setUpdateTime(LocalDateTime.now());
        
        boolean updated = this.updateById(ticket);
        
        if (updated) {
            User user = userService.getById(userId);
            TicketRecord record = new TicketRecord();
            record.setTicketId(ticketId);
            record.setActionType("接单");
            record.setActionContent(user != null ? user.getNickName() + " 接单" : "用户接单");
            record.setCreateUserId(userId);
            record.setCreateTime(LocalDateTime.now());
            ticketRecordService.save(record);
        }
        
        return updated;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeTicket(Long ticketId, String handleContent) {
        Ticket ticket = this.getById(ticketId);
        if (ticket == null || (ticket.getStatus() != 1 && ticket.getStatus() != 2)) {
            return false;
        }
        
        ticket.setStatus(3);
        ticket.setCompleteTime(LocalDateTime.now());
        ticket.setUpdateTime(LocalDateTime.now());
        
        boolean updated = this.updateById(ticket);
        
        if (updated) {
            TicketRecord record = new TicketRecord();
            record.setTicketId(ticketId);
            record.setActionType("完成工单");
            record.setActionContent(handleContent != null ? handleContent : "工单已完成");
            record.setCreateUserId(ticket.getHandleUserId());
            record.setCreateTime(LocalDateTime.now());
            ticketRecordService.save(record);
        }
        
        return updated;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean closeTicket(Long ticketId) {
        Ticket ticket = this.getById(ticketId);
        if (ticket == null) {
            return false;
        }
        
        ticket.setStatus(4);
        ticket.setUpdateTime(LocalDateTime.now());
        
        boolean updated = this.updateById(ticket);
        
        if (updated) {
            TicketRecord record = new TicketRecord();
            record.setTicketId(ticketId);
            record.setActionType("关闭工单");
            record.setActionContent("工单已关闭");
            record.setCreateTime(LocalDateTime.now());
            ticketRecordService.save(record);
        }
        
        return updated;
    }
    
    @Override
    public Ticket getDetail(Long ticketId) {
        Ticket ticket = this.getById(ticketId);
        if (ticket != null) {
            enrichTicketInfo(ticket);
        }
        return ticket;
    }
    
    private void enrichTicketInfo(Ticket ticket) {
        if (ticket.getTypeId() != null) {
            TicketType type = ticketTypeService.getById(ticket.getTypeId());
            if (type != null) {
                ticket.setTypeName(type.getTypeName());
            }
        }
        
        if (ticket.getSubmitUserId() != null) {
            User submitUser = userService.getById(ticket.getSubmitUserId());
            if (submitUser != null) {
                ticket.setSubmitUserName(submitUser.getNickName());
            }
        }
        
        if (ticket.getHandleUserId() != null) {
            User handleUser = userService.getById(ticket.getHandleUserId());
            if (handleUser != null) {
                ticket.setHandleUserName(handleUser.getNickName());
            }
        }
        
        ticket.setStatusName(getStatusName(ticket.getStatus()));
        ticket.setPriorityName(getPriorityName(ticket.getPriority()));
    }
    
    private String getStatusName(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0: return "待分配";
            case 1: return "待处理";
            case 2: return "处理中";
            case 3: return "已完成";
            case 4: return "已关闭";
            default: return "未知";
        }
    }
    
    private String getPriorityName(Integer priority) {
        if (priority == null) return "";
        switch (priority) {
            case 1: return "低";
            case 2: return "中";
            case 3: return "高";
            case 4: return "紧急";
            default: return "未知";
        }
    }
}
