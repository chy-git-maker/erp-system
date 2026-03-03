package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.BizFundAccount;
import com.erp.service.BizFundAccountService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "资金管理-资金账户")
@RestController
@RequestMapping("/biz/fund/account")
public class BizFundAccountController {

    @Autowired
    private BizFundAccountService bizFundAccountService;

    @ApiOperation(value = "分页查询资金账户", notes = "支持按类型、状态筛选")
    @GetMapping("/page")
    public Result<PageResult<BizFundAccount>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @ApiParam("账户类型：bank/cash/alipay/wechat") @RequestParam(required = false) String accountType,
            @ApiParam("状态：1正常 0禁用") @RequestParam(required = false) Integer status) {
        return Result.ok(bizFundAccountService.page(pageNum, pageSize, accountType, status));
    }

    @ApiOperation(value = "全部账户列表", notes = "不分页，用于下拉选择")
    @GetMapping("/list")
    public Result<List<BizFundAccount>> list() {
        return Result.ok(bizFundAccountService.listAll());
    }

    @ApiOperation(value = "根据ID获取账户详情")
    @GetMapping("/{id}")
    public Result<BizFundAccount> getById(@ApiParam("账户ID") @PathVariable Long id) {
        return Result.ok(bizFundAccountService.getById(id));
    }

    @ApiOperation(value = "新增资金账户")
    @PostMapping
    public Result<Void> save(@RequestBody BizFundAccount entity, @RequestAttribute("userId") Long userId) {
        bizFundAccountService.save(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "更新资金账户")
    @PutMapping
    public Result<Void> update(@RequestBody BizFundAccount entity, @RequestAttribute("userId") Long userId) {
        bizFundAccountService.update(entity, userId);
        return Result.ok();
    }

    @ApiOperation(value = "删除资金账户")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("账户ID") @PathVariable Long id) {
        bizFundAccountService.deleteById(id);
        return Result.ok();
    }
}
