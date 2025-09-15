package com.example.platform.repository;

import com.example.platform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户数据访问层
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 根据邮箱查找用户
     */
    Optional<User> findByEmail(String email);

    /**
     * 根据手机号查找用户
     */
    Optional<User> findByPhoneE164(String phoneE164);

    /**
     * 根据邮箱或手机号查找用户
     */
    @Query("SELECT u FROM User u WHERE u.email = :emailOrPhone OR u.phoneE164 = :emailOrPhone")
    Optional<User> findByEmailOrPhoneNumber(@Param("emailOrPhone") String emailOrPhone);

    /**
     * 检查邮箱是否存在
     */
    boolean existsByEmail(String email);

    /**
     * 检查手机号是否存在
     */
    boolean existsByPhoneE164(String phoneE164);

    /**
     * 根据显示名查找用户（用于搜索）
     */
    @Query("SELECT u FROM User u WHERE u.displayName LIKE %:displayName%")
    Optional<User> findByDisplayNameContaining(@Param("displayName") String displayName);

    /**
     * 根据角色查找用户
     */
    @Query("SELECT u FROM User u WHERE u.role = :role")
    java.util.List<User> findByRole(@Param("role") User.Role role);

    /**
     * 根据KYC状态查找用户
     */
    @Query("SELECT u FROM User u WHERE u.kycStatus = :kycStatus")
    java.util.List<User> findByKycStatus(@Param("kycStatus") User.KycStatus kycStatus);
}