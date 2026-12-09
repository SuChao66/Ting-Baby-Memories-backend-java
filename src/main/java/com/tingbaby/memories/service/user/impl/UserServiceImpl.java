package com.tingbaby.memories.service.user.impl;

import org.springframework.stereotype.Service;

import com.tingbaby.memories.auth.AuthContext;
import com.tingbaby.memories.common.exception.BusinessException;
import com.tingbaby.memories.mapper.user.UserMapper;
import com.tingbaby.memories.model.entity.user.User;
import com.tingbaby.memories.model.vo.user.UserInfoResponse;
import com.tingbaby.memories.service.user.UserConverter;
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
        
        return UserConverter.toUserInfoResponse(user);
    }
}
