package com.tingbaby.memories.model.param.user;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * author: suchao
 * date: 2026/12/09
 * 修改密码入参。三个字段都是 AES 密文
 */
@Data
public class ChangePasswordParam {

    /** 旧密码的 AES 密文 */
    @NotBlank(message = "旧密码不能为空")
    private String oldPassword;

    /** 新密码的 AES 密文 */
    @NotBlank(message = "新密码不能为空")
    private String newPassword;

    /** 确认新密码的 AES 密文 */
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;
}
