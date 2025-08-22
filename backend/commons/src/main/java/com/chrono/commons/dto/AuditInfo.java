package com.chrono.commons.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Audit information DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuditInfo {
    
    /**
     * Creation timestamp
     */
    private LocalDateTime createdAt;
    
    /**
     * Last modification timestamp
     */
    private LocalDateTime updatedAt;
    
    /**
     * Created by user
     */
    private String createdBy;
    
    /**
     * Last modified by user
     */
    private String updatedBy;
    
    /**
     * Tenant ID
     */
    private String tenantId;
    
    /**
     * Entity version for optimistic locking
     */
    private Long version;
    
    /**
     * Whether entity is deleted
     */
    private Boolean deleted;
    
    /**
     * Deletion timestamp
     */
    private LocalDateTime deletedAt;
    
    /**
     * Deleted by user
     */
    private String deletedBy;
}
