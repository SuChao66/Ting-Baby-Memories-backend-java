package com.tingbaby.memories.model.param.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * author: suchao
 * date: 2026/12/07
 * 登录入参：小程序 wx.login 拿到的 code
 */
@Data
public class LoginParam {

    /** wx.login 返回的临时凭证，只能用一次，5 分钟内有效 */
    @NotBlank(message = "code 不能为空")
    private String code;
}
