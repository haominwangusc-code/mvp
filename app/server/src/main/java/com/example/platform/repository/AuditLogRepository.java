package com.example.platform.repository;

import com.example.platform.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * 审计日志数据访问层
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    /**
     * 根据用户ID查找审计日志
     */
    @Query("SELECT a FROM AuditLog a WHERE a.userId = :userId ORDER BY a.createdAt DESC")
    List<AuditLog> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);

    /**
     * 根据操作类型查找审计日志
     */
    @Query("SELECT a FROM AuditLog a WHERE a.action = :action ORDER BY a.createdAt DESC")
    List<AuditLog> findByActionOrderByCreatedAtDesc(@Param("action") String action);

    /**
     * 根据时间范围查找审计日志
     */
    @Query("SELECT a FROM AuditLog a WHERE a.createdAt BETWEEN :startTime AND :endTime ORDER BY a.createdAt DESC")
    List<AuditLog> findByCreatedAtBetweenOrderByCreatedAtDesc(
        @Param("startTime") Instant startTime, 
        @Param("endTime") Instant endTime
    );

    /**
     * 根据用户ID和操作类型查找审计日志
     */
    @Query("SELECT a FROM AuditLog a WHERE a.userId = :userId AND a.action = :action ORDER BY a.createdAt DESC")
    List<AuditLog> findByUserIdAndActionOrderByCreatedAtDesc(
        @Param("userId") Long userId, 
        @Param("action") String action
    );

    /**
     * 根据实体类型和实体ID查找审计日志
     */
    @Query("SELECT a FROM AuditLog a WHERE a.entityType = :entityType AND a.entityId = :entityId ORDER BY a.createdAt DESC")
    List<AuditLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(
        @Param("entityType") String entityType, 
        @Param("entityId") String entityId
    );

    /**
     * 根据IP地址查找审计日志（用于安全分析）
     */
    @Query("SELECT a FROM AuditLog a WHERE a.meta LIKE CONCAT('%', :ipAddress, '%') ORDER BY a.createdAt DESC")
    List<AuditLog> findByIpAddressOrderByCreatedAtDesc(@Param("ipAddress") String ipAddress);

    /**
     * 统计用户的操作次数
     */
    @Query("SELECT COUNT(a) FROM AuditLog a WHERE a.userId = :userId AND a.action = :action")
    Long countByUserIdAndAction(@Param("userId") Long userId, @Param("action") String action);

    /**
     * 删除指定时间之前的审计日志（用于数据清理）
     */
    @Query("DELETE FROM AuditLog a WHERE a.createdAt < :cutoffTime")
    void deleteByCreatedAtBefore(@Param("cutoffTime") Instant cutoffTime);
}