package com.erp.controller;

import com.erp.common.Result;
import com.erp.service.DashboardService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Api(tags = "数据大屏")
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @ApiOperation(value = "获取大屏统计数据", notes = "返回销售额、采购额、库存成本、客户排行、销售/采购趋势等；不传日期时默认近一个月")
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats(
            @ApiParam("统计开始日期，如 2024-01-01") @RequestParam(required = false) String startDate,
            @ApiParam("统计结束日期，如 2024-12-31") @RequestParam(required = false) String endDate) {
        return Result.ok(dashboardService.stats(startDate, endDate));
    }
}
