package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.BizSalesReceipt;
import com.erp.service.BizSalesReceiptService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "销售管理-销售收款")
@RestController
@RequestMapping("/biz/sales/receipt")
public class BizSalesReceiptController {

    @Autowired
    private BizSalesReceiptService service;

    @ApiOperation(value = "分页查询销售收款单", notes = "支持按收款单号、客户、状态筛选")
    @GetMapping("/page")
    public Result<PageResult<BizSalesReceipt>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("收款单号") @RequestParam(required = false) String receiptNo,
            @ApiParam("客户ID") @RequestParam(required = false) Long customerId,
            @ApiParam("状态") @RequestParam(required = false) String status) {
        return Result.ok(service.page(pageNum, pageSize, receiptNo, customerId, status));
    }

    @ApiOperation(value = "根据ID获取销售收款单详情")
    @GetMapping("/{id}")
    public Result<BizSalesReceipt> getById(@ApiParam("收款单ID") @PathVariable Long id) {
        return Result.ok(service.getById(id));
    }

    @ApiOperation(value = "新增销售收款单")
    @PostMapping
    public Result<Void> save(@RequestBody BizSalesReceipt entity, @RequestAttribute("userId") Long userId) {
        service.save(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "更新销售收款单")
    @PutMapping
    public Result<Void> update(@RequestBody BizSalesReceipt entity, @RequestAttribute("userId") Long userId) {
        service.update(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "删除销售收款单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("收款单ID") @PathVariable Long id) {
        service.deleteById(id);
        return Result.ok();
    }
}
