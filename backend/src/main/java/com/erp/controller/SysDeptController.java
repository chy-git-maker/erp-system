package com.erp.controller;

import com.erp.common.Result;
import com.erp.entity.SysDept;
import com.erp.service.SysDeptService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "系统管理-部门管理")
@RestController
@RequestMapping("/system/dept")
public class SysDeptController {

    @Autowired
    private SysDeptService sysDeptService;

    @ApiOperation(value = "获取部门树", notes = "树形结构，用于组织架构展示或下拉")
    @GetMapping("/tree")
    public Result<List<SysDept>> tree() {
        return Result.ok(sysDeptService.tree());
    }

    @ApiOperation(value = "根据ID获取部门详情")
    @GetMapping("/{id}")
    public Result<SysDept> getById(@ApiParam("部门ID") @PathVariable Long id) {
        return Result.ok(sysDeptService.getById(id));
    }

    @ApiOperation(value = "新增部门", notes = "可指定 parentId 作为下级部门")
    @PostMapping
    public Result<Void> save(@RequestBody SysDept entity, @RequestAttribute("userId") Long userId) {
        sysDeptService.save(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "更新部门")
    @PutMapping
    public Result<Void> update(@RequestBody SysDept entity, @RequestAttribute("userId") Long userId) {
        sysDeptService.update(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "删除部门")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("部门ID") @PathVariable Long id) {
        sysDeptService.deleteById(id);
        return Result.ok();
    }
}
