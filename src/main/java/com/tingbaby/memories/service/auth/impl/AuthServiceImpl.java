package com.tingbaby.memories.service.auth.impl;

import java.time.LocalDateTime;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tingbaby.memories.auth.AuthContext;
import com.tingbaby.memories.common.exception.BusinessException;
import com.tingbaby.memories.common.util.JwtUtil;
import com.tingbaby.memories.mapper.user.UserMapper;
import com.tingbaby.memories.model.entity.user.User;
import com.tingbaby.memories.model.vo.auth.LoginResponse;
import com.tingbaby.memories.service.auth.AuthService;
import com.tingbaby.memories.service.user.UserConverter;
import com.tingbaby.memories.service.wechat.WechatService;

import lombok.RequiredArgsConstructor;

/**
 * author: suchao
 * date: 2026/12/08
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    // 账号状态：正常（t_user 的约定是 0 禁用 1 正常，新用户入库默认就是 1）
    private static final int STATUS_OK = 1;

    private final WechatService wechatService;
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    @Override
    public LoginResponse login(String code) {
        // 1.根据 code 换 openid
        String openid = wechatService.codeToOpenid(code);
        
        // 2.根据openid登录
        return loginByOpenid(openid);
    }

    @Override
    public LoginResponse loginByOpenid(String openid) {
        // 1.按openid查询用户
        User user = findByOpenid(openid);
        // 如果user没有，则表示是新用户，创建之
        boolean isNewUser = (user == null);

        // 2.新用户，创建一条记录
        if (isNewUser) {
            user = createUser(openid);
            // 建完是 null：另一个请求刚建过（撞了唯一索引），再查一次就有了，而且不算新用户
            if (user == null) {
                user = findByOpenid(openid);
                isNewUser = false;
            }
        }

        // 3.如果user还是null，表示这个openid被注销过，旧记录占着唯一索引
        if (user == null) {
            throw BusinessException.forbidden("该账号已注销");
        }

        // 4.判断当前user是否被禁用
        if (user.getStatus() != STATUS_OK) {
            throw BusinessException.forbidden("该账号已被禁用");
        }

        // 5.老用户：更新最近的登录时间
        if (!isNewUser) {
            user.setLastLoginAt(LocalDateTime.now());
            user.setUpdatedAt(null);
            userMapper.updateById(user);
        }

        // 6.签 token。pv 用库里的值，拦截器每次请求都会比对
        String token = jwtUtil.sign(user.getId(), user.getPasswordVersion());

        // 7.组装返回数据
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setIsNewUser(isNewUser);
        response.setUser(UserConverter.toUserInfoResponse(user));

        return response;
    }


    @Override
    public void logout() {
        // 1. 拦截器已经确认过登录状态，这里直接按 userId 查用户
        User user = userMapper.selectById(AuthContext.get());
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }

        // 2.密码版本 + 1， 拦截器下次比对时 pv 对不上，旧 token 就失效了
        Integer newVersion = user.getPasswordVersion() + 1;
        user.setPasswordVersion(newVersion);

        // 3.让数据库自己更新 updateAt
        user.setUpdatedAt(null);
        userMapper.updateById(user);
    }

    // 按 openid 查，查不到返回 null
    public User findByOpenid(String openid) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getOpenid, openid);

        return userMapper.selectOne(wrapper);
    }

    // 新建用户。成功返回查出来的完整记录；撞了唯一索引返回 null
    public User createUser(String openid) {
        User user = new User();
        user.setOpenid(openid);
        user.setLastLoginAt(LocalDateTime.now());

        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            return null;
        }

        // insert 后 status、password_version 这些默认值还不在对象里，要重新查一次
        return findByOpenid(openid);
    }
}
