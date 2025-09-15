package com.example.platform.service;

import com.example.platform.config.RedisConfig;
import com.example.platform.entity.AuditLog;
import com.example.platform.entity.User;
import com.example.platform.repository.AuditLogRepository;
import com.example.platform.repository.UserRepository;
import com.example.platform.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务
 */
@Service
@Transactional
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisTemplate<String, String> stringRedisTemplate;

    /**
     * 用户登录
     */
    public LoginResult login(String emailOrPhone, String password, String userAgent, String ipAddress) {
        try {
            // 查找用户
            Optional<User> userOpt = userRepository.findByEmailOrPhoneNumber(emailOrPhone);
            if (userOpt.isEmpty()) {
                logger.warn("Login attempt with non-existent user: {}", emailOrPhone);
                throw new AuthenticationException("用户名或密码错误");
            }

            User user = userOpt.get();

            // 验证密码
            if (!passwordEncoder.matches(password, user.getPasswordHash())) {
                logger.warn("Login attempt with wrong password for user: {}", user.getId());
                // 记录登录失败日志
                auditLogRepository.save(AuditLog.createUserLoginFailed(user, ipAddress, userAgent));
                throw new AuthenticationException("用户名或密码错误");
            }

            // 生成JWT令牌
            String accessToken = jwtUtil.generateAccessToken(user.getId().toString(), user.getRole().name());
            String refreshToken = jwtUtil.generateRefreshToken(user.getId().toString());

            // 存储刷新令牌到Redis
            String refreshKey = RedisConfig.RedisKeys.refreshToken(user.getId().toString());
            stringRedisTemplate.opsForValue().set(refreshKey, refreshToken, RedisConfig.RedisTTL.REFRESH_TOKEN, TimeUnit.SECONDS);

            // 更新用户最后登录时间
            user.setUpdatedAt(Instant.now());
            userRepository.save(user);

            // 记录登录成功日志
            auditLogRepository.save(AuditLog.createUserLogin(user, ipAddress, userAgent));

            logger.info("User {} logged in successfully", user.getId());

            return new LoginResult(accessToken, refreshToken, user);

        } catch (AuthenticationException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Login error for user: {}", emailOrPhone, e);
            throw new RuntimeException("登录失败，请稍后重试");
        }
    }

    /**
     * 用户注册
     */
    public RegisterResult register(String email, String phoneNumber, String password, String displayName, String userAgent, String ipAddress) {
        logger.info("Starting registration for email: {}, phone: {}", email, phoneNumber);
        try {
            // 检查邮箱是否已存在
            logger.debug("Checking if email exists: {}", email);
            if (userRepository.existsByEmail(email)) {
                logger.warn("Email already exists: {}", email);
                throw new RegistrationException("邮箱已被注册");
            }

            // 检查手机号是否已存在（仅当提供了手机号时）
            logger.debug("Checking if phone exists: {}", phoneNumber);
            if (phoneNumber != null && !phoneNumber.trim().isEmpty() && userRepository.existsByPhoneE164(phoneNumber)) {
                logger.warn("Phone already exists: {}", phoneNumber);
                throw new RegistrationException("手机号已被注册");
            }

            // 创建新用户
            User user = new User();
            user.setEmail(email);
            // 只有当phoneNumber不为null且不为空时才设置
            if (phoneNumber != null && !phoneNumber.trim().isEmpty()) {
                user.setPhoneNumber(phoneNumber);
            }
            user.setPasswordHash(passwordEncoder.encode(password));
            user.setDisplayName(displayName);
            // role和kycStatus已有默认值，不需要手动设置
            // createdAt和updatedAt由@CreatedDate和@LastModifiedDate自动管理

            user = userRepository.save(user);

            // 生成JWT令牌
            String accessToken = jwtUtil.generateAccessToken(user.getId().toString(), user.getRole().name());
            String refreshToken = jwtUtil.generateRefreshToken(user.getId().toString());

            // 存储刷新令牌到Redis
            String refreshKey = RedisConfig.RedisKeys.refreshToken(user.getId().toString());
            stringRedisTemplate.opsForValue().set(refreshKey, refreshToken, RedisConfig.RedisTTL.REFRESH_TOKEN, TimeUnit.SECONDS);

            // 记录注册日志
            auditLogRepository.save(AuditLog.createUserRegistration(user, ipAddress, userAgent));

            logger.info("User {} registered successfully", user.getId());

            return new RegisterResult(accessToken, refreshToken, user);

        } catch (RegistrationException e) {
            logger.error("Registration exception for email: {}, message: {}", email, e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected registration error for email: {}", email, e);
            logger.error("Exception type: {}", e.getClass().getName());
            logger.error("Exception message: {}", e.getMessage());
            if (e.getCause() != null) {
                logger.error("Root cause: {}", e.getCause().getMessage());
            }
            throw new RuntimeException("注册失败，请稍后重试");
        }
    }

    /**
     * 刷新访问令牌
     */
    public RefreshResult refreshAccessToken(String refreshToken) {
        try {
            // 验证刷新令牌
            if (!jwtUtil.validateRefreshToken(refreshToken)) {
                throw new AuthenticationException("无效的刷新令牌");
            }

            String userId = jwtUtil.extractUserId(refreshToken);
            String refreshKey = RedisConfig.RedisKeys.refreshToken(userId);

            // 检查Redis中的刷新令牌
            String storedRefreshToken = stringRedisTemplate.opsForValue().get(refreshKey);
            if (storedRefreshToken == null || !storedRefreshToken.equals(refreshToken)) {
                throw new AuthenticationException("刷新令牌已过期或无效");
            }

            // 获取用户信息
            Optional<User> userOpt = userRepository.findById(Long.valueOf(userId));
            if (userOpt.isEmpty()) {
                throw new AuthenticationException("用户不存在");
            }

            User user = userOpt.get();

            // 生成新的访问令牌
            String newAccessToken = jwtUtil.generateAccessToken(userId, user.getRole().name());

            logger.info("Access token refreshed for user: {}", userId);

            return new RefreshResult(newAccessToken);

        } catch (AuthenticationException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Token refresh error", e);
            throw new RuntimeException("令牌刷新失败");
        }
    }

    /**
     * 用户登出
     */
    public void logout(String accessToken, String refreshToken, String userId, String userAgent, String ipAddress) {
        try {
            // 将访问令牌加入黑名单
            if (accessToken != null) {
                String jti = jwtUtil.extractJti(accessToken);
                if (jti != null) {
                    String blacklistKey = RedisConfig.RedisKeys.jwtBlacklist(jti);
                    stringRedisTemplate.opsForValue().set(blacklistKey, "true", RedisConfig.RedisTTL.JWT_BLACKLIST, TimeUnit.SECONDS);
                }
            }

            // 删除刷新令牌
            if (refreshToken != null && userId != null) {
                String refreshKey = RedisConfig.RedisKeys.refreshToken(userId);
                stringRedisTemplate.delete(refreshKey);
            }

            // 记录登出日志
            if (userId != null) {
                Optional<User> userOpt = userRepository.findById(Long.valueOf(userId));
                if (userOpt.isPresent()) {
                    auditLogRepository.save(AuditLog.createUserLogout(userOpt.get(), ipAddress, userAgent));
                }
            }

            logger.info("User {} logged out successfully", userId);

        } catch (Exception e) {
            logger.error("Logout error for user: {}", userId, e);
            // 登出失败不抛异常，只记录日志
        }
    }

    /**
     * 检查JWT令牌是否在黑名单中
     */
    public boolean isTokenBlacklisted(String jti) {
        if (jti == null) {
            return false;
        }
        
        String blacklistKey = RedisConfig.RedisKeys.jwtBlacklist(jti);
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(blacklistKey));
    }

    /**
     * 获取用户信息
     */
    @Transactional(readOnly = true)
    public User getCurrentUser(String userId) {
        return userRepository.findById(Long.valueOf(userId))
                .orElseThrow(() -> new AuthenticationException("用户不存在"));
    }

    // 结果类
    public static class LoginResult {
        private final String accessToken;
        private final String refreshToken;
        private final User user;

        public LoginResult(String accessToken, String refreshToken, User user) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            this.user = user;
        }

        public String getAccessToken() { return accessToken; }
        public String getRefreshToken() { return refreshToken; }
        public User getUser() { return user; }
    }

    public static class RegisterResult {
        private final String accessToken;
        private final String refreshToken;
        private final User user;

        public RegisterResult(String accessToken, String refreshToken, User user) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            this.user = user;
        }

        public String getAccessToken() { return accessToken; }
        public String getRefreshToken() { return refreshToken; }
        public User getUser() { return user; }
    }

    public static class RefreshResult {
        private final String accessToken;

        public RefreshResult(String accessToken) {
            this.accessToken = accessToken;
        }

        public String getAccessToken() { return accessToken; }
    }

    // 异常类
    public static class AuthenticationException extends RuntimeException {
        public AuthenticationException(String message) {
            super(message);
        }
    }

    public static class RegistrationException extends RuntimeException {
        public RegistrationException(String message) {
            super(message);
        }
    }
}