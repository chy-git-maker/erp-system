package com.erp.controller;

import com.erp.common.Result;
import com.erp.entity.SysConfig;
import com.erp.service.SysConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "系统管理-参数配置")
@RestController
@RequestMapping("/system/config")
public class SysConfigController {

    @Autowired
    private SysConfigService sysConfigService;

    @ApiOperation(value = "参数列表", notes = "支持按参数键模糊筛选")
    @GetMapping("/list")
    public Result<List<SysConfig>> list(@ApiParam("参数键") @RequestParam(required = false) String configKey) {
        return Result.ok(sysConfigService.list(configKey));
    }

    @ApiOperation(value = "根据参数键获取配置", notes = "如 sys.name、sys.version")
    @GetMapping("/key/{key}")
    public Result<SysConfig> getByKey(@ApiParam("参数键") @PathVariable String key) {
        return Result.ok(sysConfigService.getByKey(key));
    }

    @ApiOperation(value = "新增参数")
    @PostMapping
    public Result<Void> save(@RequestBody SysConfig entity) {
        sysConfigService.save(entity);
        return Result.ok();
    }

    @ApiOperation(value = "更新参数")
    @PutMapping
    public Result<Void> update(@RequestBody SysConfig entity) {
        sysConfigService.update(entity);
        return Result.ok();
    }

    @ApiOperation(value = "删除参数")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("配置ID") @PathVariable Long id) {
        sysConfigService.delete(id);
        return Result.ok();
    }
}
