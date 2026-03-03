package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.BizInventoryLog;
import com.erp.service.BizInventoryLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "库存管理-商品流水")
@RestController
@RequestMapping("/biz/inventory/log")
public class BizInventoryLogController {

    @Autowired
    private BizInventoryLogService service;

    @ApiOperation(value = "分页查询库存流水", notes = "支持按仓库、商品、业务类型、业务单号、关联订单号(采购/销售订单)筛选")
    @GetMapping("/page")
    public Result<PageResult<BizInventoryLog>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("仓库ID") @RequestParam(required = false) Long warehouseId,
            @ApiParam("商品ID") @RequestParam(required = false) Long productId,
            @ApiParam("业务类型：purchase_inbound/sales_outbound 等") @RequestParam(required = false) String bizType,
            @ApiParam("业务单号") @RequestParam(required = false) String bizNo,
            @ApiParam("关联订单号：采购订单号或销售订单号") @RequestParam(required = false) String relatedOrderNo) {
        return Result.ok(service.page(pageNum, pageSize, warehouseId, productId, bizType, bizNo, relatedOrderNo));
    }
}
