package com.tingbaby.memories.service.user;

import java.time.LocalDate;

import com.tingbaby.memories.model.vo.auth.LoginResponse;
import com.tingbaby.memories.model.vo.user.UserInfoResponse;

public interface UserService {

    /** 获取当前登录用户的信息 */
    UserInfoResponse getCurrentUser();

    /** 账号密码登录，返回新 token */
    LoginResponse loginByPassword(String username, String password);

    /** 首次设置用户名和密码（微信登录的账号用来开启账号密码登录） */
    void setPassword(String username, String password, String confirmPassword);

    /** 修改密码, 密码版本 +1 后旧 token 全失效，返回新 token 让前端直接换上 */
    LoginResponse changePassword(String oldPassword, String newPassword, String confirmPassword);

    /** 更新用户信息 */
    UserInfoResponse updateProfile(String nickname, Integer gender, LocalDate birthday, String avatarUrl);
}
