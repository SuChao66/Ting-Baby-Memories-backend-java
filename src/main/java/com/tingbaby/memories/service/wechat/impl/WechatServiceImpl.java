package com.tingbaby.memories.service.wechat.impl;

import java.net.URI;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tingbaby.memories.common.exception.BusinessException;
import com.tingbaby.memories.config.WechatProperties;
import com.tingbaby.memories.model.vo.wechat.Code2SessionResponse;
import com.tingbaby.memories.service.wechat.WechatService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * author: suchao
 * date: 2026/12/07
 * 调微信接口，把 code 换成 openid。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatServiceImpl implements WechatService {

    // 微信换 openid 的接口地址。%s 是占位符，运行时换成 appid、secret、code
    private static final String CODE2SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code";

    // 微信返回的错误码，0表示成功
    private static final int ERRCODE_SUCCESS = 0;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final WechatProperties wechatProperties;

    @Override
    public String codeToOpenid(String code) {
        // 1.把appid、secret、code 按照 URL 格式拼接起来
        String url = String.format(
            CODE2SESSION_URL, 
            wechatProperties.getAppid(), 
            wechatProperties.getSecret(), 
            code
        );

        // 2.发GET请求，拿到微信返回的 JSON 字符串
        String body;
        try {
            body = restClient
                .get()  // 请求方式：GET
                .uri(URI.create(url)) // 地址
                .retrieve() // 发出去
                .body(String.class); // 把返回的内容转成 String 类型
        } catch (RestClientException e) {
            // 网络不通、超时、微信返回 5xx，都会走到这里
            // 只记异常类型，不记 e 本身：e 的信息里带着完整地址，里面有 secret
            log.error("请求微信 code2session 失败，异常类型：{}", e.getClass().getSimpleName());
            throw BusinessException.serverError("微信服务暂时不可用，请稍后再试");
        }

        // 3.把json字符串转成java对象
        Code2SessionResponse response;
        try {
            response = objectMapper.readValue(body, Code2SessionResponse.class);
        } catch (JsonProcessingException e) {
            // 微信返回的不是合法 JSON，极少见
            log.error("解析微信返回失败");
            throw BusinessException.serverError("微信服务暂时不可用，请稍后再试");
        }

        // 4. 微信说失败了：最常见的是 40029，code 无效或已经用过
        Integer errcode = response.getErrcode();
        if (errcode != null && errcode != ERRCODE_SUCCESS) {
            // 把微信的错误码记下来，排查配置问题全靠这一行
            log.warn("微信 code2session 失败 errcode={} errmsg={}", errcode, response.getErrmsg());
            throw BusinessException.unauthorized("登录凭证无效，请重新登录");
        }

        // 5.取出openid
        String openid = response.getOpenid();
        if (openid == null || openid.isEmpty()) {
            throw BusinessException.serverError("微信服务暂时不可用，请稍后再试");
        }

        return openid;
    }

}
