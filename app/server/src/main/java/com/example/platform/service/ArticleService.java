package com.example.platform.service;

import com.example.platform.entity.Article;
import com.example.platform.entity.User;
import com.example.platform.repository.ArticleRepository;
import com.example.platform.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 文章服务
 */
@Service
@Transactional
public class ArticleService {

    private static final Logger logger = LoggerFactory.getLogger(ArticleService.class);

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * 获取已发布的文章列表（分页）
     */
    @Transactional(readOnly = true)
    public Page<Article> getPublishedArticles(int page, int size, boolean paidOnly) {
        Pageable pageable = PageRequest.of(page, size);
        
        if (paidOnly) {
            return articleRepository.findPublishedPaidArticles(pageable);
        } else {
            return articleRepository.findPublishedArticles(pageable);
        }
    }

    /**
     * 获取免费文章列表
     */
    @Transactional(readOnly = true)
    public Page<Article> getFreeArticles(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return articleRepository.findPublishedFreeArticles(pageable);
    }

    /**
     * 根据ID获取文章详情
     */
    @Transactional(readOnly = true)
    public Optional<Article> getArticleById(Long id) {
        return articleRepository.findById(id);
    }

    /**
     * 根据slug获取文章详情
     */
    @Transactional(readOnly = true)
    public Optional<Article> getArticleBySlug(String slug) {
        return articleRepository.findBySlug(slug);
    }

    /**
     * 检查用户是否可以访问文章
     */
    @Transactional(readOnly = true)
    public boolean canUserAccessArticle(Article article, User user) {
        return article.canUserAccessFullContent(user);
    }

    /**
     * 搜索文章
     */
    @Transactional(readOnly = true)
    public Page<Article> searchArticles(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return articleRepository.findPublishedArticles(pageable);
        }
        
        return articleRepository.searchByKeyword(keyword.trim(), pageable);
    }

    /**
     * 根据标签获取文章
     */
    @Transactional(readOnly = true)
    public Page<Article> getArticlesByTag(String tag, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return articleRepository.findByTag(tag, pageable);
    }

    /**
     * 获取作者的文章
     */
    @Transactional(readOnly = true)
    public Page<Article> getArticlesByAuthor(Long authorId, int page, int size, boolean publishedOnly) {
        Pageable pageable = PageRequest.of(page, size);
        
        if (publishedOnly) {
            return articleRepository.findPublishedByAuthor(authorId, pageable);
        } else {
            return articleRepository.findByAuthorId(authorId, pageable);
        }
    }

    /**
     * 获取最新文章
     */
    @Transactional(readOnly = true)
    public List<Article> getLatestArticles(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return articleRepository.findLatestPublished(pageable);
    }

    /**
     * 获取热门文章
     */
    @Transactional(readOnly = true)
    public List<Article> getTrendingArticles(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return articleRepository.findTrendingArticles(pageable);
    }

    /**
     * 创建文章
     */
    public Article createArticle(CreateArticleRequest request, Long authorId) {
        try {
            // 获取作者
            User author = userRepository.findById(authorId)
                    .orElseThrow(() -> new ArticleException("作者不存在"));

            // 检查作者权限
            if (!author.isCreator() && !author.isAdmin()) {
                throw new ArticleException("没有创建文章的权限");
            }

            // 生成唯一的slug
            String slug = generateUniqueSlug(request.getTitle());

            // 创建文章
            Article article = new Article();
            article.setTitle(request.getTitle());
            article.setSlug(slug);
            article.setContentJson(request.getContentJson());
            article.setCoverImageUrl(request.getCoverImageUrl());
            article.setIsPaid(request.getIsPaid());
            article.setAuthor(author);
            article.setStatus(Article.Status.DRAFT);
            if (request.getTags() != null) {
                article.setTags(request.getTags().split(","));
            }
            article.setCreatedAt(Instant.now());
            article.setUpdatedAt(Instant.now());

            article = articleRepository.save(article);

            logger.info("Article created: {} by user {}", article.getId(), authorId);
            return article;

        } catch (ArticleException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error creating article", e);
            throw new RuntimeException("创建文章失败");
        }
    }

    /**
     * 更新文章
     */
    public Article updateArticle(Long articleId, UpdateArticleRequest request, Long userId) {
        try {
            Article article = articleRepository.findById(articleId)
                    .orElseThrow(() -> new ArticleException("文章不存在"));

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ArticleException("用户不存在"));

            // 检查权限
            if (!article.getAuthor().getId().equals(userId) && !user.isAdmin()) {
                throw new ArticleException("没有编辑此文章的权限");
            }

            // 更新字段
            if (request.getTitle() != null) {
                article.setTitle(request.getTitle());
                // 如果标题改变，重新生成slug
                if (!article.getTitle().equals(request.getTitle())) {
                    String newSlug = generateUniqueSlug(request.getTitle());
                    article.setSlug(newSlug);
                }
            }
            
            if (request.getContentJson() != null) {
                article.setContentJson(request.getContentJson());
            }
            
            if (request.getCoverImageUrl() != null) {
                article.setCoverImageUrl(request.getCoverImageUrl());
            }
            
            if (request.getIsPaid() != null) {
                article.setIsPaid(request.getIsPaid());
            }
            
            if (request.getTags() != null) {
                article.setTags(request.getTags().split(","));
            }

            article.setUpdatedAt(Instant.now());

            article = articleRepository.save(article);

            logger.info("Article updated: {} by user {}", articleId, userId);
            return article;

        } catch (ArticleException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error updating article: {}", articleId, e);
            throw new RuntimeException("更新文章失败");
        }
    }

    /**
     * 发布文章
     */
    public Article publishArticle(Long articleId, Long userId) {
        try {
            Article article = articleRepository.findById(articleId)
                    .orElseThrow(() -> new ArticleException("文章不存在"));

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ArticleException("用户不存在"));

            // 检查权限
            if (!article.getAuthor().getId().equals(userId) && !user.isAdmin()) {
                throw new ArticleException("没有发布此文章的权限");
            }

            // 检查文章状态
            if (article.getStatus() == Article.Status.PUBLISHED) {
                throw new ArticleException("文章已经发布");
            }

            article.setStatus(Article.Status.PUBLISHED);
            article.setPublishedAt(Instant.now());
            article.setUpdatedAt(Instant.now());

            article = articleRepository.save(article);

            logger.info("Article published: {} by user {}", articleId, userId);
            return article;

        } catch (ArticleException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error publishing article: {}", articleId, e);
            throw new RuntimeException("发布文章失败");
        }
    }

    /**
     * 取消发布文章
     */
    public Article unpublishArticle(Long articleId, Long userId) {
        try {
            Article article = articleRepository.findById(articleId)
                    .orElseThrow(() -> new ArticleException("文章不存在"));

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ArticleException("用户不存在"));

            // 检查权限
            if (!article.getAuthor().getId().equals(userId) && !user.isAdmin()) {
                throw new ArticleException("没有操作此文章的权限");
            }

            article.setStatus(Article.Status.DRAFT);
            article.setPublishedAt(null);
            article.setUpdatedAt(Instant.now());

            article = articleRepository.save(article);

            logger.info("Article unpublished: {} by user {}", articleId, userId);
            return article;

        } catch (ArticleException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error unpublishing article: {}", articleId, e);
            throw new RuntimeException("取消发布文章失败");
        }
    }

    /**
     * 删除文章
     */
    public void deleteArticle(Long articleId, Long userId) {
        try {
            Article article = articleRepository.findById(articleId)
                    .orElseThrow(() -> new ArticleException("文章不存在"));

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ArticleException("用户不存在"));

            // 检查权限
            if (!article.getAuthor().getId().equals(userId) && !user.isAdmin()) {
                throw new ArticleException("没有删除此文章的权限");
            }

            articleRepository.delete(article);

            logger.info("Article deleted: {} by user {}", articleId, userId);

        } catch (ArticleException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting article: {}", articleId, e);
            throw new RuntimeException("删除文章失败");
        }
    }

    // 辅助方法

    /**
     * 生成唯一的slug
     */
    private String generateUniqueSlug(String title) {
        String baseSlug = title.toLowerCase()
                .replaceAll("[^a-z0-9\u4e00-\u9fa5]+", "-")
                .replaceAll("^-+|-+$", "")
                .substring(0, Math.min(title.length(), 50));

        String slug = baseSlug;
        int counter = 1;

        while (articleRepository.existsBySlug(slug)) {
            slug = baseSlug + "-" + counter;
            counter++;
        }

        return slug;
    }

    // 请求DTO类
    public static class CreateArticleRequest {
        private String title;
        private String contentJson;
        private String coverImageUrl;
        private Boolean isPaid;
        private String tags;

        // Getters and Setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getContentJson() { return contentJson; }
        public void setContentJson(String contentJson) { this.contentJson = contentJson; }
        public String getCoverImageUrl() { return coverImageUrl; }
        public void setCoverImageUrl(String coverImageUrl) { this.coverImageUrl = coverImageUrl; }
        public Boolean getIsPaid() { return isPaid; }
        public void setIsPaid(Boolean isPaid) { this.isPaid = isPaid; }
        public String getTags() { return tags; }
        public void setTags(String tags) { this.tags = tags; }
    }

    public static class UpdateArticleRequest {
        private String title;
        private String contentJson;
        private String coverImageUrl;
        private Boolean isPaid;
        private String tags;

        // Getters and Setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getContentJson() { return contentJson; }
        public void setContentJson(String contentJson) { this.contentJson = contentJson; }
        public String getCoverImageUrl() { return coverImageUrl; }
        public void setCoverImageUrl(String coverImageUrl) { this.coverImageUrl = coverImageUrl; }
        public Boolean getIsPaid() { return isPaid; }
        public void setIsPaid(Boolean isPaid) { this.isPaid = isPaid; }
        public String getTags() { return tags; }
        public void setTags(String tags) { this.tags = tags; }
    }

    // 异常类
    public static class ArticleException extends RuntimeException {
        public ArticleException(String message) {
            super(message);
        }
    }
}