package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.BizPurchaseInbound;
import com.erp.service.BizPurchaseInboundService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "采购管理-采购入库")
@RestController
@RequestMapping("/biz/purchase/inbound")
public class BizPurchaseInboundController {

    @Autowired
    private BizPurchaseInboundService service;

    @ApiOperation(value = "分页查询采购入库单", notes = "支持按入库单号、供应商、状态筛选")
    @GetMapping("/page")
    public Result<PageResult<BizPurchaseInbound>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("入库单号") @RequestParam(required = false) String inboundNo,
            @ApiParam("供应商ID") @RequestParam(required = false) Long supplierId,
            @ApiParam("状态") @RequestParam(required = false) String status) {
        return Result.ok(service.page(pageNum, pageSize, inboundNo, supplierId, status));
    }

    @ApiOperation(value = "根据ID获取采购入库单详情")
    @GetMapping("/{id}")
    public Result<BizPurchaseInbound> getById(@ApiParam("入库单ID") @PathVariable Long id) {
        return Result.ok(service.getById(id));
    }

    @ApiOperation(value = "新增采购入库单")
    @PostMapping
    public Result<Void> save(@RequestBody BizPurchaseInbound entity, @RequestAttribute("userId") Long userId) {
        service.save(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "更新采购入库单")
    @PutMapping
    public Result<Void> update(@RequestBody BizPurchaseInbound entity, @RequestAttribute("userId") Long userId) {
        service.update(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "删除采购入库单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("入库单ID") @PathVariable Long id) {
        service.deleteById(id);
        return Result.ok();
    }
}
