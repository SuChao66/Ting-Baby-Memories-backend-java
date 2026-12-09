package com.tingbaby.memories.model.vo.auth;

import com.tingbaby.memories.model.vo.user.UserInfoResponse;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * author: suchao
 * date: 2026/12/08
 * 登录返回：token + 用户信息
 */
@Data
public class LoginResponse {

    @Schema(description = "登录凭证，后续请求放在 Authorization: Bearer 后面")
    private String token;

    @Schema(description = "是否第一次登录（这次登录刚建的号）")
    private Boolean isNewUser;

    @Schema(description = "用户信息")
    private UserInfoResponse user;
}
