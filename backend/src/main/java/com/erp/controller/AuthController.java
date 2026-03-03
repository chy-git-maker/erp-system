package com.erp.controller;

import com.erp.common.Result;
import com.erp.service.AuthService;
import com.erp.vo.LoginVO;
import com.erp.vo.UserInfoVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Map;

@Api(tags = "认证模块")
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @ApiOperation(value = "用户登录", notes = "传入用户名、密码，返回 token 与用户信息；无需携带 Authorization")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginVO vo, HttpServletRequest request) {
        return Result.ok(authService.login(vo, request));
    }

    @ApiOperation(value = "获取当前用户信息", notes = "需在请求头携带 Authorization: Bearer {token}")
    @GetMapping("/userInfo")
    public Result<UserInfoVO> userInfo(@RequestAttribute("userId") Long userId) {
        return Result.ok(authService.getUserInfo(userId));
    }
}
