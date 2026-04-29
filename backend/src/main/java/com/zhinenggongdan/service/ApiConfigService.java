package com.zhinenggongdan.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhinenggongdan.entity.ApiConfig;

public interface ApiConfigService extends IService<ApiConfig> {
    
    Page<ApiConfig> pageList(Page<ApiConfig> page, String configName, Integer status);
    
    String getValue(String configKey);
}
