package com.example.platform.repository;

import com.example.platform.entity.Article;
import com.example.platform.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * 文章数据访问层
 */
@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    /**
     * 根据slug查找文章
     */
    Optional<Article> findBySlug(String slug);

    /**
     * 根据作者查找文章
     */
    Page<Article> findByAuthor(User author, Pageable pageable);

    /**
     * 根据作者ID查找文章
     */
    @Query("SELECT a FROM Article a WHERE a.author.id = :authorId")
    Page<Article> findByAuthorId(@Param("authorId") Long authorId, Pageable pageable);

    /**
     * 查找已发布的文章
     */
    @Query("SELECT a FROM Article a WHERE a.status = 'PUBLISHED' ORDER BY a.publishedAt DESC")
    Page<Article> findPublishedArticles(Pageable pageable);

    /**
     * 查找已发布的免费文章
     */
    @Query("SELECT a FROM Article a WHERE a.status = 'PUBLISHED' AND a.isPaid = false ORDER BY a.publishedAt DESC")
    Page<Article> findPublishedFreeArticles(Pageable pageable);

    /**
     * 查找已发布的付费文章
     */
    @Query("SELECT a FROM Article a WHERE a.status = 'PUBLISHED' AND a.isPaid = true ORDER BY a.publishedAt DESC")
    Page<Article> findPublishedPaidArticles(Pageable pageable);

    /**
     * 根据标题搜索文章
     */
    @Query("SELECT a FROM Article a WHERE a.status = 'PUBLISHED' AND a.title LIKE %:keyword% ORDER BY a.publishedAt DESC")
    Page<Article> searchByTitle(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 根据标签搜索文章
     */
    @Query(value = "SELECT * FROM articles a WHERE a.status = 'PUBLISHED' AND :tag = ANY(a.tags) ORDER BY a.published_at DESC", nativeQuery = true)
    Page<Article> findByTag(@Param("tag") String tag, Pageable pageable);

    /**
     * 根据关键词搜索文章（标题和内容）
     */
    @Query("SELECT a FROM Article a WHERE a.status = 'PUBLISHED' AND (a.title LIKE %:keyword% OR a.contentJson LIKE %:keyword%) ORDER BY a.publishedAt DESC")
    Page<Article> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 查找指定时间范围内发布的文章
     */
    @Query("SELECT a FROM Article a WHERE a.status = 'PUBLISHED' AND a.publishedAt BETWEEN :startDate AND :endDate ORDER BY a.publishedAt DESC")
    Page<Article> findPublishedBetween(
        @Param("startDate") Instant startDate,
        @Param("endDate") Instant endDate,
        Pageable pageable
    );

    /**
     * 查找作者的草稿文章
     */
    @Query("SELECT a FROM Article a WHERE a.author.id = :authorId AND a.status = 'DRAFT' ORDER BY a.updatedAt DESC")
    Page<Article> findDraftsByAuthor(@Param("authorId") Long authorId, Pageable pageable);

    /**
     * 查找作者的已发布文章
     */
    @Query("SELECT a FROM Article a WHERE a.author.id = :authorId AND a.status = 'PUBLISHED' ORDER BY a.publishedAt DESC")
    Page<Article> findPublishedByAuthor(@Param("authorId") Long authorId, Pageable pageable);

    /**
     * 统计作者的文章数量
     */
    @Query("SELECT COUNT(a) FROM Article a WHERE a.author.id = :authorId")
    Long countByAuthorId(@Param("authorId") Long authorId);

    /**
     * 统计作者的已发布文章数量
     */
    @Query("SELECT COUNT(a) FROM Article a WHERE a.author.id = :authorId AND a.status = 'PUBLISHED'")
    Long countPublishedByAuthorId(@Param("authorId") Long authorId);

    /**
     * 检查slug是否存在
     */
    boolean existsBySlug(String slug);

    /**
     * 检查作者是否有指定slug的文章
     */
    @Query("SELECT COUNT(a) > 0 FROM Article a WHERE a.author.id = :authorId AND a.slug = :slug")
    boolean existsByAuthorIdAndSlug(@Param("authorId") Long authorId, @Param("slug") String slug);

    /**
     * 获取最新的文章（用于首页展示）
     */
    @Query("SELECT a FROM Article a WHERE a.status = 'PUBLISHED' ORDER BY a.publishedAt DESC")
    List<Article> findLatestPublished(Pageable pageable);

    /**
     * 获取热门文章（按创建时间倒序，可以后续扩展为按阅读量等）
     */
    @Query("SELECT a FROM Article a WHERE a.status = 'PUBLISHED' ORDER BY a.createdAt DESC")
    List<Article> findTrendingArticles(Pageable pageable);

    /**
     * 根据状态查找文章
     */
    @Query("SELECT a FROM Article a WHERE a.status = :status ORDER BY a.updatedAt DESC")
    Page<Article> findByStatus(@Param("status") Article.Status status, Pageable pageable);

    /**
     * 删除指定时间之前的草稿文章（数据清理）
     */
    @Query("DELETE FROM Article a WHERE a.status = 'DRAFT' AND a.updatedAt < :cutoffDate")
    void deleteOldDrafts(@Param("cutoffDate") Instant cutoffDate);
}