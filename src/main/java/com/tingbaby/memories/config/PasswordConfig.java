package com.tingbaby.memories.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * author: suchao
 * date: 2026/12/09
 * 密码加密器。谁要加密/验密码就注入 PasswordEncoder，不直接 new BCryptPasswordEncoder。
 */
@Configuration 
public class PasswordConfig {
    /**
     * BCrypt 和 AES 是两码事：
     * AES 是可逆加密（能解回来），
     * BCrypt 是单向哈希（解不回来），专给存密码用的。库里存哈希，就算数据库拖走了也拿不到明文
     */

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
