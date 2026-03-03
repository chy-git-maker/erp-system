package com.erp.controller;

import com.erp.common.Result;
import com.erp.entity.SysDictData;
import com.erp.entity.SysDictType;
import com.erp.service.SysDictService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "系统管理-数据字典")
@RestController
@RequestMapping("/system/dict")
public class SysDictController {

    @Autowired
    private SysDictService sysDictService;

    @ApiOperation(value = "字典类型列表", notes = "支持按类型编码、名称、状态筛选")
    @GetMapping("/type/list")
    public Result<List<SysDictType>> typeList(
            @ApiParam("类型编码") @RequestParam(required = false) String dictType,
            @ApiParam("类型名称") @RequestParam(required = false) String dictName,
            @ApiParam("状态") @RequestParam(required = false) Integer status) {
        return Result.ok(sysDictService.listTypes(dictType, dictName, status));
    }

    @ApiOperation(value = "按类型编码获取字典项列表", notes = "如 user_status、order_status")
    @GetMapping("/data/type/{dictType}")
    public Result<List<SysDictData>> dataByType(@ApiParam("字典类型编码") @PathVariable String dictType) {
        return Result.ok(sysDictService.listByType(dictType));
    }

    @ApiOperation(value = "字典项列表", notes = "支持按类型、状态筛选")
    @GetMapping("/data/list")
    public Result<List<SysDictData>> dataList(
            @RequestParam(required = false) String dictType,
            @RequestParam(required = false) Integer status) {
        return Result.ok(sysDictService.listData(dictType, status));
    }

    @ApiOperation(value = "新增字典类型")
    @PostMapping("/type")
    public Result<Void> saveType(@RequestBody SysDictType entity) {
        sysDictService.saveType(entity);
        return Result.ok();
    }

    @ApiOperation(value = "更新字典类型")
    @PutMapping("/type")
    public Result<Void> updateType(@RequestBody SysDictType entity) {
        sysDictService.updateType(entity);
        return Result.ok();
    }

    @ApiOperation(value = "新增字典项")
    @PostMapping("/data")
    public Result<Void> saveData(@RequestBody SysDictData entity) {
        sysDictService.saveData(entity);
        return Result.ok();
    }

    @ApiOperation(value = "更新字典项")
    @PutMapping("/data")
    public Result<Void> updateData(@RequestBody SysDictData entity) {
        sysDictService.updateData(entity);
        return Result.ok();
    }

    @ApiOperation(value = "删除字典类型")
    @DeleteMapping("/type/{id}")
    public Result<Void> deleteType(@ApiParam("类型ID") @PathVariable Long id) {
        sysDictService.deleteType(id);
        return Result.ok();
    }

    @ApiOperation(value = "删除字典项")
    @DeleteMapping("/data/{id}")
    public Result<Void> deleteData(@ApiParam("字典项ID") @PathVariable Long id) {
        sysDictService.deleteData(id);
        return Result.ok();
    }
}
