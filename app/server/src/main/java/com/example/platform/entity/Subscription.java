package com.example.platform.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.Objects;

/**
 * 订阅实体类（预留用于Stripe集成）
 */
@Entity
@Table(name = "subscriptions")
@EntityListeners(AuditingEntityListener.class)
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @Column(name = "user_id", insertable = false, updatable = false)
    private Long userId;

    @Column(name = "stripe_customer_id")
    private String stripeCustomerId;

    @Column(name = "stripe_subscription_id")
    private String stripeSubscriptionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.INACTIVE;

    @Column(name = "current_period_end")
    private Instant currentPeriodEnd;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // 构造函数
    public Subscription() {}

    public Subscription(User user, String stripeCustomerId) {
        this.user = user;
        this.userId = user.getId();
        this.stripeCustomerId = stripeCustomerId;
    }

    public Subscription(User user, String stripeCustomerId, String stripeSubscriptionId, Status status) {
        this.user = user;
        this.userId = user.getId();
        this.stripeCustomerId = stripeCustomerId;
        this.stripeSubscriptionId = stripeSubscriptionId;
        this.status = status;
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

    public String getStripeCustomerId() {
        return stripeCustomerId;
    }

    public void setStripeCustomerId(String stripeCustomerId) {
        this.stripeCustomerId = stripeCustomerId;
    }

    public String getStripeSubscriptionId() {
        return stripeSubscriptionId;
    }

    public void setStripeSubscriptionId(String stripeSubscriptionId) {
        this.stripeSubscriptionId = stripeSubscriptionId;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Instant getCurrentPeriodEnd() {
        return currentPeriodEnd;
    }

    public void setCurrentPeriodEnd(Instant currentPeriodEnd) {
        this.currentPeriodEnd = currentPeriodEnd;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    // 业务方法
    public boolean isActive() {
        return status == Status.ACTIVE && 
               (currentPeriodEnd == null || currentPeriodEnd.isAfter(Instant.now()));
    }

    public boolean isExpired() {
        return currentPeriodEnd != null && currentPeriodEnd.isBefore(Instant.now());
    }

    public boolean isPastDue() {
        return status == Status.PAST_DUE;
    }

    public boolean isCanceled() {
        return status == Status.CANCELED;
    }

    public String getUserDisplayName() {
        return user != null ? user.getDisplayName() : null;
    }

    /**
     * 激活订阅
     */
    public void activate(String subscriptionId, Instant periodEnd) {
        this.stripeSubscriptionId = subscriptionId;
        this.status = Status.ACTIVE;
        this.currentPeriodEnd = periodEnd;
    }

    /**
     * 取消订阅
     */
    public void cancel() {
        this.status = Status.CANCELED;
    }

    /**
     * 标记为逾期
     */
    public void markPastDue() {
        this.status = Status.PAST_DUE;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Subscription that = (Subscription) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Subscription{" +
                "id=" + id +
                ", userId=" + userId +
                ", stripeCustomerId='" + stripeCustomerId + '\'' +
                ", stripeSubscriptionId='" + stripeSubscriptionId + '\'' +
                ", status=" + status +
                ", currentPeriodEnd=" + currentPeriodEnd +
                ", createdAt=" + createdAt +
                '}';
    }

    /**
     * 订阅状态枚举
     */
    public enum Status {
        INACTIVE("inactive"),
        ACTIVE("active"),
        PAST_DUE("past_due"),
        CANCELED("canceled"),
        UNPAID("unpaid");

        private final String value;

        Status(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public static Status fromValue(String value) {
            for (Status status : Status.values()) {
                if (status.value.equals(value)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown subscription status: " + value);
        }
    }
}