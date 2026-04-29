package com.zhinenggongdan.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhinenggongdan.common.Result;
import com.zhinenggongdan.entity.Ticket;
import com.zhinenggongdan.entity.User;
import com.zhinenggongdan.service.TicketService;
import com.zhinenggongdan.service.TicketTypeService;
import com.zhinenggongdan.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {
    
    @Autowired
    private TicketService ticketService;
    
    @Autowired
    private TicketTypeService ticketTypeService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboardData() {
        Map<String, Object> data = new HashMap<>();
        
        long totalTickets = ticketService.count(
                new LambdaQueryWrapper<Ticket>().eq(Ticket::getDeleted, 0)
        );
        data.put("totalTickets", totalTickets);
        
        long pendingTickets = ticketService.count(
                new LambdaQueryWrapper<Ticket>()
                        .eq(Ticket::getDeleted, 0)
                        .in(Ticket::getStatus, 0, 1, 2)
        );
        data.put("pendingTickets", pendingTickets);
        
        long completedTickets = ticketService.count(
                new LambdaQueryWrapper<Ticket>()
                        .eq(Ticket::getDeleted, 0)
                        .eq(Ticket::getStatus, 3)
        );
        data.put("completedTickets", completedTickets);
        
        long totalUsers = userService.count(
                new LambdaQueryWrapper<User>().eq(User::getDeleted, 0)
        );
        data.put("totalUsers", totalUsers);
        
        List<Map<String, Object>> statusDistribution = getStatusDistribution();
        data.put("statusDistribution", statusDistribution);
        
        List<Map<String, Object>> recentTickets = getRecentTickets();
        data.put("recentTickets", recentTickets);
        
        List<Map<String, Object>> weeklyTrend = getWeeklyTrend();
        data.put("weeklyTrend", weeklyTrend);
        
        return Result.success(data);
    }
    
    @GetMapping("/screen")
    public Result<Map<String, Object>> getScreenData() {
        Map<String, Object> data = new HashMap<>();
        
        long totalTickets = ticketService.count(
                new LambdaQueryWrapper<Ticket>().eq(Ticket::getDeleted, 0)
        );
        data.put("totalTickets", totalTickets);
        
        long pendingTickets = ticketService.count(
                new LambdaQueryWrapper<Ticket>()
                        .eq(Ticket::getDeleted, 0)
                        .in(Ticket::getStatus, 0, 1, 2)
        );
        data.put("pendingTickets", pendingTickets);
        
        long completedToday = ticketService.count(
                new LambdaQueryWrapper<Ticket>()
                        .eq(Ticket::getDeleted, 0)
                        .eq(Ticket::getStatus, 3)
                        .ge(Ticket::getCompleteTime, LocalDate.now().atStartOfDay())
        );
        data.put("completedToday", completedToday);
        
        List<Map<String, Object>> statusDistribution = getStatusDistribution();
        data.put("statusDistribution", statusDistribution);
        
        List<Map<String, Object>> typeDistribution = getTypeDistribution();
        data.put("typeDistribution", typeDistribution);
        
        List<Map<String, Object>> hourlyTrend = getHourlyTrend();
        data.put("hourlyTrend", hourlyTrend);
        
        List<Map<String, Object>> realTimeTickets = getRealTimeTickets();
        data.put("realTimeTickets", realTimeTickets);
        
        return Result.success(data);
    }
    
    private List<Map<String, Object>> getStatusDistribution() {
        List<Map<String, Object>> list = new ArrayList<>();
        
        String[] statusNames = {"待分配", "待处理", "处理中", "已完成", "已关闭"};
        for (int i = 0; i < 5; i++) {
            long count = ticketService.count(
                    new LambdaQueryWrapper<Ticket>()
                            .eq(Ticket::getDeleted, 0)
                            .eq(Ticket::getStatus, i)
            );
            Map<String, Object> item = new HashMap<>();
            item.put("name", statusNames[i]);
            item.put("value", count);
            list.add(item);
        }
        
        return list;
    }
    
    private List<Map<String, Object>> getTypeDistribution() {
        List<Map<String, Object>> list = new ArrayList<>();
        
        List<Ticket> allTickets = ticketService.list(
                new LambdaQueryWrapper<Ticket>().eq(Ticket::getDeleted, 0)
        );
        
        Map<Long, Long> typeCount = new HashMap<>();
        for (Ticket ticket : allTickets) {
            if (ticket.getTypeId() != null) {
                typeCount.put(ticket.getTypeId(), 
                        typeCount.getOrDefault(ticket.getTypeId(), 0L) + 1);
            }
        }
        
        for (Map.Entry<Long, Long> entry : typeCount.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("typeId", entry.getKey());
            item.put("value", entry.getValue());
            list.add(item);
        }
        
        return list;
    }
    
    private List<Map<String, Object>> getRecentTickets() {
        List<Ticket> tickets = ticketService.list(
                new LambdaQueryWrapper<Ticket>()
                        .eq(Ticket::getDeleted, 0)
                        .orderByDesc(Ticket::getCreateTime)
                        .last("LIMIT 10")
        );
        
        List<Map<String, Object>> list = new ArrayList<>();
        for (Ticket ticket : tickets) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", ticket.getId());
            item.put("ticketNo", ticket.getTicketNo());
            item.put("title", ticket.getTitle());
            item.put("status", ticket.getStatus());
            item.put("createTime", ticket.getCreateTime());
            list.add(item);
        }
        
        return list;
    }
    
    private List<Map<String, Object>> getWeeklyTrend() {
        List<Map<String, Object>> list = new ArrayList<>();
        LocalDate today = LocalDate.now();
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.plusDays(1).atStartOfDay();
            
            long created = ticketService.count(
                    new LambdaQueryWrapper<Ticket>()
                            .eq(Ticket::getDeleted, 0)
                            .ge(Ticket::getCreateTime, start)
                            .lt(Ticket::getCreateTime, end)
            );
            
            long completed = ticketService.count(
                    new LambdaQueryWrapper<Ticket>()
                            .eq(Ticket::getDeleted, 0)
                            .eq(Ticket::getStatus, 3)
                            .ge(Ticket::getCompleteTime, start)
                            .lt(Ticket::getCompleteTime, end)
            );
            
            Map<String, Object> item = new HashMap<>();
            item.put("date", date.toString());
            item.put("created", created);
            item.put("completed", completed);
            list.add(item);
        }
        
        return list;
    }
    
    private List<Map<String, Object>> getHourlyTrend() {
        List<Map<String, Object>> list = new ArrayList<>();
        LocalDate today = LocalDate.now();
        
        for (int i = 0; i < 24; i++) {
            LocalDateTime start = LocalDateTime.of(today, LocalTime.of(i, 0));
            LocalDateTime end = LocalDateTime.of(today, LocalTime.of(i + 1, 0));
            
            long count = ticketService.count(
                    new LambdaQueryWrapper<Ticket>()
                            .eq(Ticket::getDeleted, 0)
                            .ge(Ticket::getCreateTime, start)
                            .lt(Ticket::getCreateTime, end)
            );
            
            Map<String, Object> item = new HashMap<>();
            item.put("hour", String.format("%02d:00", i));
            item.put("value", count);
            list.add(item);
        }
        
        return list;
    }
    
    private List<Map<String, Object>> getRealTimeTickets() {
        List<Ticket> tickets = ticketService.list(
                new LambdaQueryWrapper<Ticket>()
                        .eq(Ticket::getDeleted, 0)
                        .in(Ticket::getStatus, 0, 1, 2)
                        .orderByDesc(Ticket::getCreateTime)
                        .last("LIMIT 20")
        );
        
        List<Map<String, Object>> list = new ArrayList<>();
        for (Ticket ticket : tickets) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", ticket.getId());
            item.put("ticketNo", ticket.getTicketNo());
            item.put("title", ticket.getTitle());
            item.put("status", ticket.getStatus());
            item.put("priority", ticket.getPriority());
            item.put("submitTime", ticket.getSubmitTime());
            list.add(item);
        }
        
        return list;
    }
}
