package com.zhinenggongdan.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhinenggongdan.common.Result;
import com.zhinenggongdan.entity.TicketType;
import com.zhinenggongdan.service.TicketTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ticket-type")
public class TicketTypeController {
    
    @Autowired
    private TicketTypeService ticketTypeService;
    
    @GetMapping("/all")
    public Result<List<TicketType>> listAll() {
        List<TicketType> types = ticketTypeService.listAll();
        return Result.success(types);
    }
    
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Page<TicketType>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String typeName,
            @RequestParam(required = false) Integer status) {
        
        Page<TicketType> page = new Page<>(pageNum, pageSize);
        Page<TicketType> result = ticketTypeService.pageList(page, typeName, status);
        return Result.success(result, result.getTotal());
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('admin')")
    public Result<TicketType> getById(@PathVariable Long id) {
        TicketType type = ticketTypeService.getById(id);
        return Result.success(type);
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Void> save(@RequestBody TicketType type) {
        boolean success = ticketTypeService.save(type);
        return success ? Result.success() : Result.error("保存失败");
    }
    
    @PutMapping
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Void> update(@RequestBody TicketType type) {
        boolean success = ticketTypeService.updateById(type);
        return success ? Result.success() : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Void> delete(@PathVariable Long id) {
        TicketType type = new TicketType();
        type.setId(id);
        type.setDeleted(1);
        boolean success = ticketTypeService.updateById(type);
        return success ? Result.success() : Result.error("删除失败");
    }
}
