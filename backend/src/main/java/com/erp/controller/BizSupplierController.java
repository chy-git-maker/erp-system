package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.BizSupplier;
import com.erp.service.BizSupplierService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "基础数据-供应商")
@RestController
@RequestMapping("/biz/supplier")
public class BizSupplierController {

    @Autowired
    private BizSupplierService bizSupplierService;

    @ApiOperation(value = "分页查询供应商", notes = "支持按编码、名称、状态筛选")
    @GetMapping("/page")
    public Result<PageResult<BizSupplier>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("供应商编码") @RequestParam(required = false) String supplierCode,
            @ApiParam("供应商名称") @RequestParam(required = false) String supplierName,
            @ApiParam("状态：1正常 0禁用") @RequestParam(required = false) Integer status) {
        return Result.ok(bizSupplierService.page(pageNum, pageSize, supplierCode, supplierName, status));
    }

    @ApiOperation(value = "根据ID获取供应商详情")
    @GetMapping("/{id}")
    public Result<BizSupplier> getById(@ApiParam("供应商ID") @PathVariable Long id) {
        return Result.ok(bizSupplierService.getById(id));
    }

    @ApiOperation(value = "新增供应商")
    @PostMapping
    public Result<Void> save(@RequestBody BizSupplier entity, @RequestAttribute("userId") Long userId) {
        bizSupplierService.save(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "更新供应商")
    @PutMapping
    public Result<Void> update(@RequestBody BizSupplier entity, @RequestAttribute("userId") Long userId) {
        bizSupplierService.update(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "删除供应商")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("供应商ID") @PathVariable Long id) {
        bizSupplierService.deleteById(id);
        return Result.ok();
    }
}
