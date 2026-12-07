package com.tingbaby.memories.config;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * author: suchao
 * date: 2026/12/04
 * 读 Nacos 里 tingbaby.jwt.* 两项。@Validated 让 secret 为空时启动直接失败。
 */
@Data 
@Validated
@Component
@ConfigurationProperties(prefix = "tingbaby.jwt")
public class JwtProperties {

    // 默认有效期 7 天
    private static final Integer EXPIRE_DAY = 7;

    /** HS256 密钥，至少 32 字节，太短 JwtUtil 构造时也会报错 */
    @NotBlank(message = "tingbaby.jwt.secret 未配置")
    private String secret;

    /** token 有效期，配置写 7d */
    private Duration expire = Duration.ofDays(EXPIRE_DAY);
}
