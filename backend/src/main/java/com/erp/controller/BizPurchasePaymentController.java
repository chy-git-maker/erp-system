package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.BizPurchasePayment;
import com.erp.service.BizPurchasePaymentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "采购管理-采购付款")
@RestController
@RequestMapping("/biz/purchase/payment")
public class BizPurchasePaymentController {

    @Autowired
    private BizPurchasePaymentService service;

    @ApiOperation(value = "分页查询采购付款单", notes = "支持按付款单号、供应商、状态筛选")
    @GetMapping("/page")
    public Result<PageResult<BizPurchasePayment>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("付款单号") @RequestParam(required = false) String paymentNo,
            @ApiParam("供应商ID") @RequestParam(required = false) Long supplierId,
            @ApiParam("状态") @RequestParam(required = false) String status) {
        return Result.ok(service.page(pageNum, pageSize, paymentNo, supplierId, status));
    }

    @ApiOperation(value = "根据ID获取采购付款单详情")
    @GetMapping("/{id}")
    public Result<BizPurchasePayment> getById(@ApiParam("付款单ID") @PathVariable Long id) {
        return Result.ok(service.getById(id));
    }

    @ApiOperation(value = "新增采购付款单")
    @PostMapping
    public Result<Void> save(@RequestBody BizPurchasePayment entity, @RequestAttribute("userId") Long userId) {
        service.save(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "更新采购付款单")
    @PutMapping
    public Result<Void> update(@RequestBody BizPurchasePayment entity, @RequestAttribute("userId") Long userId) {
        service.update(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "删除采购付款单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("付款单ID") @PathVariable Long id) {
        service.deleteById(id);
        return Result.ok();
    }
}
