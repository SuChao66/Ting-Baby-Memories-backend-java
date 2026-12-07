package com.tingbaby.memories.service.user;

import com.tingbaby.memories.model.vo.user.UserInfoResponse;

public interface UserService {

    /** 获取当前登录用户的信息 */
    UserInfoResponse getCurrentUser();
}
