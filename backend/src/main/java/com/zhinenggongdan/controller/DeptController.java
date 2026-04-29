package com.zhinenggongdan.controller;

import com.zhinenggongdan.common.Result;
import com.zhinenggongdan.entity.Dept;
import com.zhinenggongdan.service.DeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dept")
public class DeptController {
    
    @Autowired
    private DeptService deptService;
    
    @GetMapping("/tree")
    public Result<List<Dept>> tree() {
        List<Dept> depts = deptService.listWithChildren();
        return Result.success(depts);
    }
    
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('admin')")
    public Result<List<Dept>> list() {
        List<Dept> depts = deptService.list();
        return Result.success(depts);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Dept> getById(@PathVariable Long id) {
        Dept dept = deptService.getById(id);
        return Result.success(dept);
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Void> save(@RequestBody Dept dept) {
        boolean success = deptService.save(dept);
        return success ? Result.success() : Result.error("保存失败");
    }
    
    @PutMapping
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Void> update(@RequestBody Dept dept) {
        boolean success = deptService.updateById(dept);
        return success ? Result.success() : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('admin')")
    public Result<Void> delete(@PathVariable Long id) {
        Dept dept = new Dept();
        dept.setId(id);
        dept.setDeleted(1);
        boolean success = deptService.updateById(dept);
        return success ? Result.success() : Result.error("删除失败");
    }
}
