package com.tingbaby.memories.common.util;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Component;

import com.tingbaby.memories.common.exception.BusinessException;
import com.tingbaby.memories.config.AesProperties;

import lombok.extern.slf4j.Slf4j;

/**
 * author: suchao
 * date: 2026/12/09
 * AES 解密：前端（Web 端和小程序）用 crypto-js 把密码加密成 Base64 发过来，这里解开拿明文。
 * 算法必须是 AES/ECB/PKCS5Padding，和前端 crypto-js 的 { mode: ECB, padding: Pkcs7 } 对得上。
 */
@Slf4j
@Component
public class AesUtil {

    // Java 写 PKCS5Padding，实际就是 PKCS7，对 AES 块加密两者是同一个东西
    private static final String TRANSFORM = "AES/ECB/PKCS5Padding";

    private final SecretKey key;

    public AesUtil(AesProperties props) {
        // 获取密钥
        String secret = props.getSecret();
        // 获取密钥对应的字节数组
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        // 16 字节 = AES-128，24 = AES-192，32 = AES-256。其他长度 Cipher 直接不认，启动就失败
        if (bytes.length != 16 && bytes.length != 24 && bytes.length != 32) {
            throw new IllegalArgumentException(
                "tingbaby.aes.secret 长度必须是 16/24/32 字节，当前 " + bytes.length
            );
        }

        this.key = new SecretKeySpec(bytes, "AES");
    }

    /** 解密前端发来的密码密文。解不开（密钥不配/不是密文）统一抛「密码格式错误」 */
    public String decrypt(String cipherText) {
        Cipher cipher;
        try {
            // Cipher 不是线程安全的，不能当成员变量共用，每次解密都 new 一个
            cipher = Cipher.getInstance(TRANSFORM);
            // 拿到 Cipher 只是"机器搬上台"，还没插钥匙；init 指定解密模式 + 密钥后才能用
            cipher.init(Cipher.DECRYPT_MODE, key);
        } catch (GeneralSecurityException e) {
            throw BusinessException.serverError("AES 配置错误");
        }

        try {
            byte[] plain = cipher.doFinal(Base64.getDecoder().decode(cipherText));
            return new String(plain, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            // 到这里 = 密钥两边不一致，或者前端发的根本不是密文。日志只打原因不打密文
            log.warn("密码解密失败：密钥不匹配或密文不合法");
            throw BusinessException.badRequest("密码格式错误");
        }
    }

    /** 和前端 encrypt() 对应。验收时用来生成测试密文，平时业务不用 */
    public String encrypt(String plainText) {
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORM);
            cipher.init(Cipher.ENCRYPT_MODE, key);
            return Base64.getEncoder().encodeToString(cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw BusinessException.serverError("AES 加密失败");
        }
    }
}
