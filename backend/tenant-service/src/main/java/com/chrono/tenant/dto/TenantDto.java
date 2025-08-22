package com.chrono.tenant.dto;

import com.chrono.tenant.enums.TenantStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Tenant Data Transfer Object
 * 
 * Used for returning tenant information in API responses.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantDto {

    private Long id;
    private String name;
    private String domain;
    private TenantStatus status;
    private String contactEmail;
    private String contactPhone;
    private String description;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String postalCode;
    private String country;
    private String timezone;
    private Integer maxUsers;
    private Integer currentUsers;
    private String configuration;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;

    /**
     * Helper method to check if tenant is active
     */
    public boolean isActive() {
        return TenantStatus.ACTIVE.equals(this.status);
    }

    /**
     * Helper method to check if tenant can add more users
     */
    public boolean canAddUsers() {
        return maxUsers == null || currentUsers == null || currentUsers < maxUsers;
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
