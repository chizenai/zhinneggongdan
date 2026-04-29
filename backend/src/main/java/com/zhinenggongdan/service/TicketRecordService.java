package com.zhinenggongdan.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhinenggongdan.entity.TicketRecord;

import java.util.List;

public interface TicketRecordService extends IService<TicketRecord> {
    
    List<TicketRecord> getByTicketId(Long ticketId);
}
