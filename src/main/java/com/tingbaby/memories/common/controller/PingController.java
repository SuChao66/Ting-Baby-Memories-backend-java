package com.tingbaby.memories.common.controller;

import com.tingbaby.memories.common.exception.BusinessException;
import com.tingbaby.memories.common.response.ApiResponse;
import com.tingbaby.memories.module.user.entity.User;
import com.tingbaby.memories.module.user.mapper.UserMapper;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 自检接口：第 1 份的验收用，ping() 也可以给 nginx 做健康检查。
 * 验收通过后删掉 business() 和 boom()，只留 ping()。
 */
@RestController
@RequestMapping("/api/v1/ping")
public class PingController {

    private final UserMapper userMapper;

    // 构造函数
    public PingController(UserMapper userMapper) {
        this.userMapper = userMapper;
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
}