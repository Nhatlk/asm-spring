package com.edu.project. utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

public class TokenUtil {

    // Tạo chuỗi ngẫu nhiên (dùng cho cả Series và Token)
    public static String generateToken() {
        return UUID.randomUUID().toString();
    }

    // Băm SHA-256 ra chuỗi Hex 64 ký tự (Java 17+)
    public static String sha256(String rawValue) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawValue.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Không tìm thấy thuật toán SHA-256", e);
        }
    }
}