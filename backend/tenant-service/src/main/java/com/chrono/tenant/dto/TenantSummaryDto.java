package com.chrono.tenant.dto;

import com.chrono.tenant.enums.TenantStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Tenant Summary DTO
 * 
 * Lightweight version of tenant information for list views and summaries.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantSummaryDto {

    private Long id;
    private String name;
    private String domain;
    private TenantStatus status;
    private String contactEmail;
    private String country;
    private Integer currentUsers;
    private Integer maxUsers;
    private LocalDateTime createdAt;

    /**
     * Helper method to check if tenant is active
     */
    public boolean isActive() {
        return TenantStatus.ACTIVE.equals(this.status);
    }

    /**
     * Helper method to get user utilization percentage
     */
    public Double getUserUtilizationPercentage() {
        if (maxUsers == null || maxUsers == 0 || currentUsers == null) {
            return 0.0;
        }
        return (double) currentUsers / maxUsers * 100;
    }
}
