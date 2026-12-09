package com.tingbaby.memories.common.controller;

import com.tingbaby.memories.common.response.ApiResponse;

import org.springframework.web.bind.annotation.GetMapping;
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

    @GetMapping
    public ApiResponse<Map<String, String>> ping() {
        return ApiResponse.ok(Map.of("msg", "pong"));
    }
}