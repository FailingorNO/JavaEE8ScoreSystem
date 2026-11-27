package com.example.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 密码工具：库里不存明文，只存 SHA-256 十六进制串。
 *
 * 实验环境说明：真实项目应使用带随机盐的慢哈希（BCrypt / PBKDF2 / Argon2），
 * 这里用 SHA-256 是为了让「不存明文」这件事在库表里一眼看得出来，
 * 同时不引入第三方依赖。admin / 123456 的哈希见 sql/init_lab3.sql。
 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    /** 明文 → 64 位小写十六进制串。 */
    public static String sha256Hex(String raw) {
        if (raw == null) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16));
                sb.append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // JDK 一定带 SHA-256，理论上走不到这里
            throw new IllegalStateException("当前 JDK 缺少 SHA-256 实现", e);
        }
    }

    /** 校验明文是否与库里的哈希一致（比较哈希，不比较明文）。 */
    public static boolean matches(String raw, String storedHash) {
        if (raw == null || storedHash == null) {
            return false;
        }
        return sha256Hex(raw).equalsIgnoreCase(storedHash.trim());
    }
}
