package com.example.platform.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 投票实体类
 */
@Entity
@Table(name = "polls")
@EntityListeners(AuditingEntityListener.class)
public class Poll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 1, max = 200)
    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    @JsonIgnore
    private User createdBy;

    @Column(name = "created_by", insertable = false, updatable = false)
    private Long createdById;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    @OneToMany(mappedBy = "poll", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<PollOption> options = new ArrayList<>();

    @OneToMany(mappedBy = "poll", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Vote> votes = new ArrayList<>();

    // 构造函数
    public Poll() {}

    public Poll(String title, String description, User createdBy) {
        this.title = title;
        this.description = description;
        this.createdBy = createdBy;
        this.createdById = createdBy.getId();
    }

    public Poll(String title, String description, User createdBy, Boolean isActive) {
        this.title = title;
        this.description = description;
        this.createdBy = createdBy;
        this.createdById = createdBy.getId();
        this.isActive = isActive;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
        this.createdById = createdBy != null ? createdBy.getId() : null;
    }

    public Long getCreatedById() {
        return createdById;
    }

    public void setCreatedById(Long createdById) {
        this.createdById = createdById;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(Instant closedAt) {
        this.closedAt = closedAt;
    }

    public List<PollOption> getOptions() {
        return options;
    }

    public void setOptions(List<PollOption> options) {
        this.options = options;
    }

    public List<Vote> getVotes() {
        return votes;
    }

    public void setVotes(List<Vote> votes) {
        this.votes = votes;
    }

    // 业务方法
    public boolean isActive() {
        return isActive != null && isActive && (closedAt == null || closedAt.isAfter(Instant.now()));
    }

    public boolean isClosed() {
        return !isActive();
    }

    public String getCreatedByDisplayName() {
        return createdBy != null ? createdBy.getDisplayName() : null;
    }

    /**
     * 添加投票选项
     */
    public void addOption(PollOption option) {
        options.add(option);
        option.setPoll(this);
    }

    /**
     * 移除投票选项
     */
    public void removeOption(PollOption option) {
        options.remove(option);
        option.setPoll(null);
    }

    /**
     * 获取总投票数
     */
    public long getTotalVotes() {
        return votes.size();
    }

    /**
     * 检查用户是否已投票
     */
    public boolean hasUserVoted(User user) {
        if (user == null) {
            return false;
        }
        return votes.stream().anyMatch(vote -> vote.getUserId().equals(user.getId()));
    }

    /**
     * 获取用户的投票
     */
    public Vote getUserVote(User user) {
        if (user == null) {
            return null;
        }
        return votes.stream()
                .filter(vote -> vote.getUserId().equals(user.getId()))
                .findFirst()
                .orElse(null);
    }

    /**
     * 关闭投票
     */
    public void close() {
        this.isActive = false;
        this.closedAt = Instant.now();
    }

    /**
     * 重新开启投票
     */
    public void reopen() {
        this.isActive = true;
        this.closedAt = null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Poll poll = (Poll) o;
        return Objects.equals(id, poll.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Poll{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", createdById=" + createdById +
                ", isActive=" + isActive +
                ", createdAt=" + createdAt +
                ", closedAt=" + closedAt +
                '}';
    }
}