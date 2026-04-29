package com.zhinenggongdan.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhinenggongdan.entity.Ticket;

public interface TicketService extends IService<Ticket> {
    
    Page<Ticket> pageList(Page<Ticket> page, String ticketNo, String title, Long typeId, 
                          Integer status, Integer priority, Long submitUserId, Long handleUserId);
    
    String generateTicketNo();
    
    boolean createTicket(Ticket ticket);
    
    boolean updateTicket(Ticket ticket);
    
    boolean takeTicket(Long ticketId, Long userId);
    
    boolean completeTicket(Long ticketId, String handleContent);
    
    boolean closeTicket(Long ticketId);
    
    Ticket getDetail(Long ticketId);
}
