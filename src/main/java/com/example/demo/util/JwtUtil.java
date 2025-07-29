package com.example.demo.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @file JwtUtil.java
 * @brief JWT 工具類別，用於生成和驗證 JWT token
 * 
 * 提供 JWT token 的創建、解析和驗證功能，替代原本的 session 機制。
 * 使用 HS256 算法進行簽名，確保 token 的安全性和完整性。
 */
@Component
public class JwtUtil {
    
    // JWT 密鑰 (實際應用中應該從配置文件讀取)
    private final String secretKey = "MySecretKeyForJWTToken123456789012345678901234567890";
    
    // Token 有效期：24小時
    private static final long EXPIRATION_TIME = 24 * 60 * 60 * 1000;
    
    /**
     * @brief 生成 JWT token
     * @param userId 用戶ID
     * @param username 用戶名
     * @return 生成的 JWT token 字符串
     * 
     * 創建包含用戶基本資訊的 JWT token，設置過期時間為24小時。
     */
    public String generateToken(Long userId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SignatureAlgorithm.HS256, secretKey)
                .compact();
    }
    
    /**
     * @brief 從 token 中提取用戶ID
     * @param token JWT token
     * @return 用戶ID，如果 token 無效則返回 null
     */
    public Long extractUserId(String token) {
        try {
            Claims claims = extractAllClaims(token);
            Object userIdObj = claims.get("userId");
            if (userIdObj instanceof Integer) {
                return ((Integer) userIdObj).longValue();
            } else if (userIdObj instanceof Long) {
                return (Long) userIdObj;
            }
            return null;
        } catch (Exception e) {
            System.out.println("提取用戶ID失敗: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * @brief 從 token 中提取用戶名
     * @param token JWT token
     * @return 用戶名，如果 token 無效則返回 null
     */
    public String extractUsername(String token) {
        try {
            return extractAllClaims(token).getSubject();
        } catch (Exception e) {
            System.out.println("提取用戶名失敗: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * @brief 驗證 token 是否有效
     * @param token JWT token
     * @return true 如果 token 有效，false 如果無效或過期
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return !claims.getExpiration().before(new Date());
        } catch (Exception e) {
            System.out.println("Token 驗證失敗: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * @brief 從 token 中提取所有聲明
     * @param token JWT token
     * @return Claims 對象
     * @throws Exception 如果 token 解析失敗
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(secretKey)
                .parseClaimsJws(token)
                .getBody();
    }
}