package com.tingbaby.memories.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * author: suchao
 * date: 2026/12/07
 * HTTP 客户端，调微信接口用。
 */
@Configuration
public class HttpConfig {

    // 建立连接最多等 3 秒
    private static final int CONNECT_TIMEOUT_MS = 3000;
    // 等对方返回内容最多等 5 秒
    private static final int READ_TIMEOUT_MS = 5000;

    // @Bean：这个方法的返回值交给 Spring 管理，别的地方直接注入 RestClient 就能拿到它
    @Bean
    public RestClient restClient() {
        // 发请求的「发动机」：决定怎么建立连接、怎么等回应。超时要在它身上设置
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(CONNECT_TIMEOUT_MS);
        factory.setReadTimeout(READ_TIMEOUT_MS);
        // 用 builder（组装器）把发动机装进去，组装出一个 RestClient
        return RestClient.builder().requestFactory(factory).build();
    }
}
