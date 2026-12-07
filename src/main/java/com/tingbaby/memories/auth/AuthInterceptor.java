package com.tingbaby.memories.auth;

import java.io.IOException;

import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tingbaby.memories.common.response.ApiResponse;
import com.tingbaby.memories.common.response.ResponseCode;
import com.tingbaby.memories.common.util.JwtUtil;
import com.tingbaby.memories.mapper.user.UserMapper;
import com.tingbaby.memories.model.entity.user.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * author: suchao
 * date: 2026/12/07
 * 鉴权拦截器：Bearer token → 解析 → 查库比对 pv 和 status → 放行并把 userId 放进 AuthContext。
 * 每次请求查一次主键，代价可忽略，换来改密/登出即时失效。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    /**
     * @RequiredArgsConstructor 等价于手动调用构造方法
     * public AuthInterceptor(JwtUtil jwtUtil, UserMapper userMapper, ObjectMapper objectMapper) {
            this.jwtUtil = jwtUtil;
            this.userMapper = userMapper;
            this.objectMapper = objectMapper;
        }
     */

    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(
        HttpServletRequest request, 
        HttpServletResponse response, 
        Object handler
    ) throws Exception {
        // 不是 Controller（比如静态资源、404）直接放行，让 Spring 该 404 就 404
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        // 获取token
        String token = extractBearer(request);
        if (token == null) {
            writeError(response, 401, ResponseCode.UNAUTHORIZED, "未授权，请先登录");
            return false;
        }

        Claims claims;
        try {
            claims = jwtUtil.parse(token);
        } catch (ExpiredJwtException e) {
            writeError(response, 401, ResponseCode.UNAUTHORIZED, "token 已过期，请重新登录");
            return false;
        } catch (JwtException e) {
            writeError(response, 401, ResponseCode.UNAUTHORIZED, "token 无效");
            return false;
        }

        Long userId = Long.valueOf(claims.getSubject());
        // 检查 pv 和 status
        Integer pv = claims.get("pv", Integer.class);
        User user = userMapper.selectById(userId);
        if (user == null || pv == null || !pv.equals(user.getPasswordVersion())) {
            writeError(response, 401, ResponseCode.UNAUTHORIZED, "登录状态已失效，请重新登录");
            return false;
        }

        if (user.getStatus() != 1) {
            writeError(response, 403, ResponseCode.FORBIDDEN, "账号已被禁用");
            return false;
        }

        // 把 userId 放进 AuthContext
        AuthContext.set(userId);
        return true;
    }

    @Override
    public void afterCompletion(
        HttpServletRequest request, 
        HttpServletResponse response, 
        Object handler, Exception ex
    ) {
        // 清除当前请求的用户 id，一定要清除，否则后面 Controller/Service 里可能拿到错误的 userId
        AuthContext.clear();
    }


    /** 取 Authorization: Bearer xxx 里的 xxx，没有或格式不对返回 null */
    public String extractBearer(HttpServletRequest request) {
        String header = request.getHeader("Authorization");

        // header 为空 或者 不是 Bearer 开头
        if (header == null || !header.startsWith("Bearer ")) {
            return null;
        }

        // 截断 Bearer 后面的内容
        return header.substring(7).trim();
    }

    /** 拦截器里不经过 GlobalExceptionHandler，需要自己写 JSON 响应 */
    public void writeError(HttpServletResponse response, int httpStatus, ResponseCode code, String message) throws IOException {
        response.setStatus(httpStatus);
        response.setContentType("application/json;charset=utf-8");
        objectMapper.writeValue(response.getWriter(), ApiResponse.error(code, message));
    }
}
