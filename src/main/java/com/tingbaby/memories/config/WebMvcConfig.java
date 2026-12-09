package com.tingbaby.memories.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.tingbaby.memories.auth.AuthInterceptor;

import lombok.RequiredArgsConstructor;

/**
 * author: suchao
 * date: 2026/12/07
 * 注册拦截器（白名单）。默认 /api/v1/** 全部要登录，公开接口写进排除名单。
 * 以后加公开接口，必须来这里加一行，否则 401。
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    @Override 
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
            .addPathPatterns("/api/v1/**")
            .excludePathPatterns(
                "/api/v1/auth/login", // 登录接口不需要鉴权
                "/api/v1/user/login", // 账号密码登录不需要鉴权
                "/api/v1/ping/**", // ping 接口不需要鉴权
                "/error" // Spring 自己的错误页，被拦会盖掉真实错误
            );
    }
}
