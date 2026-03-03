package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.ProductTrackingRecord;
import com.erp.service.ProductTrackingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "库存管理-商品订单追踪")
@RestController
@RequestMapping("/biz/inventory/tracking")
public class ProductTrackingController {

    @Autowired
    private ProductTrackingService service;

    @ApiOperation(value = "分页查询商品订单追踪", notes = "通过采购订单、销售订单追踪商品出入库；支持按商品、采购订单号、销售订单号、类型筛选")
    @GetMapping("/page")
    public Result<PageResult<ProductTrackingRecord>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("商品ID") @RequestParam(required = false) Long productId,
            @ApiParam("采购订单号") @RequestParam(required = false) String purchaseOrderNo,
            @ApiParam("销售订单号") @RequestParam(required = false) String salesOrderNo,
            @ApiParam("类型：purchase_inbound / sales_outbound") @RequestParam(required = false) String orderType) {
        return Result.ok(service.page(pageNum, pageSize, productId, purchaseOrderNo, salesOrderNo, orderType));
    }
}
