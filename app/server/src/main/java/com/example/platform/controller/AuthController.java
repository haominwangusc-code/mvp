package com.example.platform.controller;

import com.example.platform.entity.User;
import com.example.platform.security.JwtUtil;
import com.example.platform.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtUtil jwtUtil;

    @Value("${app.jwt.cookie-name:access_token}")
    private String cookieName;

    @Value("${app.jwt.refresh-cookie-name:refresh_token}")
    private String refreshCookieName;

    @Value("${app.jwt.cookie-domain:}")
    private String cookieDomain;

    @Value("${app.jwt.cookie-secure:false}")
    private boolean cookieSecure;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        try {
            String ipAddress = getClientIpAddress(httpRequest);
            String userAgent = httpRequest.getHeader("User-Agent");

            AuthService.LoginResult result = authService.login(
                request.getEmailOrPhone(),
                request.getPassword(),
                userAgent,
                ipAddress
            );

            // 设置Cookie
            setAuthCookies(httpResponse, result.getAccessToken(), result.getRefreshToken());

            // 返回响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "登录成功");
            response.put("user", createUserResponse(result.getUser()));
            response.put("accessToken", result.getAccessToken());

            return ResponseEntity.ok(response);

        } catch (AuthService.AuthenticationException e) {
            logger.warn("Login failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(createErrorResponse("登录失败", e.getMessage()));
        } catch (Exception e) {
            logger.error("Login error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("系统错误", "登录失败，请稍后重试"));
        }
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody SignupRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        try {
            String ipAddress = getClientIpAddress(httpRequest);
            String userAgent = httpRequest.getHeader("User-Agent");

            AuthService.RegisterResult result = authService.register(
                request.getEmail(),
                request.getPhoneNumber(),
                request.getPassword(),
                request.getDisplayName(),
                userAgent,
                ipAddress
            );

            // 设置Cookie
            setAuthCookies(httpResponse, result.getAccessToken(), result.getRefreshToken());

            // 返回响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "注册成功");
            response.put("user", createUserResponse(result.getUser()));
            response.put("accessToken", result.getAccessToken());

            return ResponseEntity.ok(response);

        } catch (AuthService.RegistrationException e) {
            logger.warn("Registration failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("注册失败", e.getMessage()));
        } catch (Exception e) {
            logger.error("Registration error for email: {}, phone: {}", request.getEmail(), request.getPhoneNumber(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("系统错误", "注册失败: " + e.getMessage()));
        }
    }

    /**
     * 刷新访问令牌
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        try {
            String refreshToken = extractRefreshTokenFromRequest(httpRequest);
            if (refreshToken == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("认证失败", "刷新令牌不存在"));
            }

            AuthService.RefreshResult result = authService.refreshAccessToken(refreshToken);

            // 更新访问令牌Cookie
            setAccessTokenCookie(httpResponse, result.getAccessToken());

            // 返回响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "令牌刷新成功");
            response.put("accessToken", result.getAccessToken());

            return ResponseEntity.ok(response);

        } catch (AuthService.AuthenticationException e) {
            logger.warn("Token refresh failed: {}", e.getMessage());
            clearAuthCookies(httpResponse);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(createErrorResponse("认证失败", e.getMessage()));
        } catch (Exception e) {
            logger.error("Token refresh error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("系统错误", "令牌刷新失败"));
        }
    }

    /**
     * 调试注册功能
     */
    @PostMapping("/debug-register")
    public ResponseEntity<?> debugRegister(@RequestBody SignupRequest request) {
        try {
            logger.info("Debug register request: email={}, phoneNumber={}, displayName={}", 
                request.getEmail(), request.getPhoneNumber(), request.getDisplayName());
            
            // 直接创建用户，不使用AuthService
            User user = new User();
            user.setEmail(request.getEmail());
            if (request.getPhoneNumber() != null && !request.getPhoneNumber().trim().isEmpty()) {
                user.setPhoneNumber(request.getPhoneNumber());
            }
            user.setPasswordHash("$2a$10$dummy.hash.for.testing");
            user.setDisplayName(request.getDisplayName());
            
            logger.info("Attempting to save user: {}", user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Debug registration test");
            response.put("user", createUserResponse(user));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Debug register error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("调试错误", e.getMessage()));
        }
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userId = authentication.getName();

            User user = authService.getCurrentUser(userId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("user", createUserResponse(user));

            return ResponseEntity.ok(response);

        } catch (AuthService.AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(createErrorResponse("认证失败", e.getMessage()));
        } catch (Exception e) {
            logger.error("Get current user error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("系统错误", "获取用户信息失败"));
        }
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        try {
            String accessToken = extractAccessTokenFromRequest(httpRequest);
            String refreshToken = extractRefreshTokenFromRequest(httpRequest);
            String ipAddress = getClientIpAddress(httpRequest);
            String userAgent = httpRequest.getHeader("User-Agent");

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userId = authentication != null ? authentication.getName() : null;

            authService.logout(accessToken, refreshToken, userId, userAgent, ipAddress);

            // 清除Cookie
            clearAuthCookies(httpResponse);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "登出成功");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Logout error", e);
            // 即使登出失败也要清除Cookie
            clearAuthCookies(httpResponse);
            return ResponseEntity.ok(createSuccessResponse("登出成功"));
        }
    }

    // 辅助方法

    private void setAuthCookies(HttpServletResponse response, String accessToken, String refreshToken) {
        setAccessTokenCookie(response, accessToken);
        setRefreshTokenCookie(response, refreshToken);
    }

    private void setAccessTokenCookie(HttpServletResponse response, String accessToken) {
        Cookie cookie = new Cookie(cookieName, accessToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(cookieSecure);
        cookie.setPath("/");
        cookie.setMaxAge(24 * 60 * 60); // 24小时
        if (!cookieDomain.isEmpty()) {
            cookie.setDomain(cookieDomain);
        }
        response.addCookie(cookie);
    }

    private void setRefreshTokenCookie(HttpServletResponse response, String refreshToken) {
        Cookie cookie = new Cookie(refreshCookieName, refreshToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(cookieSecure);
        cookie.setPath("/");
        cookie.setMaxAge(7 * 24 * 60 * 60); // 7天
        if (!cookieDomain.isEmpty()) {
            cookie.setDomain(cookieDomain);
        }
        response.addCookie(cookie);
    }

    private void clearAuthCookies(HttpServletResponse response) {
        Cookie accessCookie = new Cookie(cookieName, "");
        accessCookie.setHttpOnly(true);
        accessCookie.setSecure(cookieSecure);
        accessCookie.setPath("/");
        accessCookie.setMaxAge(0);
        if (!cookieDomain.isEmpty()) {
            accessCookie.setDomain(cookieDomain);
        }
        response.addCookie(accessCookie);

        Cookie refreshCookie = new Cookie(refreshCookieName, "");
        refreshCookie.setHttpOnly(true);
        refreshCookie.setSecure(cookieSecure);
        refreshCookie.setPath("/");
        refreshCookie.setMaxAge(0);
        if (!cookieDomain.isEmpty()) {
            refreshCookie.setDomain(cookieDomain);
        }
        response.addCookie(refreshCookie);
    }

    private String extractAccessTokenFromRequest(HttpServletRequest request) {
        // 优先从Cookie中获取
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if (cookieName.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        // 从Authorization头获取
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        return null;
    }

    private String extractRefreshTokenFromRequest(HttpServletRequest request) {
        // 优先从Cookie中获取
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if (refreshCookieName.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        // 从请求体获取（如果有的话）
        return request.getParameter("refreshToken");
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }

    private Map<String, Object> createUserResponse(User user) {
        Map<String, Object> userResponse = new HashMap<>();
        userResponse.put("id", user.getId());
        userResponse.put("email", user.getEmail());
        userResponse.put("phoneNumber", user.getPhoneNumber());
        userResponse.put("displayName", user.getDisplayName());
        userResponse.put("role", user.getRole().name());
        userResponse.put("kycStatus", user.getKycStatus().name());
        userResponse.put("createdAt", user.getCreatedAt());
        return userResponse;
    }

    private Map<String, Object> createErrorResponse(String error, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("error", error);
        response.put("message", message);
        return response;
    }

    private Map<String, Object> createSuccessResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        return response;
    }

    // 请求DTO类
    public static class LoginRequest {
        private String emailOrPhone;
        private String password;

        public String getEmailOrPhone() { return emailOrPhone; }
        public void setEmailOrPhone(String emailOrPhone) { this.emailOrPhone = emailOrPhone; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class SignupRequest {
        private String email;
        private String phoneNumber;
        private String password;
        private String displayName;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhoneNumber() { return phoneNumber; }
        public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getDisplayName() { return displayName; }
        public void setDisplayName(String displayName) { this.displayName = displayName; }
    }
}