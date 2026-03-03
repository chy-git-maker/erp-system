package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.SysRole;
import com.erp.service.SysRoleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "系统管理-角色管理")
@RestController
@RequestMapping("/system/role")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    @ApiOperation(value = "分页查询角色列表", notes = "支持按角色编码、名称、状态筛选")
    @GetMapping("/page")
    public Result<PageResult<SysRole>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("角色编码") @RequestParam(required = false) String roleCode,
            @ApiParam("角色名称") @RequestParam(required = false) String roleName,
            @ApiParam("状态：1正常 0禁用") @RequestParam(required = false) Integer status) {
        return Result.ok(sysRoleService.page(pageNum, pageSize, roleCode, roleName, status));
    }

    @ApiOperation(value = "查询全部角色列表", notes = "不分页，用于下拉选择")
    @GetMapping("/list")
    public Result<List<SysRole>> list() {
        return Result.ok(sysRoleService.listAll());
    }

    @ApiOperation(value = "根据ID获取角色详情")
    @GetMapping("/{id}")
    public Result<SysRole> getById(@ApiParam("角色ID") @PathVariable Long id) {
        return Result.ok(sysRoleService.getById(id));
    }

    @ApiOperation(value = "新增角色")
    @PostMapping
    public Result<Void> save(@RequestBody SysRole entity, @RequestAttribute("userId") Long userId) {
        sysRoleService.save(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "更新角色")
    @PutMapping
    public Result<Void> update(@RequestBody SysRole entity, @RequestAttribute("userId") Long userId) {
        sysRoleService.update(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "删除角色")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("角色ID") @PathVariable Long id) {
        sysRoleService.deleteById(id);
        return Result.ok();
    }

    @ApiOperation(value = "获取角色已分配的菜单ID列表", notes = "用于菜单权限回显")
    @GetMapping("/{id}/menuIds")
    public Result<List<Long>> menuIds(@ApiParam("角色ID") @PathVariable Long id) {
        return Result.ok(sysRoleService.getMenuIdsByRoleId(id));
    }

    @ApiOperation(value = "保存角色菜单权限", notes = "传入菜单ID列表，覆盖该角色原有菜单")
    @PutMapping("/{id}/menus")
    public Result<Void> updateMenus(@ApiParam("角色ID") @PathVariable Long id, @RequestBody List<Long> menuIds, @RequestAttribute("userId") Long userId) {
        sysRoleService.updateMenus(id, menuIds, userId);
        return Result.ok();
    }
}
