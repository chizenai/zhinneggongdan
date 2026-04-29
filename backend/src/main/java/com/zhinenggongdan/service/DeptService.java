package com.zhinenggongdan.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhinenggongdan.entity.Dept;

import java.util.List;

public interface DeptService extends IService<Dept> {
    
    List<Dept> listWithChildren();
}
