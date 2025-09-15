package com.example.platform.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.Objects;

/**
 * 一次性通行证实体类（预留用于支付宝/微信支付）
 */
@Entity
@Table(name = "one_off_passes")
@EntityListeners(AuditingEntityListener.class)
public class OneOffPass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @Column(name = "user_id", insertable = false, updatable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Provider provider;

    @Column(name = "product_code", nullable = false)
    private String productCode;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // 构造函数
    public OneOffPass() {}

    public OneOffPass(User user, Provider provider, String productCode, Instant expiresAt) {
        this.user = user;
        this.userId = user.getId();
        this.provider = provider;
        this.productCode = productCode;
        this.expiresAt = expiresAt;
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

    public Provider getProvider() {
        return provider;
    }

    public void setProvider(Provider provider) {
        this.provider = provider;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    // 业务方法
    public boolean isExpired() {
        return expiresAt.isBefore(Instant.now());
    }

    public boolean isValid() {
        return !isExpired();
    }

    public String getUserDisplayName() {
        return user != null ? user.getDisplayName() : null;
    }

    /**
     * 获取剩余有效时间（秒）
     */
    public long getRemainingSeconds() {
        if (isExpired()) {
            return 0;
        }
        return expiresAt.getEpochSecond() - Instant.now().getEpochSecond();
    }

    /**
     * 获取剩余有效时间（天）
     */
    public long getRemainingDays() {
        return getRemainingSeconds() / (24 * 60 * 60);
    }

    /**
     * 延长有效期
     */
    public void extend(long additionalSeconds) {
        this.expiresAt = this.expiresAt.plusSeconds(additionalSeconds);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OneOffPass that = (OneOffPass) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "OneOffPass{" +
                "id=" + id +
                ", userId=" + userId +
                ", provider=" + provider +
                ", productCode='" + productCode + '\'' +
                ", expiresAt=" + expiresAt +
                ", createdAt=" + createdAt +
                '}';
    }

    /**
     * 支付提供商枚举
     */
    public enum Provider {
        ALIPAY("alipay"),
        WECHAT("wechat");

        private final String value;

        Provider(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public static Provider fromValue(String value) {
            for (Provider provider : Provider.values()) {
                if (provider.value.equals(value)) {
                    return provider;
                }
            }
            throw new IllegalArgumentException("Unknown provider: " + value);
        }
    }
}