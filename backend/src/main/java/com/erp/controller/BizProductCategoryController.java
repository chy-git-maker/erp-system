package com.erp.controller;

import com.erp.common.Result;
import com.erp.entity.BizProductCategory;
import com.erp.service.BizProductCategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "基础数据-商品分类")
@RestController
@RequestMapping("/biz/category")
public class BizProductCategoryController {

    @Autowired
    private BizProductCategoryService bizProductCategoryService;

    @ApiOperation(value = "获取分类树", notes = "树形结构，用于分类管理或下拉")
    @GetMapping("/tree")
    public Result<List<BizProductCategory>> tree() {
        return Result.ok(bizProductCategoryService.tree());
    }

    @ApiOperation(value = "全部分类列表", notes = "扁平列表，用于下拉选择")
    @GetMapping("/list")
    public Result<List<BizProductCategory>> list() {
        return Result.ok(bizProductCategoryService.listAll());
    }

    @ApiOperation(value = "新增分类", notes = "可指定 parentId 作为子分类")
    @PostMapping
    public Result<Void> save(@RequestBody BizProductCategory entity) {
        bizProductCategoryService.save(entity);
        return Result.ok();
    }

    @ApiOperation(value = "更新分类")
    @PutMapping
    public Result<Void> update(@RequestBody BizProductCategory entity) {
        bizProductCategoryService.update(entity);
        return Result.ok();
    }

    @ApiOperation(value = "删除分类")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("分类ID") @PathVariable Long id) {
        bizProductCategoryService.deleteById(id);
        return Result.ok();
    }
}
