package com.tingbaby.memories.auth;

/**
 * author: suchao
 * date: 2026/12/07
 * 当前请求的用户 id。拦截器 set，Controller/Service 里 get。
 * ThreadLocal：Tomcat 一个请求一个线程，拦截器和 Controller 在同一线程，用它传值最省事。
 */
public class AuthContext {
    
    // 创建一个 ThreadLocal，存储当前请求的用户 id
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();

    private AuthContext() {}

    // 设置当前请求的用户 id
    public static void set(Long userId) {
        USER_ID.set(userId);
    }

    // 获取当前请求的用户 id
    public static Long get() {
        return USER_ID.get();
    }

    // 清空当前请求的用户 id
    public static void clear() {
        USER_ID.remove();
    }
}
