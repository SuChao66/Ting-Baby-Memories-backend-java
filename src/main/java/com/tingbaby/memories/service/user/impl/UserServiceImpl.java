package com.tingbaby.memories.service.user.impl;

import org.springframework.stereotype.Service;

import com.tingbaby.memories.auth.AuthContext;
import com.tingbaby.memories.common.exception.BusinessException;
import com.tingbaby.memories.mapper.user.UserMapper;
import com.tingbaby.memories.model.entity.user.User;
import com.tingbaby.memories.model.vo.user.UserInfoResponse;
import com.tingbaby.memories.service.user.UserService;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    @Override
    public UserInfoResponse getCurrentUser() {
        // 拦截器刚查过一次，正常不会为 null；逻辑删除的极端情况兜个底
        User user = userMapper.selectById(AuthContext.get());
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }

        // 实体 → vo，一个字段一行。password / openid / isDeleted 不拷，所以前端拿不到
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
