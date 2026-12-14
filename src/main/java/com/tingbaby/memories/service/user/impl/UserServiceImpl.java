package com.tingbaby.memories.service.user.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tingbaby.memories.auth.AuthContext;
import com.tingbaby.memories.common.exception.BusinessException;
import com.tingbaby.memories.common.util.AesUtil;
import com.tingbaby.memories.common.util.JwtUtil;
import com.tingbaby.memories.mapper.user.UserMapper;
import com.tingbaby.memories.model.entity.user.User;
import com.tingbaby.memories.model.vo.auth.LoginResponse;
import com.tingbaby.memories.model.vo.user.UserInfoResponse;
import com.tingbaby.memories.service.user.UserConverter;
import com.tingbaby.memories.service.user.UserService;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class UserServiceImpl implements UserService {

    // 账号状态：1 正常 0 禁用（和 AuthServiceImpl 里的约定一致）
    private static final int STATUS_OK = 1;
    // 密码强度：和 Web 端 PASSWORD_REGEX 一字不差（至少6位，大小写字母+数字+特殊字符）
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?`~]).{6,}$");

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AesUtil aesUtil;
    private final JwtUtil jwtUtil;

    /**
     * 获取当前登录用户的信息
     */
    @Override
    public UserInfoResponse getCurrentUser() {
        // 拦截器刚查过一次，正常不会为 null；逻辑删除的极端情况兜个底
        User user = userMapper.selectById(AuthContext.get());
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        
        return UserConverter.toUserInfoResponse(user);
    }

    /**
     * 账号密码登录
     */
    @Override
    public LoginResponse loginByPassword(String username, String password) {
        // 1.解密，密文不合法或密钥不配，AesUtil 里已经抛了「密码格式错误」
        String raw = aesUtil.decrypt(password);

        // 2.按用户名查
        User user = findByUsername(username);
        if (user == null) {
            throw BusinessException.badRequest("用户名或密码错误");
        }

        // 3.只是微信登录过的账户，密码是NULL，不能拿去比哈希
        if (user.getPassword() == null) {
            throw BusinessException.badRequest("该账号未设置密码，请先用微信登录，再到设置里开启账号密码");
        }

        // 4.验证密码。BCrypt 加盐，同一明文两次哈希不同，只能用 matches
        if (!passwordEncoder.matches(raw, user.getPassword())) {
            throw BusinessException.badRequest("用户名或密码错误");
        }

        // 5.密码对了再查是否禁用
        if (user.getStatus() != STATUS_OK) {
            throw BusinessException.forbidden("该账号已被禁用");
        }

        // 6.更新最新登录时间。setUpdatedAt(null) 让数据库的 ON UPDATE CURRENT_TIMESTAMP 生效
        user.setLastLoginAt(LocalDateTime.now());
        user.setUpdatedAt(null);
        userMapper.updateById(user);

        // 7.签token + 返回
        return buildLoginResponse(user);
    }


    /**
     * 设置密码
     */
    @Override
    public void setPassword(String username, String password, String confirmPassword) {
        // 1.解密 + 确认密码一致 + 强度达标
        String raw = decodeAndCheck(password, confirmPassword);

        // 2.当前用户。拦截器把 userId 放进了 AuthContext
        User user = userMapper.selectById(AuthContext.get());
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }

        // 3.设置过的不允许再走这里：防止不知道旧密码的人直接覆盖密码
        if (user.getPassword() != null) {
            throw BusinessException.badRequest("已设置过密码，请走修改密码");
        }

        // 4.用户名和BCrypt哈希一起入库
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(raw));
        user.setUpdatedAt(null);

        try {
            userMapper.updateById(user);
        } catch (DuplicateKeyException e) {
            // uk_username 唯一索引：用户名被人占了
            throw BusinessException.badRequest("用户名已被占用");
        }
    }


    /**
     * 修改密码
     */
    @Override
    public LoginResponse changePassword(String oldPassword, String newPassword, String confirmPassword) {
        // 1.解密 + 一致性 + 强度
        String raw = decodeAndCheck(newPassword, confirmPassword);
        String oldRaw = aesUtil.decrypt(oldPassword);

        // 2.当前用户
        User user = userMapper.selectById(AuthContext.get());
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }

        // 3.没设置过密码的，不可能修改密码
        if (user.getPassword() == null) {
            throw BusinessException.badRequest("该账号未设置密码，请先用微信登录，再到设置里开启账号密码");
        }

        // 4.旧密码必须对
        if (!passwordEncoder.matches(oldRaw, user.getPassword())) {
            throw BusinessException.badRequest("旧密码不正确");
        }

        // 5.新密码不能和旧密码一样
        if (passwordEncoder.matches(raw, user.getPassword())) {
            throw BusinessException.badRequest("新密码不能和旧密码一样");
        }

        // 6.改密码 + 密码版本 + 1
        user.setPassword(passwordEncoder.encode(raw));
        user.setPasswordVersion(user.getPasswordVersion() + 1);
        user.setUpdatedAt(null);
        userMapper.updateById(user);

        return buildLoginResponse(user);
    }

    /**
     * 更新用户信息
     */
    @Override
    public UserInfoResponse updateProfile(String nickname, Integer gender, LocalDate birthday, String avatarUrl) {
        User user = userMapper.selectById(AuthContext.get());
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }

        user.setNickname(nickname);
        user.setGender(gender);
        user.setBirthday(birthday);
        user.setAvatarUrl(avatarUrl);
        user.setUpdatedAt(null);
        userMapper.updateById(user);

        return UserConverter.toUserInfoResponse(user);
    }

    // 按用户名查
    public User findByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);

        return userMapper.selectOne(wrapper);
    }

    // 登录的收尾：签 token + 组装返回。密码登录用它；
    // isNewUser 固定 false（新用户只可能从微信登录来）
    private LoginResponse buildLoginResponse(User user) {
        LoginResponse response = new LoginResponse();

        response.setToken(jwtUtil.sign(user.getId(), user.getPasswordVersion()));
        response.setIsNewUser(false);
        response.setUser(UserConverter.toUserInfoResponse(user));

        return response;
    }

    // 解密两个密码 + 确认一致 + 强度校验，设置密码和修改密码共用
    private String decodeAndCheck(String password, String confirmPassword) {
        String raw = aesUtil.decrypt(password);
        String confirm = aesUtil.decrypt(confirmPassword);

        if (!raw.equals(confirm)) {
            throw BusinessException.badRequest("两次输入的密码不一致");
        }

        // 校验密码强度
        checkPasswordRule(raw);

        return raw;
    }

    // 校验密码强度:注意校验的是解密后的明文——旧 Node 后端错把 AES 密文当明文校验，形同虚设
    private void checkPasswordRule(String password) {
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            throw BusinessException.badRequest("密码至少6位，需包含大小写字母、数字和特殊字符");
        }
    }
}
