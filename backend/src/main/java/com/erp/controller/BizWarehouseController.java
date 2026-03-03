package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.BizWarehouse;
import com.erp.service.BizWarehouseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "基础数据-仓库")
@RestController
@RequestMapping("/biz/warehouse")
public class BizWarehouseController {

    @Autowired
    private BizWarehouseService bizWarehouseService;

    @ApiOperation(value = "分页查询仓库", notes = "支持按编码、名称、状态筛选")
    @GetMapping("/page")
    public Result<PageResult<BizWarehouse>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("仓库编码") @RequestParam(required = false) String warehouseCode,
            @ApiParam("仓库名称") @RequestParam(required = false) String warehouseName,
            @ApiParam("状态：1正常 0禁用") @RequestParam(required = false) Integer status) {
        return Result.ok(bizWarehouseService.page(pageNum, pageSize, warehouseCode, warehouseName, status));
    }

    @ApiOperation(value = "全部仓库列表", notes = "不分页，用于下拉选择")
    @GetMapping("/list")
    public Result<List<BizWarehouse>> list() {
        return Result.ok(bizWarehouseService.listAll());
    }

    @ApiOperation(value = "根据ID获取仓库详情")
    @GetMapping("/{id}")
    public Result<BizWarehouse> getById(@ApiParam("仓库ID") @PathVariable Long id) {
        return Result.ok(bizWarehouseService.getById(id));
    }

    @ApiOperation(value = "新增仓库")
    @PostMapping
    public Result<Void> save(@RequestBody BizWarehouse entity, @RequestAttribute("userId") Long userId) {
        bizWarehouseService.save(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "更新仓库")
    @PutMapping
    public Result<Void> update(@RequestBody BizWarehouse entity, @RequestAttribute("userId") Long userId) {
        bizWarehouseService.update(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "删除仓库")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("仓库ID") @PathVariable Long id) {
        bizWarehouseService.deleteById(id);
        return Result.ok();
    }
}
