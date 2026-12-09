package com.tingbaby.memories.service.user;

import com.tingbaby.memories.model.entity.user.User;
import com.tingbaby.memories.model.vo.user.UserInfoResponse;

/**
 * author: suchao
 * date: 2026/12/08
 * 实体 → vo。登录和「我的信息」两个地方都要用，所以单独抽出来。
 * 不依赖任何配置，所以写成静态方法，不用 @Component。
 */
public class UserConverter {
    /** 工具类不需要 new，构造方法写成 private，别人就 new 不出来 */

    private UserConverter() {}

    public static UserInfoResponse toUserInfoResponse(User user) {
        UserInfoResponse vo = new UserInfoResponse();
        vo.setId(user.getId());
        vo.setNickname(user.getNickname());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setGender(user.getGender());
        vo.setPhone(user.getPhone());
        vo.setBirthday(user.getBirthday());
        vo.setHasPassword(user.getPassword() != null);
        vo.setCreatedAt(user.getCreatedAt());

        return vo;
    }
}
