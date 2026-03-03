package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.BizProduct;
import com.erp.service.BizProductService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "基础数据-商品管理")
@RestController
@RequestMapping("/biz/product")
public class BizProductController {

    @Autowired
    private BizProductService bizProductService;

    @ApiOperation(value = "分页查询商品", notes = "支持按编码、名称、分类、状态筛选")
    @GetMapping("/page")
    public Result<PageResult<BizProduct>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("商品编码") @RequestParam(required = false) String productCode,
            @ApiParam("商品名称") @RequestParam(required = false) String productName,
            @ApiParam("分类ID") @RequestParam(required = false) Long categoryId,
            @ApiParam("状态：1正常 0禁用") @RequestParam(required = false) Integer status) {
        return Result.ok(bizProductService.page(pageNum, pageSize, productCode, productName, categoryId, status));
    }

    @ApiOperation(value = "商品列表", notes = "不分页，可按分类筛选，用于下拉选择")
    @GetMapping("/list")
    public Result<List<BizProduct>> listByCategory(@ApiParam("分类ID") @RequestParam(required = false) Long categoryId) {
        return Result.ok(bizProductService.listByCategory(categoryId));
    }

    @ApiOperation(value = "根据ID获取商品详情")
    @GetMapping("/{id}")
    public Result<BizProduct> getById(@ApiParam("商品ID") @PathVariable Long id) {
        return Result.ok(bizProductService.getById(id));
    }

    @ApiOperation(value = "新增商品")
    @PostMapping
    public Result<Void> save(@RequestBody BizProduct entity, @RequestAttribute("userId") Long userId) {
        bizProductService.save(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "更新商品")
    @PutMapping
    public Result<Void> update(@RequestBody BizProduct entity, @RequestAttribute("userId") Long userId) {
        bizProductService.update(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "删除商品")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("商品ID") @PathVariable Long id) {
        bizProductService.deleteById(id);
        return Result.ok();
    }
}
