package com.chrono.commons.base;

import java.time.LocalDateTime;

/**
 * Auditable interface for entities that need audit information
 */
public interface Auditable {
    
    /**
     * Get creation timestamp
     */
    LocalDateTime getCreatedAt();
    
    /**
     * Set creation timestamp
     */
    void setCreatedAt(LocalDateTime createdAt);
    
    /**
     * Get last modification timestamp
     */
    LocalDateTime getUpdatedAt();
    
    /**
     * Set last modification timestamp
     */
    void setUpdatedAt(LocalDateTime updatedAt);
    
    /**
     * Get created by user
     */
    String getCreatedBy();
    
    /**
     * Set created by user
     */
    void setCreatedBy(String createdBy);
    
    /**
     * Get updated by user
     */
    String getUpdatedBy();
    
    /**
     * Set updated by user
     */
    void setUpdatedBy(String updatedBy);
    
    /**
     * Get tenant ID
     */
    String getTenantId();
    
    /**
     * Set tenant ID
     */
    void setTenantId(String tenantId);
}
