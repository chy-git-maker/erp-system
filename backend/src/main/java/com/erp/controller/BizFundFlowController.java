package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.BizFundFlow;
import com.erp.service.BizFundFlowService;
import com.erp.service.FundFlowRebuildService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Api(tags = "资金管理-资金流水")
@RestController
@RequestMapping("/biz/fund/flow")
public class BizFundFlowController {

    @Autowired
    private BizFundFlowService service;
    @Autowired
    private FundFlowRebuildService rebuildService;

    @ApiOperation(value = "分页查询资金流水", notes = "支持按账户、流水类型、关联订单号筛选；采购付款/销售收款与采购管理、销售管理订单数据一致")
    @GetMapping("/page")
    public Result<PageResult<BizFundFlow>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("资金账户ID") @RequestParam(required = false) Long fundAccountId,
            @ApiParam("流水类型") @RequestParam(required = false) String flowType,
            @ApiParam("关联订单号(采购/销售)") @RequestParam(required = false) String relatedOrderNo) {
        return Result.ok(service.page(pageNum, pageSize, fundAccountId, flowType, relatedOrderNo));
    }

    @ApiOperation(value = "重建资金流水", notes = "清空资金流水后，从采购付款、销售收款、转账模块的已确认数据重新填入，使流水与三模块一致")
    @PostMapping("/rebuild")
    public Result<Map<String, Object>> rebuild() {
        int count = rebuildService.rebuild();
        Map<String, Object> data = new HashMap<>();
        data.put("count", count);
        data.put("message", "已从采购付款、销售收款、转账的已确认数据重新生成 " + count + " 条流水，与采购管理、销售管理模块一致");
        return Result.ok(data);
    }
}
