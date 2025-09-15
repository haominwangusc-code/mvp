package com.example.platform.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.Objects;

/**
 * OTP验证码实体类（预留用于短信验证）
 */
@Entity
@Table(name = "otp_codes")
@EntityListeners(AuditingEntityListener.class)
public class OtpCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "phone_e164", nullable = false)
    private String phoneE164;

    @NotBlank
    @Column(name = "code_hash", nullable = false)
    private String codeHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Purpose purpose;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private Integer attempts = 0;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // 构造函数
    public OtpCode() {}

    public OtpCode(String phoneE164, String codeHash, Purpose purpose, Instant expiresAt) {
        this.phoneE164 = phoneE164;
        this.codeHash = codeHash;
        this.purpose = purpose;
        this.expiresAt = expiresAt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPhoneE164() {
        return phoneE164;
    }

    public void setPhoneE164(String phoneE164) {
        this.phoneE164 = phoneE164;
    }

    public String getCodeHash() {
        return codeHash;
    }

    public void setCodeHash(String codeHash) {
        this.codeHash = codeHash;
    }

    public Purpose getPurpose() {
        return purpose;
    }

    public void setPurpose(Purpose purpose) {
        this.purpose = purpose;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Integer getAttempts() {
        return attempts;
    }

    public void setAttempts(Integer attempts) {
        this.attempts = attempts;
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
        return !isExpired() && attempts < getMaxAttempts();
    }

    public boolean isExhausted() {
        return attempts >= getMaxAttempts();
    }

    /**
     * 获取最大尝试次数
     */
    public int getMaxAttempts() {
        return 3; // 默认最多3次尝试
    }

    /**
     * 获取剩余尝试次数
     */
    public int getRemainingAttempts() {
        return Math.max(0, getMaxAttempts() - attempts);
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
     * 增加尝试次数
     */
    public void incrementAttempts() {
        this.attempts++;
    }

    /**
     * 检查验证码是否可以使用
     */
    public boolean canBeUsed() {
        return isValid() && !isExpired() && !isExhausted();
    }

    /**
     * 获取格式化的手机号（隐藏中间部分）
     */
    public String getMaskedPhone() {
        if (phoneE164 == null || phoneE164.length() < 8) {
            return phoneE164;
        }
        String prefix = phoneE164.substring(0, 3);
        String suffix = phoneE164.substring(phoneE164.length() - 4);
        return prefix + "****" + suffix;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OtpCode otpCode = (OtpCode) o;
        return Objects.equals(id, otpCode.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "OtpCode{" +
                "id=" + id +
                ", phoneE164='" + getMaskedPhone() + '\'' +
                ", purpose=" + purpose +
                ", attempts=" + attempts +
                ", expiresAt=" + expiresAt +
                ", createdAt=" + createdAt +
                '}';
    }

    /**
     * OTP用途枚举
     */
    public enum Purpose {
        SIGNUP("signup"),
        LOGIN("login"),
        RESET("reset");

        private final String value;

        Purpose(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public static Purpose fromValue(String value) {
            for (Purpose purpose : Purpose.values()) {
                if (purpose.value.equals(value)) {
                    return purpose;
                }
            }
            throw new IllegalArgumentException("Unknown purpose: " + value);
        }
    }
}