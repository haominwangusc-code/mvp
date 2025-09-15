package com.example.platform.security;

import com.example.platform.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 */
@Component
public class JwtUtil {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);

    private final SecretKey secretKey;
    private final long accessTokenExpirationMs;
    private final long refreshTokenExpirationMs;

    public JwtUtil(@Value("${app.jwt.secret}") String secret,
                   @Value("${app.jwt.access-token-expiration-ms:900000}") long accessTokenExpirationMs,
                   @Value("${app.jwt.refresh-token-expiration-ms:604800000}") long refreshTokenExpirationMs) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes());
        this.accessTokenExpirationMs = accessTokenExpirationMs;
        this.refreshTokenExpirationMs = refreshTokenExpirationMs;
    }

    /**
     * 生成访问令牌
     */
    public String generateAccessToken(String userId, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("role", role);
        claims.put("type", "access");

        return createToken(claims, userId, accessTokenExpirationMs);
    }

    /**
     * 生成刷新令牌
     */
    public String generateRefreshToken(String userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("type", "refresh");

        return createToken(claims, userId, refreshTokenExpirationMs);
    }

    /**
     * 创建JWT令牌
     */
    private String createToken(Map<String, Object> claims, String subject, long expirationMs) {
        Instant now = Instant.now();
        Instant expiration = now.plus(expirationMs, ChronoUnit.MILLIS);

        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(secretKey)
                .compact();
    }

    /**
     * 从令牌中提取用户名（邮箱）
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * 从令牌中提取用户ID
     */
    public String extractUserId(String token) {
        return extractClaim(token, claims -> (String) claims.get("userId"));
    }
    
    /**
     * 从令牌中提取JTI
     */
    public String extractJti(String token) {
        return extractClaim(token, Claims::getId);
    }

    /**
     * 从令牌中提取用户角色
     */
    public String extractRole(String token) {
        return extractClaim(token, claims -> (String) claims.get("role"));
    }

    /**
     * 从令牌中提取令牌类型
     */
    public String extractTokenType(String token) {
        return extractClaim(token, claims -> (String) claims.get("type"));
    }

    /**
     * 从令牌中提取过期时间
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * 从令牌中提取指定声明
     */
    public <T> T extractClaim(String token, ClaimsResolver<T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.resolve(claims);
    }

    /**
     * 从令牌中提取所有声明
     */
    private Claims extractAllClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException e) {
            logger.error("Failed to parse JWT token: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * 检查令牌是否过期
     */
    public Boolean isTokenExpired(String token) {
        try {
            return extractExpiration(token).before(new Date());
        } catch (JwtException e) {
            return true;
        }
    }

    /**
     * 验证令牌
     */
    public Boolean validateToken(String token, String username) {
        try {
            final String extractedUsername = extractUsername(token);
            return (extractedUsername.equals(username) && !isTokenExpired(token));
        } catch (JwtException e) {
            logger.error("Token validation failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 验证访问令牌
     */
    public Boolean validateAccessToken(String token) {
        try {
            String tokenType = extractTokenType(token);
            return "access".equals(tokenType) && !isTokenExpired(token);
        } catch (JwtException e) {
            logger.error("Access token validation failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 验证刷新令牌
     */
    public Boolean validateRefreshToken(String token) {
        try {
            String tokenType = extractTokenType(token);
            return "refresh".equals(tokenType) && !isTokenExpired(token);
        } catch (JwtException e) {
            logger.error("Refresh token validation failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 获取令牌剩余有效时间（秒）
     */
    public long getTokenRemainingTime(String token) {
        try {
            Date expiration = extractExpiration(token);
            long remainingMs = expiration.getTime() - System.currentTimeMillis();
            return Math.max(0, remainingMs / 1000);
        } catch (JwtException e) {
            return 0;
        }
    }

    /**
     * 检查令牌是否即将过期（5分钟内）
     */
    public boolean isTokenExpiringSoon(String token) {
        try {
            long remainingTime = getTokenRemainingTime(token);
            return remainingTime > 0 && remainingTime < 300; // 5分钟
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 从令牌中提取用户信息
     */
    public UserPrincipal extractUserPrincipal(String token) {
        try {
            Long userId = Long.valueOf(extractUserId(token));
            String email = extractUsername(token);
            String role = extractRole(token);
            String displayName = extractClaim(token, claims -> (String) claims.get("displayName"));
            
            return new UserPrincipal(userId, email, role, displayName);
        } catch (JwtException e) {
            logger.error("Failed to extract user principal from token: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * 声明解析器接口
     */
    @FunctionalInterface
    public interface ClaimsResolver<T> {
        T resolve(Claims claims);
    }

    /**
     * 用户主体信息类
     */
    public static class UserPrincipal {
        private final Long userId;
        private final String email;
        private final String role;
        private final String displayName;

        public UserPrincipal(Long userId, String email, String role, String displayName) {
            this.userId = userId;
            this.email = email;
            this.role = role;
            this.displayName = displayName;
        }

        public Long getUserId() {
            return userId;
        }

        public String getEmail() {
            return email;
        }

        public String getRole() {
            return role;
        }

        public String getDisplayName() {
            return displayName;
        }

        @Override
        public String toString() {
            return "UserPrincipal{" +
                    "userId=" + userId +
                    ", email='" + email + '\'' +
                    ", role='" + role + '\'' +
                    ", displayName='" + displayName + '\'' +
                    '}';
        }
    }
}