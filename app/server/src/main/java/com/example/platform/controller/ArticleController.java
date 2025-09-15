package com.example.platform.controller;

import com.example.platform.entity.Article;
import com.example.platform.entity.User;
import com.example.platform.service.ArticleService;
import com.example.platform.service.AuthService;
import com.example.platform.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 文章控制器
 */
@RestController
@RequestMapping("/api/articles")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"}, allowCredentials = "true")
public class ArticleController {

    private static final Logger logger = LoggerFactory.getLogger(ArticleController.class);

    @Autowired
    private ArticleService articleService;

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 获取文章列表（分页）
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "false") boolean paidOnly,
            @RequestParam(defaultValue = "false") boolean freeOnly) {
        
        try {
            Page<Article> articles;
            
            if (freeOnly) {
                articles = articleService.getFreeArticles(page, size);
            } else {
                articles = articleService.getPublishedArticles(page, size, paidOnly);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("articles", articles.getContent());
            response.put("currentPage", articles.getNumber());
            response.put("totalItems", articles.getTotalElements());
            response.put("totalPages", articles.getTotalPages());
            response.put("hasNext", articles.hasNext());
            response.put("hasPrevious", articles.hasPrevious());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error getting articles", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "获取文章列表失败"));
        }
    }

    /**
     * 根据ID获取文章详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getArticleById(
            @PathVariable Long id,
            HttpServletRequest request) {
        
        try {
            Optional<Article> articleOpt = articleService.getArticleById(id);
            
            if (articleOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "文章不存在"));
            }

            Article article = articleOpt.get();
            
            // 检查文章是否已发布（除非是作者或管理员）
            User currentUser = getCurrentUser(request);
            if (!article.isPublished() && 
                (currentUser == null || 
                 (!currentUser.getId().equals(article.getAuthorId()) && !currentUser.isAdmin()))) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "文章不存在"));
            }

            Map<String, Object> response = new HashMap<>();
            response.put("article", article);
            
            // 检查用户是否可以访问完整内容
            boolean canAccessFullContent = articleService.canUserAccessArticle(article, currentUser);
            response.put("canAccessFullContent", canAccessFullContent);
            
            // 如果不能访问完整内容，只返回摘要
            if (!canAccessFullContent && article.requiresPaidAccess()) {
                Map<String, Object> limitedArticle = new HashMap<>();
                limitedArticle.put("id", article.getId());
                limitedArticle.put("title", article.getTitle());
                limitedArticle.put("slug", article.getSlug());
                limitedArticle.put("contentJson", article.getExcerpt());
                limitedArticle.put("coverImageUrl", article.getCoverImageUrl());
                limitedArticle.put("isPaid", article.getIsPaid());
                limitedArticle.put("authorDisplayName", article.getAuthorDisplayName());
                limitedArticle.put("publishedAt", article.getPublishedAt());
                limitedArticle.put("tags", article.getTags());
                response.put("article", limitedArticle);
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error getting article: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "获取文章详情失败"));
        }
    }

    /**
     * 根据slug获取文章详情
     */
    @GetMapping("/slug/{slug}")
    public ResponseEntity<Map<String, Object>> getArticleBySlug(
            @PathVariable String slug,
            HttpServletRequest request) {
        
        try {
            Optional<Article> articleOpt = articleService.getArticleBySlug(slug);
            
            if (articleOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "文章不存在"));
            }

            Article article = articleOpt.get();
            
            // 检查文章是否已发布（除非是作者或管理员）
            User currentUser = getCurrentUser(request);
            if (!article.isPublished() && 
                (currentUser == null || 
                 (!currentUser.getId().equals(article.getAuthorId()) && !currentUser.isAdmin()))) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "文章不存在"));
            }

            Map<String, Object> response = new HashMap<>();
            response.put("article", article);
            
            // 检查用户是否可以访问完整内容
            boolean canAccessFullContent = articleService.canUserAccessArticle(article, currentUser);
            response.put("canAccessFullContent", canAccessFullContent);
            
            // 如果不能访问完整内容，只返回摘要
            if (!canAccessFullContent && article.requiresPaidAccess()) {
                Map<String, Object> limitedArticle = new HashMap<>();
                limitedArticle.put("id", article.getId());
                limitedArticle.put("title", article.getTitle());
                limitedArticle.put("slug", article.getSlug());
                limitedArticle.put("contentJson", article.getExcerpt());
                limitedArticle.put("coverImageUrl", article.getCoverImageUrl());
                limitedArticle.put("isPaid", article.getIsPaid());
                limitedArticle.put("authorDisplayName", article.getAuthorDisplayName());
                limitedArticle.put("publishedAt", article.getPublishedAt());
                limitedArticle.put("tags", article.getTags());
                response.put("article", limitedArticle);
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error getting article by slug: {}", slug, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "获取文章详情失败"));
        }
    }

    /**
     * 搜索文章
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchArticles(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        try {
            Page<Article> articles = articleService.searchArticles(keyword, page, size);

            Map<String, Object> response = new HashMap<>();
            response.put("articles", articles.getContent());
            response.put("currentPage", articles.getNumber());
            response.put("totalItems", articles.getTotalElements());
            response.put("totalPages", articles.getTotalPages());
            response.put("hasNext", articles.hasNext());
            response.put("hasPrevious", articles.hasPrevious());
            response.put("keyword", keyword);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error searching articles with keyword: {}", keyword, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "搜索文章失败"));
        }
    }

    /**
     * 根据标签获取文章
     */
    @GetMapping("/tag/{tag}")
    public ResponseEntity<Map<String, Object>> getArticlesByTag(
            @PathVariable String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        try {
            Page<Article> articles = articleService.getArticlesByTag(tag, page, size);

            Map<String, Object> response = new HashMap<>();
            response.put("articles", articles.getContent());
            response.put("currentPage", articles.getNumber());
            response.put("totalItems", articles.getTotalElements());
            response.put("totalPages", articles.getTotalPages());
            response.put("hasNext", articles.hasNext());
            response.put("hasPrevious", articles.hasPrevious());
            response.put("tag", tag);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error getting articles by tag: {}", tag, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "获取标签文章失败"));
        }
    }

    /**
     * 获取最新文章
     */
    @GetMapping("/latest")
    public ResponseEntity<Map<String, Object>> getLatestArticles(
            @RequestParam(defaultValue = "5") int limit) {
        
        try {
            List<Article> articles = articleService.getLatestArticles(limit);

            Map<String, Object> response = new HashMap<>();
            response.put("articles", articles);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error getting latest articles", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "获取最新文章失败"));
        }
    }

    /**
     * 获取热门文章
     */
    @GetMapping("/trending")
    public ResponseEntity<Map<String, Object>> getTrendingArticles(
            @RequestParam(defaultValue = "5") int limit) {
        
        try {
            List<Article> articles = articleService.getTrendingArticles(limit);

            Map<String, Object> response = new HashMap<>();
            response.put("articles", articles);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error getting trending articles", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "获取热门文章失败"));
        }
    }

    /**
     * 创建文章（需要认证）
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createArticle(
            @Valid @RequestBody ArticleService.CreateArticleRequest request,
            HttpServletRequest httpRequest) {
        
        try {
            User currentUser = getCurrentUser(httpRequest);
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "需要登录"));
            }

            Article article = articleService.createArticle(request, currentUser.getId());

            Map<String, Object> response = new HashMap<>();
            response.put("article", article);
            response.put("message", "文章创建成功");

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (ArticleService.ArticleException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Error creating article", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "创建文章失败"));
        }
    }

    /**
     * 更新文章（需要认证）
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateArticle(
            @PathVariable Long id,
            @Valid @RequestBody ArticleService.UpdateArticleRequest request,
            HttpServletRequest httpRequest) {
        
        try {
            User currentUser = getCurrentUser(httpRequest);
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "需要登录"));
            }

            Article article = articleService.updateArticle(id, request, currentUser.getId());

            Map<String, Object> response = new HashMap<>();
            response.put("article", article);
            response.put("message", "文章更新成功");

            return ResponseEntity.ok(response);

        } catch (ArticleService.ArticleException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Error updating article: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "更新文章失败"));
        }
    }

    /**
     * 发布文章（需要认证）
     */
    @PostMapping("/{id}/publish")
    public ResponseEntity<Map<String, Object>> publishArticle(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {
        
        try {
            User currentUser = getCurrentUser(httpRequest);
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "需要登录"));
            }

            Article article = articleService.publishArticle(id, currentUser.getId());

            Map<String, Object> response = new HashMap<>();
            response.put("article", article);
            response.put("message", "文章发布成功");

            return ResponseEntity.ok(response);

        } catch (ArticleService.ArticleException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Error publishing article: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "发布文章失败"));
        }
    }

    /**
     * 取消发布文章（需要认证）
     */
    @PostMapping("/{id}/unpublish")
    public ResponseEntity<Map<String, Object>> unpublishArticle(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {
        
        try {
            User currentUser = getCurrentUser(httpRequest);
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "需要登录"));
            }

            Article article = articleService.unpublishArticle(id, currentUser.getId());

            Map<String, Object> response = new HashMap<>();
            response.put("article", article);
            response.put("message", "文章已取消发布");

            return ResponseEntity.ok(response);

        } catch (ArticleService.ArticleException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Error unpublishing article: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "取消发布文章失败"));
        }
    }

    /**
     * 删除文章（需要认证）
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteArticle(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {
        
        try {
            User currentUser = getCurrentUser(httpRequest);
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "需要登录"));
            }

            articleService.deleteArticle(id, currentUser.getId());

            Map<String, Object> response = new HashMap<>();
            response.put("message", "文章删除成功");

            return ResponseEntity.ok(response);

        } catch (ArticleService.ArticleException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Error deleting article: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "删除文章失败"));
        }
    }

    /**
     * 获取作者的文章列表
     */
    @GetMapping("/author/{authorId}")
    public ResponseEntity<Map<String, Object>> getArticlesByAuthor(
            @PathVariable Long authorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "true") boolean publishedOnly,
            HttpServletRequest httpRequest) {
        
        try {
            User currentUser = getCurrentUser(httpRequest);
            
            // 如果不是作者本人或管理员，只能查看已发布的文章
            if (currentUser == null || 
                (!currentUser.getId().equals(authorId) && !currentUser.isAdmin())) {
                publishedOnly = true;
            }

            Page<Article> articles = articleService.getArticlesByAuthor(authorId, page, size, publishedOnly);

            Map<String, Object> response = new HashMap<>();
            response.put("articles", articles.getContent());
            response.put("currentPage", articles.getNumber());
            response.put("totalItems", articles.getTotalElements());
            response.put("totalPages", articles.getTotalPages());
            response.put("hasNext", articles.hasNext());
            response.put("hasPrevious", articles.hasPrevious());
            response.put("authorId", authorId);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error getting articles by author: {}", authorId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "获取作者文章失败"));
        }
    }

    // 辅助方法

    /**
     * 从请求中获取当前用户
     */
    private User getCurrentUser(HttpServletRequest request) {
        try {
            String token = extractJwtFromRequest(request);
            if (token == null) {
                return null;
            }

            String userId = jwtUtil.extractUserId(token);
            if (userId == null) {
                return null;
            }

            return authService.getCurrentUser(userId);
        } catch (Exception e) {
            logger.debug("Error getting current user", e);
            return null;
        }
    }

    /**
     * 从请求中提取JWT令牌
     */
    private String extractJwtFromRequest(HttpServletRequest request) {
        // 1. 尝试从Cookie中获取
        String jwtFromCookie = extractJwtFromCookie(request);
        if (jwtFromCookie != null && !jwtFromCookie.trim().isEmpty()) {
            return jwtFromCookie;
        }
        
        // 2. 尝试从Authorization头获取
        return extractJwtFromHeader(request);
    }

    /**
     * 从Cookie中提取JWT令牌
     */
    private String extractJwtFromCookie(HttpServletRequest request) {
        jakarta.servlet.http.Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (jakarta.servlet.http.Cookie cookie : cookies) {
                if ("accessToken".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    /**
     * 从Authorization头提取JWT令牌
     */
    private String extractJwtFromHeader(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}