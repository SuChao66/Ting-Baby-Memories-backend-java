package com.tingbaby.memories.service.auth;

import com.tingbaby.memories.model.vo.auth.LoginResponse;

public interface AuthService {

    /** 微信登录：code → openid → 找到或新建用户 → 签 token */
    LoginResponse login(String code);

    /** 已经有 openid 时的登录。login 内部用它；拿不到真实 code 时验收也用它 */
    LoginResponse loginByOpenid(String openid);

    /** 登出 */
    void logout();
}
