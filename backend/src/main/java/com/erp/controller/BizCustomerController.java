package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.BizCustomer;
import com.erp.service.BizCustomerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "基础数据-客户")
@RestController
@RequestMapping("/biz/customer")
public class BizCustomerController {

    @Autowired
    private BizCustomerService bizCustomerService;
    @Autowired
    private com.erp.service.AuthService authService;

    @ApiOperation(value = "分页查询客户", notes = "支持按编码、名称、业务员、状态筛选；数据权限为仅本人时自动只查当前用户负责的客户")
    @GetMapping("/page")
    public Result<PageResult<BizCustomer>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("客户编码") @RequestParam(required = false) String customerCode,
            @ApiParam("客户名称") @RequestParam(required = false) String customerName,
            @ApiParam("业务员ID") @RequestParam(required = false) Long salesmanId,
            @ApiParam("状态：1正常 0禁用") @RequestParam(required = false) Integer status,
            @RequestAttribute("userId") Long userId) {
        int dataScope = authService.getEffectiveDataScope(userId);
        if (dataScope == 4) salesmanId = userId;
        return Result.ok(bizCustomerService.page(pageNum, pageSize, customerCode, customerName, salesmanId, status));
    }

    @ApiOperation(value = "根据ID获取客户详情")
    @GetMapping("/{id}")
    public Result<BizCustomer> getById(@ApiParam("客户ID") @PathVariable Long id) {
        return Result.ok(bizCustomerService.getById(id));
    }

    @ApiOperation(value = "新增客户")
    @PostMapping
    public Result<Void> save(@RequestBody BizCustomer entity, @RequestAttribute("userId") Long userId) {
        bizCustomerService.save(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "更新客户")
    @PutMapping
    public Result<Void> update(@RequestBody BizCustomer entity, @RequestAttribute("userId") Long userId) {
        bizCustomerService.update(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "删除客户")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("客户ID") @PathVariable Long id) {
        bizCustomerService.deleteById(id);
        return Result.ok();
    }
}
