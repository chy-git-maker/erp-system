package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.SysUser;
import com.erp.service.SysUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "系统管理-用户管理")
@RestController
@RequestMapping("/system/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    @ApiOperation(value = "分页查询用户列表", notes = "支持按用户名、姓名、部门、状态筛选")
    @GetMapping("/page")
    public Result<PageResult<SysUser>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("用户名") @RequestParam(required = false) String username,
            @ApiParam("姓名") @RequestParam(required = false) String realName,
            @ApiParam("部门ID") @RequestParam(required = false) Long deptId,
            @ApiParam("状态：1正常 0禁用") @RequestParam(required = false) Integer status) {
        return Result.ok(sysUserService.page(pageNum, pageSize, username, realName, deptId, status));
    }

    @ApiOperation(value = "根据ID获取用户详情")
    @GetMapping("/{id}")
    public Result<SysUser> getById(@ApiParam("用户ID") @PathVariable Long id) {
        return Result.ok(sysUserService.getById(id));
    }

    @ApiOperation(value = "新增用户", notes = "需填写用户名、密码、姓名等")
    @PostMapping
    public Result<Void> save(@RequestBody SysUser entity, @RequestAttribute("userId") Long userId) {
        sysUserService.save(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "更新用户信息", notes = "不传密码则不修改密码")
    @PutMapping
    public Result<Void> update(@RequestBody SysUser entity, @RequestAttribute("userId") Long userId) {
        sysUserService.update(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "删除用户")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("用户ID") @PathVariable Long id) {
        sysUserService.deleteById(id);
        return Result.ok();
    }

    @ApiOperation(value = "获取用户已分配的角色ID列表", notes = "用于角色分配回显")
    @GetMapping("/{id}/roleIds")
    public Result<List<Long>> roleIds(@ApiParam("用户ID") @PathVariable Long id) {
        return Result.ok(sysUserService.getRoleIdsByUserId(id));
    }

    @ApiOperation(value = "保存用户角色关联", notes = "传入角色ID列表，覆盖该用户原有角色")
    @PutMapping("/{id}/roles")
    public Result<Void> updateRoles(@ApiParam("用户ID") @PathVariable Long id, @RequestBody List<Long> roleIds, @RequestAttribute("userId") Long userId) {
        sysUserService.updateRoles(id, roleIds, userId);
        return Result.ok();
    }
}
