package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.BizSalesOrder;
import com.erp.service.BizSalesOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "销售管理-销售订单")
@RestController
@RequestMapping("/biz/sales/order")
public class BizSalesOrderController {

    @Autowired
    private BizSalesOrderService bizSalesOrderService;

    @ApiOperation(value = "分页查询销售订单", notes = "支持按单号、客户、状态筛选；paidOnly=true 仅返回已付清尾款订单")
    @GetMapping("/page")
    public Result<PageResult<BizSalesOrder>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("销售单号") @RequestParam(required = false) String orderNo,
            @ApiParam("客户ID") @RequestParam(required = false) Long customerId,
            @ApiParam("状态：draft/confirmed 等") @RequestParam(required = false) String status,
            @ApiParam("仅已付清：true 时只返回 received_amount>=total_amount 的订单") @RequestParam(required = false) Boolean paidOnly,
            @ApiParam("仅出库已确认：true 时只返回存在已确认销售出库的订单") @RequestParam(required = false) Boolean outboundConfirmedOnly) {
        return Result.ok(bizSalesOrderService.page(pageNum, pageSize, orderNo, customerId, status, paidOnly, outboundConfirmedOnly));
    }

    @ApiOperation(value = "根据ID获取销售订单详情", notes = "含明细列表")
    @GetMapping("/{id}")
    public Result<BizSalesOrder> getById(@ApiParam("订单ID") @PathVariable Long id) {
        return Result.ok(bizSalesOrderService.getById(id));
    }

    @ApiOperation(value = "修改订单状态", notes = "仅更新状态：draft/confirmed，请求体 { id, status }")
    @PostMapping("/updateStatus")
    public Result<Void> updateStatus(@RequestBody java.util.Map<String, Object> body, @RequestAttribute("userId") Long userId) {
        if (body == null) return Result.fail("参数不能为空");
        Object idObj = body.get("id");
        String status = body.get("status") != null ? String.valueOf(body.get("status")) : null;
        if (idObj == null) return Result.fail("订单ID不能为空");
        Long id = idObj instanceof Number ? ((Number) idObj).longValue() : Long.parseLong(String.valueOf(idObj));
        if (status == null || status.isEmpty()) return Result.fail("状态不能为空");
        bizSalesOrderService.updateStatus(id, status, userId);
        return Result.ok();
    }

    @ApiOperation(value = "新增销售订单", notes = "需传明细 details")
    @PostMapping
    public Result<Void> save(@RequestBody BizSalesOrder entity, @RequestAttribute("userId") Long userId) {
        bizSalesOrderService.save(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "更新销售订单")
    @PutMapping
    public Result<Void> update(@RequestBody BizSalesOrder entity, @RequestAttribute("userId") Long userId) {
        bizSalesOrderService.update(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "删除销售订单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("订单ID") @PathVariable Long id) {
        bizSalesOrderService.deleteById(id);
        return Result.ok();
    }
}
