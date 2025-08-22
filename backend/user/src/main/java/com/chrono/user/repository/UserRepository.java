package com.chrono.user.repository;

import com.chrono.user.entity.User;
import com.chrono.commons.base.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * User Repository
 * 
 * Data access layer for User entity with tenant-aware queries.
 */
@Repository
public interface UserRepository extends BaseRepository<User, Long> {

    /**
     * Find user by username
     */
    Optional<User> findByUsername(String username);

    /**
     * Find user by email
     */
    Optional<User> findByEmail(String email);

    /**
     * Find user by username or email
     */
    @Query("SELECT u FROM User u WHERE (u.username = :usernameOrEmail OR u.email = :usernameOrEmail)")
    Optional<User> findByUsernameOrEmail(@Param("usernameOrEmail") String usernameOrEmail);

    /**
     * Check if username exists for tenant
     */
    boolean existsByUsernameAndTenantId(String username, String tenantId);

    /**
     * Check if email exists for tenant
     */
    boolean existsByEmailAndTenantId(String email, String tenantId);

    /**
     * Find user by username and tenant
     */
    Optional<User> findByUsernameAndTenantId(String username, String tenantId);

    /**
     * Find user by email and tenant
     */
    Optional<User> findByEmailAndTenantId(String email, String tenantId);

    /**
     * Find user by username or email and tenant
     */
    @Query("SELECT u FROM User u WHERE (u.username = :usernameOrEmail OR u.email = :usernameOrEmail) AND u.tenantId = :tenantId")
    Optional<User> findByUsernameOrEmailAndTenantId(@Param("usernameOrEmail") String usernameOrEmail, @Param("tenantId") String tenantId);

    /**
     * Find users by tenant ID with pagination
     */
    Page<User> findByTenantId(String tenantId, Pageable pageable);
}

