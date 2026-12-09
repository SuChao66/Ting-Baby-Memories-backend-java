package com.tingbaby.memories.model.param.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * author: suchao
 * date: 2026/12/09
 * 首次设置用户名和密码入参。password/confirmPassword 都是 AES 密文
 */
@Data
public class SetPasswordParam {

    /** 用户名，和 t_user.username 一致，最长 50（列宽） */
    @NotBlank(message = "用户名不能为空")
    @Size(max = 50, message = "用户名最长50个字符")
    private String username;

    /** 密码，AES 加密后的密文 */
    @NotBlank(message = "密码不能为空")
    private String password;

    /** 确认密码，AES 加密后的密文 */
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;
}
