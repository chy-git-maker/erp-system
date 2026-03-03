package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.BizSalesOutbound;
import com.erp.service.BizSalesOutboundService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "销售管理-销售出库")
@RestController
@RequestMapping("/biz/sales/outbound")
public class BizSalesOutboundController {

    @Autowired
    private BizSalesOutboundService service;

    @ApiOperation(value = "分页查询销售出库单", notes = "支持按出库单号、客户、状态筛选")
    @GetMapping("/page")
    public Result<PageResult<BizSalesOutbound>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("出库单号") @RequestParam(required = false) String outboundNo,
            @ApiParam("客户ID") @RequestParam(required = false) Long customerId,
            @ApiParam("状态") @RequestParam(required = false) String status) {
        return Result.ok(service.page(pageNum, pageSize, outboundNo, customerId, status));
    }

    @ApiOperation(value = "根据ID获取销售出库单详情")
    @GetMapping("/{id}")
    public Result<BizSalesOutbound> getById(@ApiParam("出库单ID") @PathVariable Long id) {
        return Result.ok(service.getById(id));
    }

    @ApiOperation(value = "新增销售出库单")
    @PostMapping
    public Result<Void> save(@RequestBody BizSalesOutbound entity, @RequestAttribute("userId") Long userId) {
        service.save(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "更新销售出库单")
    @PutMapping
    public Result<Void> update(@RequestBody BizSalesOutbound entity, @RequestAttribute("userId") Long userId) {
        service.update(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "删除销售出库单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("出库单ID") @PathVariable Long id) {
        service.deleteById(id);
        return Result.ok();
    }
}
