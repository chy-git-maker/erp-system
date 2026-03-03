package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.BizInventory;
import com.erp.service.BizInventoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "库存管理-库存查询")
@RestController
@RequestMapping("/biz/inventory")
public class BizInventoryController {

    @Autowired
    private BizInventoryService bizInventoryService;

    @ApiOperation(value = "分页查询库存", notes = "支持按仓库、商品筛选，展示结存数量与金额")
    @GetMapping("/page")
    public Result<PageResult<BizInventory>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("仓库ID") @RequestParam(required = false) Long warehouseId,
            @ApiParam("商品ID") @RequestParam(required = false) Long productId) {
        return Result.ok(bizInventoryService.page(pageNum, pageSize, warehouseId, productId));
    }
}
