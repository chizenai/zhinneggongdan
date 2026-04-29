package com.zhinenggongdan.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhinenggongdan.common.Result;
import com.zhinenggongdan.entity.ApiConfig;
import com.zhinenggongdan.service.ApiConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/api-config")
public class ApiConfigController {
    
    @Autowired
    private ApiConfigService apiConfigService;
    
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Page<ApiConfig>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String configName,
            @RequestParam(required = false) Integer status) {
        
        Page<ApiConfig> page = new Page<>(pageNum, pageSize);
        Page<ApiConfig> result = apiConfigService.pageList(page, configName, status);
        return Result.success(result, result.getTotal());
    }
    
    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('admin')")
    public Result<List<ApiConfig>> listAll() {
        List<ApiConfig> configs = apiConfigService.list();
        return Result.success(configs);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('admin')")
    public Result<ApiConfig> getById(@PathVariable Long id) {
        ApiConfig config = apiConfigService.getById(id);
        return Result.success(config);
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Void> save(@RequestBody ApiConfig config) {
        boolean success = apiConfigService.save(config);
        return success ? Result.success() : Result.error("保存失败");
    }
    
    @PutMapping
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Void> update(@RequestBody ApiConfig config) {
        boolean success = apiConfigService.updateById(config);
        return success ? Result.success() : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Void> delete(@PathVariable Long id) {
        boolean success = apiConfigService.removeById(id);
        return success ? Result.success() : Result.error("删除失败");
    }
}
