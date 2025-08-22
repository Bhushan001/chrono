package com.chrono.tenant.controller;

import com.chrono.commons.base.BaseController;
import com.chrono.commons.dto.ApiResponse;
import com.chrono.tenant.dto.*;
import com.chrono.tenant.enums.TenantStatus;
import com.chrono.tenant.service.TenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Tenant Controller
 * 
 * REST endpoints for tenant management operations.
 * Only accessible by PLATFORM_ADMIN users.
 */
@RestController
@RequestMapping("/api/v1/tenants")
@RequiredArgsConstructor
@Slf4j
public class TenantController extends BaseController {

    private final TenantService tenantService;

    /**
     * Create a new tenant
     */
    @PostMapping
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<TenantDto>> createTenant(@Valid @RequestBody CreateTenantRequest request) {
        log.info("Creating tenant with domain: {}", request.getDomain());
        
        TenantDto tenant = tenantService.createTenant(request);
        return created(tenant);
    }

    /**
     * Get all tenants with pagination
     */
    @GetMapping
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<Page<TenantSummaryDto>>> getAllTenants(
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        
        Page<TenantSummaryDto> tenants = tenantService.getAllTenants(pageable);
        return success(tenants, "Tenants retrieved successfully");
    }

    /**
     * Get tenant by ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<TenantDto>> getTenantById(@PathVariable Long id) {
        log.info("Getting tenant by ID: {}", id);
        
        TenantDto tenant = tenantService.getTenantById(id);
        return success(tenant, "Tenant retrieved successfully");
    }

    /**
     * Get tenant by domain
     */
    @GetMapping("/domain/{domain}")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<TenantDto>> getTenantByDomain(@PathVariable String domain) {
        log.info("Getting tenant by domain: {}", domain);
        
        TenantDto tenant = tenantService.getTenantByDomain(domain);
        return success(tenant, "Tenant retrieved successfully");
    }

    /**
     * Update tenant
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<TenantDto>> updateTenant(
            @PathVariable Long id, 
            @Valid @RequestBody UpdateTenantRequest request) {
        
        log.info("Updating tenant: {}", id);
        
        TenantDto tenant = tenantService.updateTenant(id, request);
        return success(tenant, "Tenant updated successfully");
    }

    /**
     * Delete tenant
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteTenant(@PathVariable Long id) {
        log.info("Deleting tenant: {}", id);
        
        tenantService.deleteTenant(id);
        return success(null, "Tenant deleted successfully");
    }

    /**
     * Get tenants by status
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<Page<TenantSummaryDto>>> getTenantsByStatus(
            @PathVariable TenantStatus status,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        
        Page<TenantSummaryDto> tenants = tenantService.getTenantsByStatus(status, pageable);
        return success(tenants, "Tenants retrieved successfully");
    }

    /**
     * Get active tenants
     */
    @GetMapping("/active")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<Page<TenantSummaryDto>>> getActiveTenants(
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        
        Page<TenantSummaryDto> tenants = tenantService.getActiveTenants(pageable);
        return success(tenants, "Active tenants retrieved successfully");
    }

    /**
     * Search tenants
     */
    @GetMapping("/search")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<Page<TenantSummaryDto>>> searchTenants(
            @RequestParam String searchTerm,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        
        Page<TenantSummaryDto> tenants = tenantService.searchTenants(searchTerm, pageable);
        return success(tenants, "Tenants search completed successfully");
    }

    /**
     * Activate tenant
     */
    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<TenantDto>> activateTenant(@PathVariable Long id) {
        log.info("Activating tenant: {}", id);
        
        TenantDto tenant = tenantService.activateTenant(id);
        return success(tenant, "Tenant activated successfully");
    }

    /**
     * Suspend tenant
     */
    @PutMapping("/{id}/suspend")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<TenantDto>> suspendTenant(@PathVariable Long id) {
        log.info("Suspending tenant: {}", id);
        
        TenantDto tenant = tenantService.suspendTenant(id);
        return success(tenant, "Tenant suspended successfully");
    }

    /**
     * Archive tenant
     */
    @PutMapping("/{id}/archive")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<TenantDto>> archiveTenant(@PathVariable Long id) {
        log.info("Archiving tenant: {}", id);
        
        TenantDto tenant = tenantService.archiveTenant(id);
        return success(tenant, "Tenant archived successfully");
    }

    /**
     * Check domain availability
     */
    @GetMapping("/check-domain")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<Boolean>> checkDomainAvailability(@RequestParam String domain) {
        boolean available = tenantService.isDomainAvailable(domain);
        return success(available, "Domain availability checked");
    }

    /**
     * Check tenant name availability
     */
    @GetMapping("/check-name")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<Boolean>> checkTenantNameAvailability(@RequestParam String name) {
        boolean available = tenantService.isTenantNameAvailable(name);
        return success(available, "Tenant name availability checked");
    }

    /**
     * Get tenants approaching user limit
     */
    @GetMapping("/approaching-limit")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<List<TenantSummaryDto>>> getTenantsApproachingUserLimit(
            @RequestParam(defaultValue = "80.0") Double percentage) {
        
        List<TenantSummaryDto> tenants = tenantService.getTenantsApproachingUserLimit(percentage);
        return success(tenants, "Tenants approaching user limit retrieved");
    }

    /**
     * Get tenant statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<TenantStatsDto>> getTenantStatistics() {
        TenantStatsDto stats = tenantService.getTenantStatistics();
        return success(stats, "Tenant statistics retrieved successfully");
    }

    /**
     * Validate tenant is active (internal endpoint for other services)
     */
    @GetMapping("/{tenantId}/validate")
    public ResponseEntity<ApiResponse<Void>> validateTenant(@PathVariable String tenantId) {
        tenantService.validateTenantActive(tenantId);
        return success(null, "Tenant is active");
    }

    /**
     * Get tenant configuration
     */
    @GetMapping("/{id}/configuration")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<String>> getTenantConfiguration(@PathVariable Long id) {
        String configuration = tenantService.getTenantConfiguration(id);
        return success(configuration, "Tenant configuration retrieved");
    }

    /**
     * Update tenant configuration
     */
    @PutMapping("/{id}/configuration")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<TenantDto>> updateTenantConfiguration(
            @PathVariable Long id, 
            @RequestBody String configuration) {
        
        TenantDto tenant = tenantService.updateTenantConfiguration(id, configuration);
        return success(tenant, "Tenant configuration updated successfully");
    }

    /**
     * Increment user count (internal endpoint for user service)
     */
    @PostMapping("/{tenantId}/users/increment")
    public ResponseEntity<ApiResponse<Void>> incrementUserCount(@PathVariable String tenantId) {
        tenantService.incrementUserCount(tenantId);
        return success(null, "User count incremented");
    }

    /**
     * Decrement user count (internal endpoint for user service)
     */
    @PostMapping("/{tenantId}/users/decrement")
    public ResponseEntity<ApiResponse<Void>> decrementUserCount(@PathVariable String tenantId) {
        tenantService.decrementUserCount(tenantId);
        return success(null, "User count decremented");
    }
}
