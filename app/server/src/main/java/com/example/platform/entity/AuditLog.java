package com.example.platform.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.Objects;

/**
 * 审计日志实体类
 */
@Entity
@Table(name = "audit_logs")
@EntityListeners(AuditingEntityListener.class)
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;

    @Column(name = "user_id", insertable = false, updatable = false)
    private Long userId;

    @Column(nullable = false)
    private String action;

    @Column(name = "entity_type")
    private String entityType;

    @Column(name = "entity_id")
    private String entityId;

    @Column(columnDefinition = "TEXT")
    private String meta;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // 构造函数
    public AuditLog() {}

    public AuditLog(String action) {
        this.action = action;
    }

    public AuditLog(User user, String action) {
        this.user = user;
        this.userId = user != null ? user.getId() : null;
        this.action = action;
    }

    public AuditLog(User user, String action, String entityType, String entityId) {
        this.user = user;
        this.userId = user != null ? user.getId() : null;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
    }

    public AuditLog(User user, String action, String entityType, String entityId, String meta) {
        this.user = user;
        this.userId = user != null ? user.getId() : null;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.meta = meta;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
        this.userId = user != null ? user.getId() : null;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getMeta() {
        return meta;
    }

    public void setMeta(String meta) {
        this.meta = meta;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    // 业务方法
    public String getUserDisplayName() {
        return user != null ? user.getDisplayName() : "System";
    }

    public String getUserEmail() {
        return user != null ? user.getEmail() : null;
    }

    /**
     * 检查是否为系统操作
     */
    public boolean isSystemAction() {
        return user == null;
    }

    /**
     * 检查是否为用户操作
     */
    public boolean isUserAction() {
        return user != null;
    }

    /**
     * 获取实体信息摘要
     */
    public String getEntitySummary() {
        if (entityType == null) {
            return "N/A";
        }
        if (entityId == null) {
            return entityType;
        }
        return entityType + "#" + entityId;
    }

    /**
     * 静态工厂方法 - 创建用户登录日志
     */
    public static AuditLog userLogin(User user) {
        return new AuditLog(user, "USER_LOGIN", "User", user.getId().toString());
    }

    /**
     * 静态工厂方法 - 创建用户登出日志
     */
    public static AuditLog userLogout(User user) {
        return new AuditLog(user, "USER_LOGOUT", "User", user.getId().toString());
    }

    /**
     * 静态工厂方法 - 创建用户注册日志
     */
    public static AuditLog userRegistration(User user) {
        return new AuditLog(user, "USER_REGISTRATION", "User", user.getId().toString());
    }

    /**
     * 静态工厂方法 - 创建投票日志
     */
    public static AuditLog userVote(User user, Long pollId, Long optionId) {
        return new AuditLog(user, "USER_VOTE", "Poll", pollId.toString(), 
                           "{\"optionId\":" + optionId + "}");
    }

    /**
     * 静态工厂方法 - 创建内容访问日志
     */
    public static AuditLog contentAccess(User user, String entityType, String entityId) {
        return new AuditLog(user, "CONTENT_ACCESS", entityType, entityId);
    }

    /**
     * 静态工厂方法 - 创建系统操作日志
     */
    public static AuditLog systemAction(String action, String meta) {
        return new AuditLog(null, action, null, null, meta);
    }

    /**
     * 创建用户登录日志
     */
    public static AuditLog createUserLogin(User user, String ipAddress, String userAgent) {
        AuditLog log = new AuditLog();
        log.setUser(user);
        log.setUserId(user.getId());
        log.setAction("USER_LOGIN");
        log.setEntityType("User");
        log.setEntityId(user.getId().toString());
        log.setMeta(String.format("{\"ip_address\":\"%s\",\"user_agent\":\"%s\"}", ipAddress, userAgent));
        return log;
    }

    /**
     * 创建用户登录失败日志
     */
    public static AuditLog createUserLoginFailed(User user, String ipAddress, String userAgent) {
        AuditLog log = new AuditLog();
        log.setUser(user);
        log.setUserId(user.getId());
        log.setAction("USER_LOGIN_FAILED");
        log.setEntityType("User");
        log.setEntityId(user.getId().toString());
        log.setMeta(String.format("{\"ip_address\":\"%s\",\"user_agent\":\"%s\"}", ipAddress, userAgent));
        return log;
    }

    /**
     * 创建用户注册日志
     */
    public static AuditLog createUserRegistration(User user, String ipAddress, String userAgent) {
        AuditLog log = new AuditLog();
        log.setUser(user);
        log.setUserId(user.getId());
        log.setAction("USER_REGISTRATION");
        log.setEntityType("User");
        log.setEntityId(user.getId().toString());
        log.setMeta(String.format("{\"ip_address\":\"%s\",\"user_agent\":\"%s\"}", ipAddress, userAgent));
        return log;
    }

    /**
     * 创建用户登出日志
     */
    public static AuditLog createUserLogout(User user, String ipAddress, String userAgent) {
        AuditLog log = new AuditLog();
        log.setUser(user);
        log.setUserId(user.getId());
        log.setAction("USER_LOGOUT");
        log.setEntityType("User");
        log.setEntityId(user.getId().toString());
        log.setMeta(String.format("{\"ip_address\":\"%s\",\"user_agent\":\"%s\"}", ipAddress, userAgent));
        return log;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AuditLog auditLog = (AuditLog) o;
        return Objects.equals(id, auditLog.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "AuditLog{" +
                "id=" + id +
                ", userId=" + userId +
                ", action='" + action + '\'' +
                ", entityType='" + entityType + '\'' +
                ", entityId='" + entityId + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}