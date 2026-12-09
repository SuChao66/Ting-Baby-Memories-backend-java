package com.tingbaby.memories.controller.auth;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
// 注意：必须是 Spring 的 RequestBody。自动补全列表里还有一个同名的
// io.swagger.v3.oas.annotations.parameters.RequestBody，那个只给接口文档用，不会读请求体
import org.springframework.web.bind.annotation.RequestBody;

import com.tingbaby.memories.common.response.ApiResponse;
import com.tingbaby.memories.model.param.auth.LoginParam;
import com.tingbaby.memories.model.vo.auth.LoginResponse;
import com.tingbaby.memories.service.auth.AuthService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * author: suchao
 * date: 2026/12/08
 * 登录相关接口。/auth/login 在白名单里，不用带 token；/auth/logout 要带。
 */
@Tag(name="登录相关接口")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** 微信登录：小程序把 wx.login 的 code 传过来 */
    // @RequestBody：请求体是 JSON，{"code": "xxx"}，Spring 自动把它变成 LoginParam 对象。
    // @Valid：校验参数，告诉 Spring 检查 LoginParam 上的 @NotBlank。不写这个注解，@NotBlank 就不生效。
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody @Valid LoginParam param) {
        return ApiResponse.ok(authService.login(param.getCode()));
    }

    /** 登出 */
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        authService.logout();
        return ApiResponse.ok();
    }
}
