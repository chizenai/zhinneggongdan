package com.zhinenggongdan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhinenggongdan.entity.TicketType;
import com.zhinenggongdan.mapper.TicketTypeMapper;
import com.zhinenggongdan.service.TicketTypeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketTypeServiceImpl extends ServiceImpl<TicketTypeMapper, TicketType> implements TicketTypeService {
    
    @Override
    public List<TicketType> listAll() {
        LambdaQueryWrapper<TicketType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TicketType::getStatus, 1).eq(TicketType::getDeleted, 0);
        wrapper.orderByAsc(TicketType::getId);
        return this.list(wrapper);
    }
    
    @Override
    public Page<TicketType> pageList(Page<TicketType> page, String typeName, Integer status) {
        LambdaQueryWrapper<TicketType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TicketType::getDeleted, 0);
        if (StringUtils.isNotBlank(typeName)) {
            wrapper.like(TicketType::getTypeName, typeName);
        }
        if (status != null) {
            wrapper.eq(TicketType::getStatus, status);
        }
        wrapper.orderByDesc(TicketType::getCreateTime);
        return this.page(page, wrapper);
    }
}
