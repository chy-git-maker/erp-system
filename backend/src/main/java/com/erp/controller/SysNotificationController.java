package com.erp.controller;

import com.erp.common.Result;
import com.erp.entity.SysNotification;
import com.erp.service.SysNotificationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "系统管理-通知")
@RestController
@RequestMapping("/system/notification")
public class SysNotificationController {

    @Autowired
    private SysNotificationService sysNotificationService;

    @ApiOperation(value = "当前用户通知列表", notes = "可按已读/未读筛选；userId 从 token 解析")
    @GetMapping("/list")
    public Result<List<SysNotification>> list(@RequestAttribute("userId") Long userId,
                                               @ApiParam("是否已读：1已读 0未读") @RequestParam(required = false) Integer isRead) {
        return Result.ok(sysNotificationService.listByUser(userId, isRead));
    }

    @ApiOperation(value = "未读通知数量")
    @GetMapping("/unreadCount")
    public Result<Integer> unreadCount(@RequestAttribute("userId") Long userId) {
        return Result.ok(sysNotificationService.countUnread(userId));
    }

    @ApiOperation(value = "标记通知为已读")
    @PutMapping("/read/{id}")
    public Result<Void> read(@ApiParam("通知ID") @PathVariable Long id) {
        sysNotificationService.read(id);
        return Result.ok();
    }
}
