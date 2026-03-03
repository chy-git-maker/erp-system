package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.SysOperationLog;
import com.erp.service.SysOperationLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "系统管理-操作日志")
@RestController
@RequestMapping("/system/log")
public class SysOperationLogController {

    @Autowired
    private SysOperationLogService sysOperationLogService;

    @ApiOperation(value = "分页查询操作日志", notes = "支持按用户名、模块筛选")
    @GetMapping("/page")
    public Result<PageResult<SysOperationLog>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("用户名") @RequestParam(required = false) String username,
            @ApiParam("模块名") @RequestParam(required = false) String module) {
        return Result.ok(sysOperationLogService.page(pageNum, pageSize, username, module));
    }
}
