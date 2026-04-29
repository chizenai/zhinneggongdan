package com.zhinenggongdan.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhinenggongdan.common.Result;
import com.zhinenggongdan.entity.Ticket;
import com.zhinenggongdan.entity.TicketRecord;
import com.zhinenggongdan.service.TicketRecordService;
import com.zhinenggongdan.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/ticket")
public class TicketController {
    
    @Autowired
    private TicketService ticketService;
    
    @Autowired
    private TicketRecordService ticketRecordService;
    
    @GetMapping("/list")
    public Result<Page<Ticket>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String ticketNo,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long typeId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer priority,
            @RequestParam(required = false) Long submitUserId,
            @RequestParam(required = false) Long handleUserId,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        
        Page<Ticket> page = new Page<>(pageNum, pageSize);
        Page<Ticket> result = ticketService.pageList(
                page, ticketNo, title, typeId, status, priority, 
                submitUserId, handleUserId);
        
        return Result.success(result, result.getTotal());
    }
    
    @GetMapping("/{id}")
    public Result<Ticket> getById(@PathVariable Long id) {
        Ticket ticket = ticketService.getDetail(id);
        return Result.success(ticket);
    }
    
    @PostMapping
    public Result<Ticket> create(@RequestBody Ticket ticket, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        ticket.setSubmitUserId(userId);
        
        boolean success = ticketService.createTicket(ticket);
        return success ? Result.success(ticket) : Result.error("创建工单失败");
    }
    
    @PutMapping
    public Result<Void> update(@RequestBody Ticket ticket) {
        boolean success = ticketService.updateTicket(ticket);
        return success ? Result.success() : Result.error("更新工单失败");
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Ticket ticket = new Ticket();
        ticket.setId(id);
        ticket.setDeleted(1);
        boolean success = ticketService.updateById(ticket);
        return success ? Result.success() : Result.error("删除失败");
    }
    
    @PostMapping("/take/{id}")
    @PreAuthorize("hasAnyRole('admin', 'operator')")
    public Result<Void> takeTicket(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean success = ticketService.takeTicket(id, userId);
        return success ? Result.success() : Result.error("接单失败");
    }
    
    @PostMapping("/complete/{id}")
    @PreAuthorize("hasAnyRole('admin', 'operator')")
    public Result<Void> completeTicket(@PathVariable Long id, 
                                        @RequestParam(required = false) String handleContent) {
        boolean success = ticketService.completeTicket(id, handleContent);
        return success ? Result.success() : Result.error("完成工单失败");
    }
    
    @PostMapping("/close/{id}")
    public Result<Void> closeTicket(@PathVariable Long id) {
        boolean success = ticketService.closeTicket(id);
        return success ? Result.success() : Result.error("关闭工单失败");
    }
    
    @GetMapping("/{id}/records")
    public Result<List<TicketRecord>> getRecords(@PathVariable Long id) {
        List<TicketRecord> records = ticketRecordService.getByTicketId(id);
        return Result.success(records);
    }
    
    @GetMapping("/my")
    public Result<Page<Ticket>> myTickets(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        
        Page<Ticket> page = new Page<>(pageNum, pageSize);
        Page<Ticket> result = ticketService.pageList(
                page, null, null, null, status, null, 
                userId, null);
        
        return Result.success(result, result.getTotal());
    }
    
    @GetMapping("/my-handle")
    @PreAuthorize("hasAnyRole('admin', 'operator')")
    public Result<Page<Ticket>> myHandleTickets(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        
        Page<Ticket> page = new Page<>(pageNum, pageSize);
        Page<Ticket> result = ticketService.pageList(
                page, null, null, null, status, null, 
                null, userId);
        
        return Result.success(result, result.getTotal());
    }
}
