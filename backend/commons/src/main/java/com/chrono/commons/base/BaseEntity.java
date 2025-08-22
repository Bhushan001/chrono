package com.chrono.commons.base;

import com.chrono.commons.base.Auditable;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Base entity class with common fields for all entities
 */
@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity implements Auditable {
    
    /**
     * Primary key
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;
    
    /**
     * Tenant ID for multi-tenancy
     */
    @Column(name = "tenant_id", nullable = false, updatable = false)
    private String tenantId;
    
    /**
     * Entity version for optimistic locking
     */
    @Version
    @Column(name = "version", nullable = false)
    private Long version;
    
    /**
     * Creation timestamp
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * Last modification timestamp
     */
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    /**
     * Created by user
     */
    @Column(name = "created_by", updatable = false)
    private String createdBy;
    
    /**
     * Last modified by user
     */
    @Column(name = "updated_by")
    private String updatedBy;
    
    /**
     * Soft delete flag
     */
    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;
    
    /**
     * Deletion timestamp
     */
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
    
    /**
     * Deleted by user
     */
    @Column(name = "deleted_by")
    private String deletedBy;
    
    /**
     * Check if entity is active (not deleted)
     */
    public boolean isActive() {
        return !deleted;
    }
    
    /**
     * Mark entity as deleted
     */
    public void markAsDeleted(String deletedBy) {
        this.deleted = true;
        this.deletedAt = LocalDateTime.now();
        this.deletedBy = deletedBy;
    }
    
    /**
     * Restore entity from deleted state
     */
    public void restore() {
        this.deleted = false;
        this.deletedAt = null;
        this.deletedBy = null;
    }
    
    /**
     * Pre-persist callback
     */
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = LocalDateTime.now();
        }
    }
    
    /**
     * Pre-update callback
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
