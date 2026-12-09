package com.tingbaby.memories.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * author: suchao
 * date: 2026/12/07
 * 读 Nacos 里 tingbaby.wechat.* 两项。
 * @Validated 让 appid/secret 为空时启动直接失败。
 */
@Data
@Validated
@Component
@ConfigurationProperties(prefix = "tingbaby.wechat")
public class WechatProperties {

    /** 小程序后台的AppID, wx开头 */
    @NotBlank(message = "tingbaby.wechat.appId 未配置")
    private String appid;

    /** 小程序后台的 AppSecret，只在 Nacos，不进 git */
    @NotBlank(message = "tingbaby.wechat.secret 未配置")
    private String secret;
}
