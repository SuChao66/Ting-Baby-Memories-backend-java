package com.tingbaby.memories.controller.user;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tingbaby.memories.common.response.ApiResponse;
import com.tingbaby.memories.model.param.user.ChangePasswordParam;
import com.tingbaby.memories.model.param.user.PasswordLoginParam;
import com.tingbaby.memories.model.param.user.SetPasswordParam;
import com.tingbaby.memories.model.param.user.UpdateProfileParam;
import com.tingbaby.memories.model.vo.auth.LoginResponse;
import com.tingbaby.memories.model.vo.user.UserInfoResponse;
import com.tingbaby.memories.service.user.UserService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * author: suchao
 * date: 2026/12/07
 * 用户相关接口
 */
@Tag(name = "用户相关接口")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /** 我的信息 */
    @GetMapping("/user")
    public ApiResponse<UserInfoResponse> me() {
        return ApiResponse.ok(userService.getCurrentUser());
    }

    /** 
     * 账号密码登录（白名单，不用带 token）。
     * 请求格式和 Web 端一致：password 传 AES 密文 
     */
    @PostMapping("/user/login")
    public ApiResponse<LoginResponse> login(@RequestBody @Valid PasswordLoginParam param) {
        return ApiResponse.ok(
            userService.loginByPassword(param.getUsername(), param.getPassword()));
    }

    /** 首次设置用户名和密码（要登录） */
    @PostMapping("/user/set-password")
    public ApiResponse<Void> setPassword(@RequestBody @Valid SetPasswordParam param) {
        userService.setPassword(param.getUsername(), param.getPassword(), param.getConfirmPassword());
        return ApiResponse.ok();
    }

    /** 修改密码：改完返回新 token，前端拿它换掉旧 token */
    @PostMapping("/user/change-password")
    public ApiResponse<LoginResponse> changePassword(@RequestBody @Valid ChangePasswordParam param) {
        return ApiResponse.ok(
            userService.changePassword(param.getOldPassword(), param.getNewPassword(), param.getConfirmPassword())
        );
    }

    /** 更新用户信息 */
    @PutMapping("/user/profile")
    public ApiResponse<UserInfoResponse> updateProfile(@RequestBody @Valid UpdateProfileParam param) {
        return ApiResponse.ok(
            userService.updateProfile(param.getNickname(), param.getGender(), param.getBirthday(), param.getAvatarUrl())
        );
    }
}
