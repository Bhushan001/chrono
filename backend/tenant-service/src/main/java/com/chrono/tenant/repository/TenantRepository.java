package com.chrono.tenant.repository;

import com.chrono.commons.base.BaseRepository;
import com.chrono.tenant.entity.Tenant;
import com.chrono.tenant.enums.TenantStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Tenant Repository
 * 
 * Data access layer for Tenant entity operations.
 * Note: Tenant repository doesn't extend tenant-aware queries since tenants
 * are the root entities and not scoped by tenant themselves.
 */
@Repository
public interface TenantRepository extends BaseRepository<Tenant, Long> {

    /**
     * Find tenant by domain (unique identifier)
     */
    Optional<Tenant> findByDomain(String domain);

    /**
     * Find tenant by name (case-insensitive)
     */
    @Query("SELECT t FROM Tenant t WHERE LOWER(t.name) = LOWER(:name) AND t.deleted = false")
    Optional<Tenant> findByNameIgnoreCase(@Param("name") String name);

    /**
     * Check if domain exists
     */
    boolean existsByDomain(String domain);

    /**
     * Check if tenant name exists (case-insensitive)
     */
    @Query("SELECT COUNT(t) > 0 FROM Tenant t WHERE LOWER(t.name) = LOWER(:name) AND t.deleted = false")
    boolean existsByNameIgnoreCase(@Param("name") String name);

    /**
     * Find tenants by status
     */
    @Query("SELECT t FROM Tenant t WHERE t.status = :status AND t.deleted = false")
    List<Tenant> findByStatus(@Param("status") TenantStatus status);

    /**
     * Find tenants by status with pagination
     */
    @Query("SELECT t FROM Tenant t WHERE t.status = :status AND t.deleted = false")
    Page<Tenant> findByStatus(@Param("status") TenantStatus status, Pageable pageable);

    /**
     * Find active tenants
     */
    @Query("SELECT t FROM Tenant t WHERE t.status = 'ACTIVE' AND t.deleted = false")
    List<Tenant> findActiveTenants();

    /**
     * Find active tenants with pagination
     */
    @Query("SELECT t FROM Tenant t WHERE t.status = 'ACTIVE' AND t.deleted = false")
    Page<Tenant> findActiveTenants(Pageable pageable);

    /**
     * Search tenants by name or domain (case-insensitive)
     */
    @Query("SELECT t FROM Tenant t WHERE " +
           "(LOWER(t.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.domain) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
           "t.deleted = false")
    Page<Tenant> searchByNameOrDomain(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Find tenants by contact email
     */
    @Query("SELECT t FROM Tenant t WHERE t.contactEmail = :email AND t.deleted = false")
    List<Tenant> findByContactEmail(@Param("email") String email);

    /**
     * Find tenants with user count greater than threshold
     */
    @Query("SELECT t FROM Tenant t WHERE t.currentUsers > :threshold AND t.deleted = false")
    List<Tenant> findTenantsWithUserCountGreaterThan(@Param("threshold") Integer threshold);

    /**
     * Find tenants approaching user limit
     */
    @Query("SELECT t FROM Tenant t WHERE " +
           "t.maxUsers IS NOT NULL AND " +
           "t.currentUsers IS NOT NULL AND " +
           "t.currentUsers >= (t.maxUsers * :percentage / 100) AND " +
           "t.deleted = false")
    List<Tenant> findTenantsApproachingUserLimit(@Param("percentage") Double percentage);

    /**
     * Find tenants by country
     */
    @Query("SELECT t FROM Tenant t WHERE LOWER(t.country) = LOWER(:country) AND t.deleted = false")
    List<Tenant> findByCountry(@Param("country") String country);

    /**
     * Find tenants by timezone
     */
    @Query("SELECT t FROM Tenant t WHERE t.timezone = :timezone AND t.deleted = false")
    List<Tenant> findByTimezone(@Param("timezone") String timezone);

    /**
     * Count tenants by status
     */
    @Query("SELECT COUNT(t) FROM Tenant t WHERE t.status = :status AND t.deleted = false")
    long countByStatus(@Param("status") TenantStatus status);

    /**
     * Count active tenants
     */
    @Query("SELECT COUNT(t) FROM Tenant t WHERE t.status = 'ACTIVE' AND t.deleted = false")
    long countActiveTenants();

    /**
     * Get total user count across all tenants
     */
    @Query("SELECT COALESCE(SUM(t.currentUsers), 0) FROM Tenant t WHERE t.deleted = false")
    long getTotalUserCount();

    /**
     * Get average users per tenant
     */
    @Query("SELECT COALESCE(AVG(t.currentUsers), 0) FROM Tenant t WHERE t.currentUsers > 0 AND t.deleted = false")
    Double getAverageUsersPerTenant();

    /**
     * Count tenants with user count greater than threshold
     */
    @Query("SELECT COUNT(t) FROM Tenant t WHERE t.currentUsers > :threshold AND t.deleted = false")
    long countTenantsWithUserCountGreaterThan(@Param("threshold") Integer threshold);

    /**
     * Override base repository methods to remove tenant filtering since Tenant is the root entity
     */
    @Override
    @Query("SELECT t FROM Tenant t WHERE t.deleted = false")
    List<Tenant> findAllActive();

    @Override
    @Query("SELECT t FROM Tenant t WHERE t.deleted = false")
    Page<Tenant> findAllActive(Pageable pageable);
}
