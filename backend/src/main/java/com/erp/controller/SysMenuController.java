package com.erp.controller;

import com.erp.common.Result;
import com.erp.entity.SysMenu;
import com.erp.service.SysMenuService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "系统管理-菜单管理")
@RestController
@RequestMapping("/system/menu")
public class SysMenuController {

    @Autowired
    private SysMenuService sysMenuService;

    @ApiOperation(value = "获取菜单树", notes = "树形结构，用于侧边栏或菜单管理")
    @GetMapping("/tree")
    public Result<List<SysMenu>> tree() {
        return Result.ok(sysMenuService.tree());
    }

    @ApiOperation(value = "根据ID获取菜单详情")
    @GetMapping("/{id}")
    public Result<SysMenu> getById(@ApiParam("菜单ID") @PathVariable Long id) {
        return Result.ok(sysMenuService.getById(id));
    }

    @ApiOperation(value = "新增菜单", notes = "可指定 parentId 作为子菜单")
    @PostMapping
    public Result<Void> save(@RequestBody SysMenu entity, @RequestAttribute("userId") Long userId) {
        sysMenuService.save(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "更新菜单")
    @PutMapping
    public Result<Void> update(@RequestBody SysMenu entity, @RequestAttribute("userId") Long userId) {
        sysMenuService.update(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "删除菜单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("菜单ID") @PathVariable Long id) {
        sysMenuService.deleteById(id);
        return Result.ok();
    }
}
