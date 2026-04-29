package com.zhinenggongdan.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhinenggongdan.entity.TicketType;

import java.util.List;

public interface TicketTypeService extends IService<TicketType> {
    
    List<TicketType> listAll();
    
    Page<TicketType> pageList(Page<TicketType> page, String typeName, Integer status);
}
