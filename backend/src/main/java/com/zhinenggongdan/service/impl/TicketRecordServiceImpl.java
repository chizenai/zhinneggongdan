package com.zhinenggongdan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhinenggongdan.entity.TicketRecord;
import com.zhinenggongdan.entity.User;
import com.zhinenggongdan.mapper.TicketRecordMapper;
import com.zhinenggongdan.service.TicketRecordService;
import com.zhinenggongdan.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketRecordServiceImpl extends ServiceImpl<TicketRecordMapper, TicketRecord> implements TicketRecordService {
    
    @Autowired
    private UserService userService;
    
    @Override
    public List<TicketRecord> getByTicketId(Long ticketId) {
        LambdaQueryWrapper<TicketRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TicketRecord::getTicketId, ticketId);
        wrapper.orderByAsc(TicketRecord::getCreateTime);
        List<TicketRecord> records = this.list(wrapper);
        
        for (TicketRecord record : records) {
            if (record.getCreateUserId() != null) {
                User user = userService.getById(record.getCreateUserId());
                if (user != null) {
                    record.setCreateUserName(user.getNickName());
                }
            }
        }
        
        return records;
    }
}
