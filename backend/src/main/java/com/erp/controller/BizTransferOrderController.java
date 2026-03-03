package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.BizTransferOrder;
import com.erp.service.BizTransferOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "库存管理-调拨单")
@RestController
@RequestMapping("/biz/inventory/transfer")
public class BizTransferOrderController {

    @Autowired
    private BizTransferOrderService service;

    @ApiOperation(value = "分页查询调拨单", notes = "支持按调拨单号、状态筛选")
    @GetMapping("/page")
    public Result<PageResult<BizTransferOrder>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("调拨单号") @RequestParam(required = false) String transferNo,
            @ApiParam("状态") @RequestParam(required = false) String status) {
        return Result.ok(service.page(pageNum, pageSize, transferNo, status));
    }

    @ApiOperation(value = "根据ID获取调拨单详情")
    @GetMapping("/{id}")
    public Result<BizTransferOrder> getById(@ApiParam("调拨单ID") @PathVariable Long id) {
        return Result.ok(service.getById(id));
    }

    @ApiOperation(value = "新增调拨单")
    @PostMapping
    public Result<Void> save(@RequestBody BizTransferOrder entity, @RequestAttribute("userId") Long userId) {
        service.save(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "更新调拨单")
    @PutMapping
    public Result<Void> update(@RequestBody BizTransferOrder entity, @RequestAttribute("userId") Long userId) {
        service.update(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "删除调拨单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("调拨单ID") @PathVariable Long id) {
        service.deleteById(id);
        return Result.ok();
    }
}
