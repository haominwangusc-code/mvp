package com.example.platform.repository;

import com.example.platform.entity.Video;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * 视频数据访问层
 */
@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {

    /**
     * 根据slug查找视频
     */
    Optional<Video> findBySlug(String slug);

    /**
     * 检查slug是否存在
     */
    boolean existsBySlug(String slug);

    /**
     * 根据作者ID查找视频
     */
    Page<Video> findByAuthorId(Long authorId, Pageable pageable);

    /**
     * 根据作者ID查找已发布的视频
     */
    @Query("SELECT v FROM Video v WHERE v.authorId = :authorId AND v.status = 'PUBLISHED' ORDER BY v.publishedAt DESC")
    Page<Video> findPublishedByAuthor(@Param("authorId") Long authorId, Pageable pageable);

    /**
     * 查找已发布的视频
     */
    @Query("SELECT v FROM Video v WHERE v.status = 'PUBLISHED' ORDER BY v.publishedAt DESC")
    Page<Video> findPublishedVideos(Pageable pageable);

    /**
     * 查找已发布的付费视频
     */
    @Query("SELECT v FROM Video v WHERE v.status = 'PUBLISHED' AND v.isPaid = true ORDER BY v.publishedAt DESC")
    Page<Video> findPublishedPaidVideos(Pageable pageable);

    /**
     * 查找已发布的免费视频
     */
    @Query("SELECT v FROM Video v WHERE v.status = 'PUBLISHED' AND v.isPaid = false ORDER BY v.publishedAt DESC")
    Page<Video> findPublishedFreeVideos(Pageable pageable);

    /**
     * 根据关键词搜索视频
     */
    @Query("SELECT v FROM Video v WHERE v.status = 'PUBLISHED' AND " +
           "(LOWER(v.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(v.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY v.publishedAt DESC")
    Page<Video> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 根据标签查找视频
     */
    @Query(value = "SELECT * FROM videos v WHERE v.status = 'PUBLISHED' AND :tag = ANY(v.tags) ORDER BY v.published_at DESC", nativeQuery = true)
    Page<Video> findByTag(@Param("tag") String tag, Pageable pageable);

    /**
     * 获取最新发布的视频
     */
    @Query("SELECT v FROM Video v WHERE v.status = 'PUBLISHED' ORDER BY v.publishedAt DESC")
    List<Video> findLatestPublished(Pageable pageable);

    /**
     * 获取热门视频（按观看次数排序）
     */
    @Query("SELECT v FROM Video v WHERE v.status = 'PUBLISHED' ORDER BY v.viewCount DESC, v.publishedAt DESC")
    List<Video> findTrendingVideos(Pageable pageable);

    /**
     * 根据状态查找视频
     */
    Page<Video> findByStatus(Video.Status status, Pageable pageable);

    /**
     * 统计作者的视频数量
     */
    @Query("SELECT COUNT(v) FROM Video v WHERE v.authorId = :authorId")
    long countByAuthorId(@Param("authorId") Long authorId);

    /**
     * 统计作者的已发布视频数量
     */
    @Query("SELECT COUNT(v) FROM Video v WHERE v.authorId = :authorId AND v.status = 'PUBLISHED'")
    long countPublishedByAuthorId(@Param("authorId") Long authorId);

    /**
     * 统计总视频数量
     */
    @Query("SELECT COUNT(v) FROM Video v WHERE v.status = 'PUBLISHED'")
    long countPublishedVideos();

    /**
     * 根据时间范围查找视频
     */
    @Query("SELECT v FROM Video v WHERE v.status = 'PUBLISHED' AND " +
           "v.publishedAt >= :startTime AND v.publishedAt <= :endTime " +
           "ORDER BY v.publishedAt DESC")
    Page<Video> findByPublishedAtBetween(@Param("startTime") Instant startTime, 
                                        @Param("endTime") Instant endTime, 
                                        Pageable pageable);

    /**
     * 删除指定时间之前的草稿视频
     */
    @Query("DELETE FROM Video v WHERE v.status = 'DRAFT' AND v.createdAt < :cutoffTime")
    void deleteOldDrafts(@Param("cutoffTime") Instant cutoffTime);

    /**
     * 根据VOD文件ID查找视频
     */
    Page<Video> findByVodFileId(String vodFileId, Pageable pageable);

    /**
     * 根据时长范围查找视频
     */
    @Query("SELECT v FROM Video v WHERE v.status = 'PUBLISHED' AND " +
           "v.durationSec >= :minDuration AND v.durationSec <= :maxDuration " +
           "ORDER BY v.publishedAt DESC")
    Page<Video> findByDurationBetween(@Param("minDuration") Integer minDuration, 
                                     @Param("maxDuration") Integer maxDuration, 
                                     Pageable pageable);

    /**
     * 获取推荐视频（基于观看次数和发布时间）
     */
    @Query("SELECT v FROM Video v WHERE v.status = 'PUBLISHED' AND v.id != :excludeId " +
           "ORDER BY v.viewCount DESC, v.publishedAt DESC")
    List<Video> findRecommendedVideos(@Param("excludeId") Long excludeId, Pageable pageable);

    /**
     * 增加视频观看次数
     */
    @Modifying
    @Query("UPDATE Video v SET v.viewCount = v.viewCount + 1 WHERE v.id = :videoId")
    void incrementViewCount(@Param("videoId") Long videoId);
}