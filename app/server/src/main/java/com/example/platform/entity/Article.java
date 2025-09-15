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
 * 文章实体类
 */
@Entity
@Table(name = "articles")
@EntityListeners(AuditingEntityListener.class)
public class Article {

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

    @Column(name = "content_json", columnDefinition = "JSONB")
    private String contentJson;

    @Column(name = "cover_image_url")
    private String coverImageUrl;

    @Column(name = "is_paid", nullable = false)
    private Boolean isPaid = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    @JsonIgnore
    private User author;

    @Column(name = "author_id", insertable = false, updatable = false)
    private Long authorId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PUBLISHED;

    @Column(name = "published_at")
    private Instant publishedAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(columnDefinition = "text[]")
    private String[] tags;

    // 构造函数
    public Article() {}

    public Article(String title, String slug, String contentJson, User author) {
        this.title = title;
        this.slug = slug;
        this.contentJson = contentJson;
        this.author = author;
        this.authorId = author.getId();
    }

    public Article(String title, String slug, String contentJson, User author, Boolean isPaid) {
        this.title = title;
        this.slug = slug;
        this.contentJson = contentJson;
        this.author = author;
        this.authorId = author.getId();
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

    public String getContentJson() {
        return contentJson;
    }

    public void setContentJson(String contentJson) {
        this.contentJson = contentJson;
    }

    public String getCoverImageUrl() {
        return coverImageUrl;
    }

    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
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

    public String[] getTags() {
        return tags;
    }

    public void setTags(String[] tags) {
        this.tags = tags;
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
     * 获取摘要内容（用于付费文章预览）
     */
    public String getExcerpt() {
        if (contentJson == null || contentJson.length() <= 200) {
            return contentJson;
        }
        return contentJson.substring(0, 200) + "...";
    }

    /**
     * 检查用户是否可以访问完整内容
     */
    public boolean canUserAccessFullContent(User user) {
        if (!requiresPaidAccess()) {
            return true;
        }
        return user != null && (user.isPaidUser() || user.getId().equals(authorId));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Article article = (Article) o;
        return Objects.equals(id, article.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Article{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", slug='" + slug + '\'' +
                ", isPaid=" + isPaid +
                ", authorId=" + authorId +
                ", status=" + status +
                ", publishedAt=" + publishedAt +
                ", createdAt=" + createdAt +
                '}';
    }

    /**
     * 文章状态枚举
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