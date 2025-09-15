package com.example.platform.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.Objects;

/**
 * 视频实体类
 */
@Entity
@Table(name = "videos")
@EntityListeners(AuditingEntityListener.class)
public class Video {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 1, max = 200)
    @Column(nullable = false)
    private String title;

    @NotBlank
    @Size(min = 1, max = 200)
    @Column(unique = true, nullable = false)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_paid", nullable = false)
    private Boolean isPaid = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    @JsonIgnore
    private User author;

    @Column(name = "author_id", insertable = false, updatable = false)
    private Long authorId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PUBLISHED;

    @Column(name = "vod_file_id")
    private String vodFileId;

    @Column(name = "duration_sec")
    private Integer durationSec;

    @Column(name = "thumbnail_url")
    private String thumbnailUrl;

    @Column(name = "published_at")
    private Instant publishedAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "view_count", nullable = false)
    private Long viewCount = 0L;

    // 构造函数
    public Video() {}

    public Video(String title, String slug, String description) {
        this.title = title;
        this.slug = slug;
        this.description = description;
    }

    public Video(String title, String slug, String description, User author) {
        this.title = title;
        this.slug = slug;
        this.description = description;
        this.author = author;
        this.authorId = author != null ? author.getId() : null;
    }

    public Video(String title, String slug, String description, User author, Boolean isPaid) {
        this.title = title;
        this.slug = slug;
        this.description = description;
        this.author = author;
        this.authorId = author != null ? author.getId() : null;
        this.isPaid = isPaid;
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

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsPaid() {
        return isPaid;
    }

    public void setIsPaid(Boolean isPaid) {
        this.isPaid = isPaid;
    }

    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) {
        this.author = author;
        this.authorId = author != null ? author.getId() : null;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getVodFileId() {
        return vodFileId;
    }

    public void setVodFileId(String vodFileId) {
        this.vodFileId = vodFileId;
    }

    public Integer getDurationSec() {
        return durationSec;
    }

    public void setDurationSec(Integer durationSec) {
        this.durationSec = durationSec;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(Instant publishedAt) {
        this.publishedAt = publishedAt;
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

    public Long getViewCount() {
        return viewCount;
    }

    public void setViewCount(Long viewCount) {
        this.viewCount = viewCount;
    }

    // 业务方法
    public boolean isPublished() {
        return status == Status.PUBLISHED;
    }

    public boolean isDraft() {
        return status == Status.DRAFT;
    }

    public boolean requiresPaidAccess() {
        return isPaid != null && isPaid;
    }

    public String getAuthorDisplayName() {
        return author != null ? author.getDisplayName() : null;
    }

    /**
     * 获取格式化的时长
     */
    public String getFormattedDuration() {
        if (durationSec == null || durationSec <= 0) {
            return "未知";
        }
        
        int hours = durationSec / 3600;
        int minutes = (durationSec % 3600) / 60;
        int seconds = durationSec % 60;
        
        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        } else {
            return String.format("%d:%02d", minutes, seconds);
        }
    }

    /**
     * 检查用户是否可以访问完整视频
     */
    public boolean canUserAccessFullContent(User user) {
        if (!requiresPaidAccess()) {
            return true;
        }
        return user != null && (user.isPaidUser() || user.getId().equals(authorId));
    }

    /**
     * 检查是否有有效的VOD文件
     */
    public boolean hasValidVodFile() {
        return vodFileId != null && !vodFileId.trim().isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Video video = (Video) o;
        return Objects.equals(id, video.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Video{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", slug='" + slug + '\'' +
                ", isPaid=" + isPaid +
                ", authorId=" + authorId +
                ", status=" + status +
                ", durationSec=" + durationSec +
                ", publishedAt=" + publishedAt +
                ", createdAt=" + createdAt +
                '}';
    }

    /**
     * 视频状态枚举
     */
    public enum Status {
        DRAFT("draft"),
        PUBLISHED("published");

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
            throw new IllegalArgumentException("Unknown status: " + value);
        }
    }
}