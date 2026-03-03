package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.BizFundTransfer;
import com.erp.service.BizFundTransferService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "资金管理-转账")
@RestController
@RequestMapping("/biz/fund/transfer")
public class BizFundTransferController {

    @Autowired
    private BizFundTransferService service;

    @ApiOperation(value = "分页查询转账单", notes = "支持按转账单号、状态筛选")
    @GetMapping("/page")
    public Result<PageResult<BizFundTransfer>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("转账单号") @RequestParam(required = false) String transferNo,
            @ApiParam("状态") @RequestParam(required = false) String status) {
        return Result.ok(service.page(pageNum, pageSize, transferNo, status));
    }

    @ApiOperation(value = "根据ID获取转账单详情")
    @GetMapping("/{id}")
    public Result<BizFundTransfer> getById(@ApiParam("转账单ID") @PathVariable Long id) {
        return Result.ok(service.getById(id));
    }

    @ApiOperation(value = "新增转账单")
    @PostMapping
    public Result<Void> save(@RequestBody BizFundTransfer entity, @RequestAttribute("userId") Long userId) {
        service.save(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "更新转账单")
    @PutMapping
    public Result<Void> update(@RequestBody BizFundTransfer entity, @RequestAttribute("userId") Long userId) {
        service.update(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "删除转账单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("转账单ID") @PathVariable Long id) {
        service.deleteById(id);
        return Result.ok();
    }
}
