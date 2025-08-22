package com.chrono.tenant.service;

import com.chrono.tenant.dto.*;
import com.chrono.tenant.enums.TenantStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Tenant Service Interface
 * 
 * Defines business operations for tenant management.
 */
public interface TenantService {

    /**
     * Create a new tenant
     */
    TenantDto createTenant(CreateTenantRequest request);

    /**
     * Get tenant by ID
     */
    TenantDto getTenantById(Long id);

    /**
     * Get tenant by domain
     */
    TenantDto getTenantByDomain(String domain);

    /**
     * Update tenant
     */
    TenantDto updateTenant(Long id, UpdateTenantRequest request);

    /**
     * Delete tenant (soft delete)
     */
    void deleteTenant(Long id);

    /**
     * Get all tenants with pagination
     */
    Page<TenantSummaryDto> getAllTenants(Pageable pageable);

    /**
     * Get tenants by status
     */
    Page<TenantSummaryDto> getTenantsByStatus(TenantStatus status, Pageable pageable);

    /**
     * Get active tenants
     */
    Page<TenantSummaryDto> getActiveTenants(Pageable pageable);

    /**
     * Search tenants by name or domain
     */
    Page<TenantSummaryDto> searchTenants(String searchTerm, Pageable pageable);

    /**
     * Activate tenant
     */
    TenantDto activateTenant(Long id);

    /**
     * Suspend tenant
     */
    TenantDto suspendTenant(Long id);

    /**
     * Archive tenant
     */
    TenantDto archiveTenant(Long id);

    /**
     * Check if domain is available
     */
    boolean isDomainAvailable(String domain);

    /**
     * Check if tenant name is available
     */
    boolean isTenantNameAvailable(String name);

    /**
     * Increment user count for tenant
     */
    void incrementUserCount(String tenantId);

    /**
     * Decrement user count for tenant
     */
    void decrementUserCount(String tenantId);

    /**
     * Get tenants approaching user limit
     */
    List<TenantSummaryDto> getTenantsApproachingUserLimit(Double percentage);

    /**
     * Get tenant statistics
     */
    TenantStatsDto getTenantStatistics();

    /**
     * Validate tenant exists and is active
     */
    void validateTenantActive(String tenantId);

    /**
     * Get tenant configuration
     */
    String getTenantConfiguration(Long id);

    /**
     * Update tenant configuration
     */
    TenantDto updateTenantConfiguration(Long id, String configuration);
}
