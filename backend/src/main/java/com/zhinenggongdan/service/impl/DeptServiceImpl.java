package com.zhinenggongdan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhinenggongdan.entity.Dept;
import com.zhinenggongdan.mapper.DeptMapper;
import com.zhinenggongdan.service.DeptService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DeptServiceImpl extends ServiceImpl<DeptMapper, Dept> implements DeptService {
    
    @Override
    public List<Dept> listWithChildren() {
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dept::getDeleted, 0);
        wrapper.orderByAsc(Dept::getOrderNum);
        List<Dept> allDepts = this.list(wrapper);
        
        Map<Long, List<Dept>> parentMap = allDepts.stream()
                .collect(Collectors.groupingBy(Dept::getParentId));
        
        allDepts.forEach(dept -> dept.setChildren(parentMap.getOrDefault(dept.getId(), new ArrayList<>())));
        
        return allDepts.stream()
                .filter(dept -> dept.getParentId() == 0)
                .collect(Collectors.toList());
    }
}
