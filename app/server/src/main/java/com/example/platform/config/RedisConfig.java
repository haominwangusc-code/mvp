package com.example.platform.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis配置
 */
@Configuration
public class RedisConfig {

    @Value("${spring.data.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.data.redis.port:6379}")
    private int redisPort;

    @Value("${spring.data.redis.password:}")
    private String redisPassword;

    @Value("${spring.data.redis.database:0}")
    private int redisDatabase;

    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
        config.setHostName(redisHost);
        config.setPort(redisPort);
        config.setDatabase(redisDatabase);
        
        if (redisPassword != null && !redisPassword.trim().isEmpty()) {
            config.setPassword(redisPassword);
        }
        
        return new LettuceConnectionFactory(config);
    }

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        
        // 设置key序列化器
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        
        // 设置value序列化器
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
        
        template.afterPropertiesSet();
        return template;
    }

    // StringRedisTemplate由Spring Boot自动配置，无需手动定义

    /**
     * Redis键名常量
     */
    public static class RedisKeys {
        public static final String JWT_BLACKLIST_PREFIX = "jwt:blacklist:";
        public static final String REFRESH_TOKEN_PREFIX = "refresh:token:";
        public static final String OTP_CODE_PREFIX = "otp:code:";
        public static final String RATE_LIMIT_PREFIX = "rate:limit:";
        public static final String USER_SESSION_PREFIX = "user:session:";
        
        public static String jwtBlacklist(String jti) {
            return JWT_BLACKLIST_PREFIX + jti;
        }
        
        public static String refreshToken(String userId) {
            return REFRESH_TOKEN_PREFIX + userId;
        }
        
        public static String otpCode(String phoneNumber) {
            return OTP_CODE_PREFIX + phoneNumber;
        }
        
        public static String rateLimit(String identifier) {
            return RATE_LIMIT_PREFIX + identifier;
        }
        
        public static String userSession(String userId) {
            return USER_SESSION_PREFIX + userId;
        }
    }

    /**
     * Redis TTL常量（秒）
     */
    public static class RedisTTL {
        public static final long JWT_BLACKLIST = 24 * 60 * 60; // 24小时
        public static final long REFRESH_TOKEN = 7 * 24 * 60 * 60; // 7天
        public static final long OTP_CODE = 5 * 60; // 5分钟
        public static final long RATE_LIMIT = 60 * 60; // 1小时
        public static final long USER_SESSION = 30 * 24 * 60 * 60; // 30天
    }
}