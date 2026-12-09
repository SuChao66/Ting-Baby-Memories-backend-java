package com.tingbaby.memories.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * author: suchao
 * date: 2026/12/09
 * 读 Nacos 里 tingbaby.aes.secret。@Validated 让 secret 为空时启动直接失败。
 */
@Data
@Validated
@Component
@ConfigurationProperties(prefix = "tingbaby.aes")
public class AesProperties {

    /** 密码加密密钥 */
    @NotBlank(message = "tingbaby.aes.secret 未配置")
    private String secret;
}
