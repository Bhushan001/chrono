package com.chrono.commons.base;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.NoRepositoryBean;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Base repository interface with common operations for all repositories
 */
@NoRepositoryBean
public interface BaseRepository<T extends BaseEntity, ID> extends JpaRepository<T, ID> {
    
    /**
     * Find by ID and tenant ID
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.id = ?1 AND e.tenantId = ?2 AND e.deleted = false")
    Optional<T> findByIdAndTenantId(ID id, String tenantId);
    
    /**
     * Find all by tenant ID
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.tenantId = ?1 AND e.deleted = false")
    List<T> findAllByTenantId(String tenantId);
    
    /**
     * Find all by tenant ID with pagination
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.tenantId = ?1 AND e.deleted = false")
    Page<T> findAllByTenantId(String tenantId, Pageable pageable);
    
    /**
     * Find all active entities (not deleted)
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.deleted = false")
    List<T> findAllActive();
    
    /**
     * Find all active entities with pagination
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.deleted = false")
    Page<T> findAllActive(Pageable pageable);
    
    /**
     * Find all deleted entities
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.deleted = true")
    List<T> findAllDeleted();
    
    /**
     * Find all deleted entities with pagination
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.deleted = true")
    Page<T> findAllDeleted(Pageable pageable);
    
    /**
     * Find by tenant ID and created date range
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.tenantId = ?1 AND e.createdAt BETWEEN ?2 AND ?3 AND e.deleted = false")
    List<T> findByTenantIdAndCreatedAtBetween(String tenantId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Find by tenant ID and updated date range
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.tenantId = ?1 AND e.updatedAt BETWEEN ?2 AND ?3 AND e.deleted = false")
    List<T> findByTenantIdAndUpdatedAtBetween(String tenantId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Find by created by user
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.createdBy = ?1 AND e.deleted = false")
    List<T> findByCreatedBy(String createdBy);
    
    /**
     * Find by updated by user
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.updatedBy = ?1 AND e.deleted = false")
    List<T> findByUpdatedBy(String updatedBy);
    
    /**
     * Count by tenant ID
     */
    @Query("SELECT COUNT(e) FROM #{#entityName} e WHERE e.tenantId = ?1 AND e.deleted = false")
    long countByTenantId(String tenantId);
    
    /**
     * Count active entities
     */
    @Query("SELECT COUNT(e) FROM #{#entityName} e WHERE e.deleted = false")
    long countActive();
    
    /**
     * Count deleted entities
     */
    @Query("SELECT COUNT(e) FROM #{#entityName} e WHERE e.deleted = true")
    long countDeleted();
    
    /**
     * Check if entity exists by ID and tenant ID
     */
    @Query("SELECT COUNT(e) > 0 FROM #{#entityName} e WHERE e.id = ?1 AND e.tenantId = ?2 AND e.deleted = false")
    boolean existsByIdAndTenantId(ID id, String tenantId);
    
    /**
     * Soft delete by ID and tenant ID
     */
    @Query("UPDATE #{#entityName} e SET e.deleted = true, e.deletedAt = ?3, e.deletedBy = ?4 WHERE e.id = ?1 AND e.tenantId = ?2")
    void softDeleteByIdAndTenantId(ID id, String tenantId, LocalDateTime deletedAt, String deletedBy);
    
    /**
     * Restore deleted entity by ID and tenant ID
     */
    @Query("UPDATE #{#entityName} e SET e.deleted = false, e.deletedAt = null, e.deletedBy = null WHERE e.id = ?1 AND e.tenantId = ?2")
    void restoreByIdAndTenantId(ID id, String tenantId);
    
    /**
     * Hard delete by tenant ID
     */
    @Query("DELETE FROM #{#entityName} e WHERE e.tenantId = ?1")
    void deleteByTenantId(String tenantId);
    
    /**
     * Hard delete all deleted entities
     */
    @Query("DELETE FROM #{#entityName} e WHERE e.deleted = true")
    void deleteAllDeleted();
    
    /**
     * Hard delete all deleted entities by tenant ID
     */
    @Query("DELETE FROM #{#entityName} e WHERE e.tenantId = ?1 AND e.deleted = true")
    void deleteAllDeletedByTenantId(String tenantId);
}
