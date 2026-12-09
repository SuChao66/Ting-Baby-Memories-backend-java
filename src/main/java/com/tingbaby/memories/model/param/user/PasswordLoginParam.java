package com.tingbaby.memories.model.param.user;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * author: suchao
 * date: 2026/12/09
 * 账号密码登录入参。password 是 AES 密文（Base64），前端加密后发的
 */
@Data
public class PasswordLoginParam {

    /** 用户名，明文 */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /** 密码的 AES 密文，前端 crypto-js 加密的 */
    @NotBlank(message = "密码不能为空")
    private String password;
}
