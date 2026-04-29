package com.zhinenggongdan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhinenggongdan.entity.ApiConfig;
import com.zhinenggongdan.mapper.ApiConfigMapper;
import com.zhinenggongdan.service.ApiConfigService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ApiConfigServiceImpl extends ServiceImpl<ApiConfigMapper, ApiConfig> implements ApiConfigService {
    
    @Value("${ai.api-key:}")
    private String defaultApiKey;
    
    @Value("${ai.base-url:https://open.bigmodel.cn/api/paas/v4}")
    private String defaultBaseUrl;
    
    @Override
    public Page<ApiConfig> pageList(Page<ApiConfig> page, String configName, Integer status) {
        LambdaQueryWrapper<ApiConfig> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(configName)) {
            wrapper.like(ApiConfig::getConfigName, configName);
        }
        if (status != null) {
            wrapper.eq(ApiConfig::getStatus, status);
        }
        wrapper.orderByDesc(ApiConfig::getCreateTime);
        return this.page(page, wrapper);
    }
    
    @Override
    public String getValue(String configKey) {
        LambdaQueryWrapper<ApiConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApiConfig::getConfigKey, configKey).eq(ApiConfig::getStatus, 1);
        ApiConfig config = this.getOne(wrapper);
        if (config != null && StringUtils.isNotBlank(config.getConfigValue())) {
            return config.getConfigValue();
        }
        
        if ("zhipu_api_key".equals(configKey)) {
            return defaultApiKey;
        }
        if ("zhipu_base_url".equals(configKey)) {
            return defaultBaseUrl;
        }
        
        return null;
    }
}
