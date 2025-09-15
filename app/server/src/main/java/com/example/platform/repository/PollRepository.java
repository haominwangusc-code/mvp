package com.example.platform.repository;

import com.example.platform.entity.Poll;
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
 * 投票数据访问层
 */
@Repository
public interface PollRepository extends JpaRepository<Poll, Long> {

    /**
     * 根据标题查找投票
     */
    Optional<Poll> findByTitle(String title);

    /**
     * 检查标题是否存在
     */
    boolean existsByTitle(String title);

    /**
     * 根据创建者ID查找投票
     */
    Page<Poll> findByCreatedById(Long createdById, Pageable pageable);

    /**
     * 根据活跃状态查找投票
     */
    @Query("SELECT p FROM Poll p WHERE p.isActive = :isActive ORDER BY p.createdAt DESC")
    Page<Poll> findByIsActive(@Param("isActive") Boolean isActive, Pageable pageable);

    /**
     * 查找活跃的投票
     */
    @Query("SELECT p FROM Poll p WHERE p.isActive = true ORDER BY p.createdAt DESC")
    Page<Poll> findActivePolls(Pageable pageable);

    /**
     * 查找作者的活跃投票
     */
    @Query("SELECT p FROM Poll p WHERE p.createdById = :authorId AND p.isActive = true ORDER BY p.createdAt DESC")
    Page<Poll> findActiveByAuthor(@Param("authorId") Long authorId, Pageable pageable);

    /**
     * 查找未关闭的投票
     */
    @Query("SELECT p FROM Poll p WHERE p.isActive = true AND (p.closedAt IS NULL OR p.closedAt > :now) ORDER BY p.createdAt DESC")
    Page<Poll> findOpenPolls(@Param("now") Instant now, Pageable pageable);

    /**
     * 查找已关闭的投票
     */
    @Query("SELECT p FROM Poll p WHERE p.isActive = true AND p.closedAt IS NOT NULL AND p.closedAt <= :now ORDER BY p.createdAt DESC")
    Page<Poll> findClosedPolls(@Param("now") Instant now, Pageable pageable);

    /**
     * 根据关键词搜索投票
     */
    @Query("SELECT p FROM Poll p WHERE p.isActive = true AND (" +
           "LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))" +
           ") ORDER BY p.createdAt DESC")
    Page<Poll> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    // Note: Tags functionality not implemented in Poll entity yet

    /**
     * 获取最新的活跃投票
     */
    @Query("SELECT p FROM Poll p WHERE p.isActive = true ORDER BY p.createdAt DESC")
    List<Poll> findLatestActive(Pageable pageable);

    /**
     * 获取热门投票（按总投票数排序）
     */
    @Query("SELECT p FROM Poll p WHERE p.isActive = true ORDER BY SIZE(p.votes) DESC, p.createdAt DESC")
    List<Poll> findTrendingPolls(Pageable pageable);

    /**
     * 获取推荐投票（排除指定投票）
     */
    @Query("SELECT p FROM Poll p WHERE p.isActive = true AND p.id != :excludePollId ORDER BY SIZE(p.votes) DESC, p.createdAt DESC")
    List<Poll> findRecommendedPolls(@Param("excludePollId") Long excludePollId, Pageable pageable);

    /**
     * 统计创建者的投票数量
     */
    @Query("SELECT COUNT(p) FROM Poll p WHERE p.createdById = :createdById")
    long countByCreatedById(@Param("createdById") Long createdById);

    /**
     * 统计活跃的投票数量
     */
    @Query("SELECT COUNT(p) FROM Poll p WHERE p.isActive = true")
    long countActivePolls();

    /**
     * 统计未关闭的投票数量
     */
    @Query("SELECT COUNT(p) FROM Poll p WHERE p.isActive = true AND (p.closedAt IS NULL OR p.closedAt > :now)")
    long countOpenPolls(@Param("now") Instant now);

    /**
     * 删除作者的旧非活跃投票（保留最新的几个）
     */
    @Query("DELETE FROM Poll p WHERE p.createdById = :authorId AND p.isActive = false AND p.id NOT IN (" +
           "SELECT p2.id FROM Poll p2 WHERE p2.createdById = :authorId AND p2.isActive = false ORDER BY p2.createdAt DESC LIMIT :keepCount" +
           ")")
    void deleteOldInactivePolls(@Param("authorId") Long authorId, @Param("keepCount") int keepCount);

    /**
     * 查找即将关闭的投票（用于通知）
     */
    @Query("SELECT p FROM Poll p WHERE p.isActive = true AND p.closedAt IS NOT NULL AND p.closedAt BETWEEN :start AND :end")
    List<Poll> findPollsClosingBetween(@Param("start") Instant start, @Param("end") Instant end);

    // Note: Total votes calculated dynamically from votes collection

    /**
     * 查找用户参与的投票
     */
    @Query("SELECT DISTINCT p FROM Poll p JOIN Vote v ON p.id = v.poll.id WHERE v.user.id = :userId ORDER BY v.createdAt DESC")
    Page<Poll> findPollsVotedByUser(@Param("userId") Long userId, Pageable pageable);

    /**
     * 检查用户是否已对投票进行投票
     */
    @Query("SELECT COUNT(v) > 0 FROM Vote v WHERE v.poll.id = :pollId AND v.user.id = :userId")
    boolean hasUserVoted(@Param("pollId") Long pollId, @Param("userId") Long userId);
}