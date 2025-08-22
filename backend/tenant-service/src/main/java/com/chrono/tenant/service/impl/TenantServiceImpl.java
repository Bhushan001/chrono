package com.chrono.tenant.service.impl;

import com.chrono.commons.exceptions.ResourceNotFoundException;
import com.chrono.commons.exceptions.ValidationException;
import com.chrono.tenant.dto.*;
import com.chrono.tenant.entity.Tenant;
import com.chrono.tenant.enums.TenantStatus;
import com.chrono.tenant.repository.TenantRepository;
import com.chrono.tenant.service.TenantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Tenant Service Implementation
 * 
 * Implements business logic for tenant management operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TenantServiceImpl implements TenantService {

    private final TenantRepository tenantRepository;

    @Override
    public TenantDto createTenant(CreateTenantRequest request) {
        log.info("Creating new tenant: {}", request.getName());

        // Validate domain uniqueness
        if (tenantRepository.existsByDomain(request.getDomain())) {
            throw new ValidationException("Domain already exists: " + request.getDomain());
        }

        // Validate name uniqueness
        if (tenantRepository.existsByNameIgnoreCase(request.getName())) {
            throw new ValidationException("Tenant name already exists: " + request.getName());
        }

        // Create tenant entity
        Tenant tenant = Tenant.builder()
                .name(request.getName())
                .domain(request.getDomain())
                .contactEmail(request.getContactEmail())
                .contactPhone(request.getContactPhone())
                .description(request.getDescription())
                .addressLine1(request.getAddressLine1())
                .addressLine2(request.getAddressLine2())
                .city(request.getCity())
                .state(request.getState())
                .postalCode(request.getPostalCode())
                .country(request.getCountry())
                .timezone(StringUtils.hasText(request.getTimezone()) ? request.getTimezone() : "UTC")
                .maxUsers(request.getMaxUsers())
                .currentUsers(0)
                .configuration(request.getConfiguration())
                .status(TenantStatus.PENDING)
                .tenantId(UUID.randomUUID().toString()) // Generate unique tenant ID
                .build();

        tenant.setCreatedBy("system"); // TODO: Get from security context
        tenant.setUpdatedBy("system");

        Tenant savedTenant = tenantRepository.save(tenant);
        log.info("Tenant created successfully: {} with ID: {}", savedTenant.getName(), savedTenant.getId());

        return convertToDto(savedTenant);
    }

    @Override
    @Transactional(readOnly = true)
    public TenantDto getTenantById(Long id) {
        Tenant tenant = findTenantById(id);
        return convertToDto(tenant);
    }

    @Override
    @Transactional(readOnly = true)
    public TenantDto getTenantByDomain(String domain) {
        Tenant tenant = tenantRepository.findByDomain(domain)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", "domain", domain));
        return convertToDto(tenant);
    }

    @Override
    public TenantDto updateTenant(Long id, UpdateTenantRequest request) {
        log.info("Updating tenant: {}", id);

        Tenant tenant = findTenantById(id);

        // Update fields if provided
        if (StringUtils.hasText(request.getName())) {
            // Check name uniqueness if different
            if (!tenant.getName().equalsIgnoreCase(request.getName()) &&
                tenantRepository.existsByNameIgnoreCase(request.getName())) {
                throw new ValidationException("Tenant name already exists: " + request.getName());
            }
            tenant.setName(request.getName());
        }

        if (request.getStatus() != null) {
            tenant.setStatus(request.getStatus());
        }

        if (request.getContactEmail() != null) {
            tenant.setContactEmail(request.getContactEmail());
        }

        if (request.getContactPhone() != null) {
            tenant.setContactPhone(request.getContactPhone());
        }

        if (request.getDescription() != null) {
            tenant.setDescription(request.getDescription());
        }

        if (request.getAddressLine1() != null) {
            tenant.setAddressLine1(request.getAddressLine1());
        }

        if (request.getAddressLine2() != null) {
            tenant.setAddressLine2(request.getAddressLine2());
        }

        if (request.getCity() != null) {
            tenant.setCity(request.getCity());
        }

        if (request.getState() != null) {
            tenant.setState(request.getState());
        }

        if (request.getPostalCode() != null) {
            tenant.setPostalCode(request.getPostalCode());
        }

        if (request.getCountry() != null) {
            tenant.setCountry(request.getCountry());
        }

        if (request.getTimezone() != null) {
            tenant.setTimezone(request.getTimezone());
        }

        if (request.getMaxUsers() != null) {
            // Validate that new max users is not less than current users
            if (tenant.getCurrentUsers() != null && request.getMaxUsers() < tenant.getCurrentUsers()) {
                throw new ValidationException("Maximum users cannot be less than current users");
            }
            tenant.setMaxUsers(request.getMaxUsers());
        }

        if (request.getConfiguration() != null) {
            tenant.setConfiguration(request.getConfiguration());
        }

        tenant.setUpdatedBy("system"); // TODO: Get from security context
        Tenant savedTenant = tenantRepository.save(tenant);

        log.info("Tenant updated successfully: {}", savedTenant.getId());
        return convertToDto(savedTenant);
    }

    @Override
    public void deleteTenant(Long id) {
        log.info("Deleting tenant: {}", id);

        Tenant tenant = findTenantById(id);
        
        // Check if tenant has users
        if (tenant.getCurrentUsers() != null && tenant.getCurrentUsers() > 0) {
            throw new ValidationException("Cannot delete tenant with active users");
        }

        tenant.setDeleted(true);
        tenant.setDeletedAt(LocalDateTime.now());
        tenant.setUpdatedBy("system"); // TODO: Get from security context

        tenantRepository.save(tenant);
        log.info("Tenant deleted successfully: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TenantSummaryDto> getAllTenants(Pageable pageable) {
        return tenantRepository.findAllActive(pageable)
                .map(this::convertToSummaryDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TenantSummaryDto> getTenantsByStatus(TenantStatus status, Pageable pageable) {
        return tenantRepository.findByStatus(status, pageable)
                .map(this::convertToSummaryDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TenantSummaryDto> getActiveTenants(Pageable pageable) {
        return tenantRepository.findActiveTenants(pageable)
                .map(this::convertToSummaryDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TenantSummaryDto> searchTenants(String searchTerm, Pageable pageable) {
        return tenantRepository.searchByNameOrDomain(searchTerm, pageable)
                .map(this::convertToSummaryDto);
    }

    @Override
    public TenantDto activateTenant(Long id) {
        log.info("Activating tenant: {}", id);
        return updateTenantStatus(id, TenantStatus.ACTIVE);
    }

    @Override
    public TenantDto suspendTenant(Long id) {
        log.info("Suspending tenant: {}", id);
        return updateTenantStatus(id, TenantStatus.SUSPENDED);
    }

    @Override
    public TenantDto archiveTenant(Long id) {
        log.info("Archiving tenant: {}", id);
        
        Tenant tenant = findTenantById(id);
        
        // Check if tenant has users
        if (tenant.getCurrentUsers() != null && tenant.getCurrentUsers() > 0) {
            throw new ValidationException("Cannot archive tenant with active users");
        }
        
        return updateTenantStatus(id, TenantStatus.ARCHIVED);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isDomainAvailable(String domain) {
        return !tenantRepository.existsByDomain(domain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isTenantNameAvailable(String name) {
        return !tenantRepository.existsByNameIgnoreCase(name);
    }

    @Override
    public void incrementUserCount(String tenantId) {
        log.debug("Incrementing user count for tenant: {}", tenantId);
        
        Tenant tenant = tenantRepository.findByDomain(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", "tenantId", tenantId));
        
        if (!tenant.canAddUsers()) {
            throw new ValidationException("Tenant has reached maximum user limit");
        }
        
        tenant.incrementUserCount();
        tenantRepository.save(tenant);
    }

    @Override
    public void decrementUserCount(String tenantId) {
        log.debug("Decrementing user count for tenant: {}", tenantId);
        
        Tenant tenant = tenantRepository.findByDomain(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", "tenantId", tenantId));
        
        tenant.decrementUserCount();
        tenantRepository.save(tenant);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TenantSummaryDto> getTenantsApproachingUserLimit(Double percentage) {
        return tenantRepository.findTenantsApproachingUserLimit(percentage)
                .stream()
                .map(this::convertToSummaryDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TenantStatsDto getTenantStatistics() {
        long totalTenants = tenantRepository.count();
        long activeTenants = tenantRepository.countByStatus(TenantStatus.ACTIVE);
        long inactiveTenants = tenantRepository.countByStatus(TenantStatus.INACTIVE);
        long suspendedTenants = tenantRepository.countByStatus(TenantStatus.SUSPENDED);
        long pendingTenants = tenantRepository.countByStatus(TenantStatus.PENDING);
        long archivedTenants = tenantRepository.countByStatus(TenantStatus.ARCHIVED);
        long totalUsers = tenantRepository.getTotalUserCount();
        Double averageUsersPerTenant = tenantRepository.getAverageUsersPerTenant();
        long tenantsWithUsers = tenantRepository.countTenantsWithUserCountGreaterThan(0);
        long tenantsWithoutUsers = totalTenants - tenantsWithUsers;

        return TenantStatsDto.builder()
                .totalTenants(totalTenants)
                .activeTenants(activeTenants)
                .inactiveTenants(inactiveTenants)
                .suspendedTenants(suspendedTenants)
                .pendingTenants(pendingTenants)
                .archivedTenants(archivedTenants)
                .totalUsers(totalUsers)
                .averageUsersPerTenant(averageUsersPerTenant != null ? averageUsersPerTenant : 0.0)
                .tenantsWithUsers(tenantsWithUsers)
                .tenantsWithoutUsers(tenantsWithoutUsers)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public void validateTenantActive(String tenantId) {
        Tenant tenant = tenantRepository.findByDomain(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", "tenantId", tenantId));
        
        if (!tenant.isActive()) {
            throw new ValidationException("Tenant is not active: " + tenantId);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public String getTenantConfiguration(Long id) {
        Tenant tenant = findTenantById(id);
        return tenant.getConfiguration();
    }

    @Override
    public TenantDto updateTenantConfiguration(Long id, String configuration) {
        log.info("Updating tenant configuration: {}", id);
        
        Tenant tenant = findTenantById(id);
        tenant.setConfiguration(configuration);
        tenant.setUpdatedBy("system"); // TODO: Get from security context
        
        Tenant savedTenant = tenantRepository.save(tenant);
        return convertToDto(savedTenant);
    }

    // Helper methods

    private Tenant findTenantById(Long id) {
        return tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", "id", id.toString()));
    }

    private TenantDto updateTenantStatus(Long id, TenantStatus status) {
        Tenant tenant = findTenantById(id);
        tenant.setStatus(status);
        tenant.setUpdatedBy("system"); // TODO: Get from security context
        
        Tenant savedTenant = tenantRepository.save(tenant);
        log.info("Tenant status updated to {}: {}", status, id);
        
        return convertToDto(savedTenant);
    }

    private TenantDto convertToDto(Tenant tenant) {
        return TenantDto.builder()
                .id(tenant.getId())
                .name(tenant.getName())
                .domain(tenant.getDomain())
                .status(tenant.getStatus())
                .contactEmail(tenant.getContactEmail())
                .contactPhone(tenant.getContactPhone())
                .description(tenant.getDescription())
                .addressLine1(tenant.getAddressLine1())
                .addressLine2(tenant.getAddressLine2())
                .city(tenant.getCity())
                .state(tenant.getState())
                .postalCode(tenant.getPostalCode())
                .country(tenant.getCountry())
                .timezone(tenant.getTimezone())
                .maxUsers(tenant.getMaxUsers())
                .currentUsers(tenant.getCurrentUsers())
                .configuration(tenant.getConfiguration())
                .createdAt(tenant.getCreatedAt())
                .updatedAt(tenant.getUpdatedAt())
                .createdBy(tenant.getCreatedBy())
                .updatedBy(tenant.getUpdatedBy())
                .build();
    }

    private TenantSummaryDto convertToSummaryDto(Tenant tenant) {
        return TenantSummaryDto.builder()
                .id(tenant.getId())
                .name(tenant.getName())
                .domain(tenant.getDomain())
                .status(tenant.getStatus())
                .contactEmail(tenant.getContactEmail())
                .country(tenant.getCountry())
                .currentUsers(tenant.getCurrentUsers())
                .maxUsers(tenant.getMaxUsers())
                .createdAt(tenant.getCreatedAt())
                .build();
    }
}
