package com.tingbaby.memories.common.util;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import com.tingbaby.memories.config.JwtProperties;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.JwtParserBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * author: suchao
 * date: 2026/12/04
 * JWT 签发与解析。payload = {sub: 用户id, pv: 密码版本, iat, exp}
 */
@Component 
public class JwtUtil {

    // 签名用的密钥
    private final SecretKey key;
    // 默认有效期，来自nacos 的 tingbaby.jwt.expire
    private final Duration defaultExpire;

    public JwtUtil(JwtProperties props) {
        // 把配置里的字符串密钥转成密钥对象。不足 32 字节这里抛 WeakKeyException，启动失败
        this.key = Keys.hmacShaKeyFor(props.getSecret().getBytes(StandardCharsets.UTF_8));
        this.defaultExpire = props.getExpire();
    }

    /** 按配置里的有效期签发。登录时用这个 */
    public String sign(Long userId, int passwordVersion) {
        return sign(userId, passwordVersion, defaultExpire);
    }

    /** 指定有效期签发。测试的时候用，比如签一个已经过期的 token */
    public String sign(Long userId, int passwordVersion, Duration ttl) {

        // 1.计算签发时间和过期时间
        Date now = new Date();
        Date expireAt = new Date(now.getTime() + ttl.toMillis());

        // 2.往token中塞内容
        JwtBuilder builder = Jwts.builder();
        builder.subject(String.valueOf(userId)); // sub：用户 id
        builder.claim("pv", passwordVersion); // pv：密码版本，改密后 +1，老 token 就失效
        builder.issuedAt(now); // iat：签发时间
        builder.expiration(expireAt); // exp：过期时间

        // 3.用密钥签名，生成最终的字符串
        builder.signWith(key);

        return builder.compact();
    }

    /**
     * 解析并验签。签名错/格式错抛 JwtException，过期抛 ExpiredJwtException（是 JwtException 的子类，
     * 拦截器要先 catch 子类再 catch 父类）。
     */
    public Claims parse(String token) {
        // 1.新建解析器，传入密钥
        JwtParserBuilder parserBuilder = Jwts.parser();
        parserBuilder.verifyWith(key);

        JwtParser parser = parserBuilder.build();

        // 2.解析。签名不对、格式不对、已过期，都在这一行抛异常
        Jws<Claims> jws = parser.parseSignedClaims(token);

        // 3.取出payload
        return jws.getPayload();
    }
}
