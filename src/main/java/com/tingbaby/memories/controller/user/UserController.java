package com.tingbaby.memories.controller.user;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tingbaby.memories.common.response.ApiResponse;
import com.tingbaby.memories.model.vo.user.UserInfoResponse;
import com.tingbaby.memories.service.user.UserService;

import io.swagger.v3.oas.annotations.tags.Tag;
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
}
