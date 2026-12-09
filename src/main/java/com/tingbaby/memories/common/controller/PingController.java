package com.tingbaby.memories.common.controller;

import com.tingbaby.memories.common.response.ApiResponse;
import com.tingbaby.memories.common.util.AesUtil;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

/**
 * 自检接口：第 1 份的验收用，ping() 也可以给 nginx 做健康检查。
 * 验收通过后删掉 business() 和 boom()，只留 ping()。
 */
@RestController
@RequestMapping("/api/v1/ping")
@RequiredArgsConstructor 
public class PingController {

    private final AesUtil aesUtil;

    @GetMapping
    public ApiResponse<Map<String, String>> ping() {
        return ApiResponse.ok(Map.of("msg", "pong"));
    }

     /** 临时：把明文加密成 AES 密文，验收 curl 用。验收完整个删掉（第 11 节） */
    @GetMapping("/aes-encrypt")
    public ApiResponse<Map<String, String>> aesEncrypt(@RequestParam String text) {
        return ApiResponse.ok(Map.of("cipher", aesUtil.encrypt(text)));
    }
}