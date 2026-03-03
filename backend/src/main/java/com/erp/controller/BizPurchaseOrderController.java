package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.BizPurchaseOrder;
import com.erp.service.BizPurchaseOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "采购管理-采购订单")
@RestController
@RequestMapping("/biz/purchase/order")
public class BizPurchaseOrderController {

    @Autowired
    private BizPurchaseOrderService bizPurchaseOrderService;

    @ApiOperation(value = "分页查询采购订单", notes = "支持按单号、供应商、状态筛选")
    @GetMapping("/page")
    public Result<PageResult<BizPurchaseOrder>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("采购单号") @RequestParam(required = false) String orderNo,
            @ApiParam("供应商ID") @RequestParam(required = false) Long supplierId,
            @ApiParam("状态：draft/confirmed 等") @RequestParam(required = false) String status) {
        return Result.ok(bizPurchaseOrderService.page(pageNum, pageSize, orderNo, supplierId, status));
    }

    @ApiOperation(value = "修改订单状态", notes = "请求体 { id, status }，状态 draft/confirmed")
    @PostMapping("/changeStatus")
    public Result<Void> updateStatus(@RequestBody java.util.Map<String, Object> body, @RequestAttribute("userId") Long userId) {
        if (body == null) return Result.fail("参数不能为空");
        Object idObj = body.get("id");
        String status = body.get("status") != null ? String.valueOf(body.get("status")) : null;
        if (idObj == null) return Result.fail("订单ID不能为空");
        Long id = idObj instanceof Number ? ((Number) idObj).longValue() : Long.parseLong(String.valueOf(idObj));
        if (status == null || status.isEmpty()) return Result.fail("状态不能为空");
        bizPurchaseOrderService.updateStatus(id, status, userId);
        return Result.ok();
    }

    @ApiOperation(value = "根据ID获取采购订单详情", notes = "含明细列表")
    @GetMapping("/{id}")
    public Result<BizPurchaseOrder> getById(@ApiParam("订单ID") @PathVariable Long id) {
        return Result.ok(bizPurchaseOrderService.getById(id));
    }

    @ApiOperation(value = "新增采购订单", notes = "需传供应商、仓库、明细等")
    @PostMapping
    public Result<Void> save(@RequestBody BizPurchaseOrder entity, @RequestAttribute("userId") Long userId) {
        bizPurchaseOrderService.save(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "更新采购订单")
    @PutMapping
    public Result<Void> update(@RequestBody BizPurchaseOrder entity, @RequestAttribute("userId") Long userId) {
        bizPurchaseOrderService.update(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "删除采购订单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("订单ID") @PathVariable Long id) {
        bizPurchaseOrderService.deleteById(id);
        return Result.ok();
    }
}
