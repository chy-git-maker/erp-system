package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.BizReconciliation;
import com.erp.service.BizReconciliationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "资金管理-对账单")
@RestController
@RequestMapping("/biz/fund/reconciliation")
public class BizReconciliationController {

    @Autowired
    private BizReconciliationService service;

    @ApiOperation(value = "分页查询对账单", notes = "支持按资金账户、状态筛选")
    @GetMapping("/page")
    public Result<PageResult<BizReconciliation>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("资金账户ID") @RequestParam(required = false) Long fundAccountId,
            @ApiParam("状态") @RequestParam(required = false) String status) {
        return Result.ok(service.page(pageNum, pageSize, fundAccountId, status));
    }

    @ApiOperation(value = "根据ID获取对账单详情")
    @GetMapping("/{id}")
    public Result<BizReconciliation> getById(@ApiParam("对账单ID") @PathVariable Long id) {
        return Result.ok(service.getById(id));
    }

    @ApiOperation(value = "新增对账单")
    @PostMapping
    public Result<Void> save(@RequestBody BizReconciliation entity, @RequestAttribute("userId") Long userId) {
        service.save(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "更新对账单")
    @PutMapping
    public Result<Void> update(@RequestBody BizReconciliation entity, @RequestAttribute("userId") Long userId) {
        service.update(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "删除对账单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("对账单ID") @PathVariable Long id) {
        service.deleteById(id);
        return Result.ok();
    }
}
