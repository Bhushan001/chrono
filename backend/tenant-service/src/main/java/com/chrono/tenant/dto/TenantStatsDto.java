package com.chrono.tenant.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Tenant Statistics DTO
 * 
 * Contains statistical information about tenants in the system.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantStatsDto {

    private long totalTenants;
    private long activeTenants;
    private long inactiveTenants;
    private long suspendedTenants;
    private long pendingTenants;
    private long archivedTenants;
    private long totalUsers;
    private Double averageUsersPerTenant;
    private long tenantsWithUsers;
    private long tenantsWithoutUsers;

    /**
     * Calculate active tenant percentage
     */
    public Double getActiveTenantPercentage() {
        if (totalTenants == 0) return 0.0;
        return (double) activeTenants / totalTenants * 100;
    }

    /**
     * Calculate tenant utilization percentage (tenants with users)
     */
    public Double getTenantUtilizationPercentage() {
        if (totalTenants == 0) return 0.0;
        return (double) tenantsWithUsers / totalTenants * 100;
    }
}
