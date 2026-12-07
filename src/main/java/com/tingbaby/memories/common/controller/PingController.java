package com.tingbaby.memories.common.controller;

import com.tingbaby.memories.common.exception.BusinessException;
import com.tingbaby.memories.common.response.ApiResponse;
import com.tingbaby.memories.common.util.JwtUtil;
import com.tingbaby.memories.model.entity.user.User;
import com.tingbaby.memories.mapper.user.UserMapper;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Map;

/**
 * 自检接口：第 1 份的验收用，ping() 也可以给 nginx 做健康检查。
 * 验收通过后删掉 business() 和 boom()，只留 ping()。
 */
@RestController
@RequestMapping("/api/v1/ping")
public class PingController {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    // 构造函数
    public PingController(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping
    public ApiResponse<Map<String, String>> ping() {
        return ApiResponse.ok(Map.of("msg", "pong"));
    }

    @GetMapping("/business")
    public ApiResponse<Void> business() {
        throw BusinessException.badRequest("演示业务错误");
    }

    @GetMapping("/boom")
    public ApiResponse<Void> boom() {
        throw new IllegalStateException("故意抛出的异常");
    }

    /** 临时：插一条测试用户，看雪花 ID 和默认值 */
    @GetMapping("/user/insert")
    public ApiResponse<User> insertUser() {
        User user = new User();
        user.setOpenid("test_" + System.currentTimeMillis());
        user.setNickname("测试用户");
        // 操作数据库，插入成功后，id 会自动回填到 user.id
        userMapper.insert(user);

        return ApiResponse.ok(user);
    }

    /** 临时：按 id 查 */
    // - `@RequestParam`：取 `?name=xxx` 问号后面的参数
    // - `@PathVariable`：取 `/user/{id}` 路径大括号 `{}` 里面的参数
    @GetMapping("/user/{id}")
    public ApiResponse<User> getUser(@PathVariable Long id) {
        return ApiResponse.ok(userMapper.selectById(id));
    }

    /** 临时：逻辑删除 */
    @DeleteMapping("/user/{id}")
    public ApiResponse<Integer> deleteUser(@PathVariable Long id) {
        return ApiResponse.ok(userMapper.deleteById(id));
    }

    /** 临时：签测试 token。pv 要和库里 password_version 一致；expired=true 签一个已过期的 */
    @GetMapping("/token")
    public ApiResponse<Map<String, String>> token(@RequestParam(required = false) Long id,
                                                  @RequestParam(defaultValue = "0") int pv,
                                                  @RequestParam(defaultValue = "false") boolean expired) {
        long uid = id == null ? 1L : id;
        String token = expired
                ? jwtUtil.sign(uid, pv,Duration.ofSeconds(-1))
                : jwtUtil.sign(uid, pv);
        return ApiResponse.ok(Map.of("token", token));
    }
}