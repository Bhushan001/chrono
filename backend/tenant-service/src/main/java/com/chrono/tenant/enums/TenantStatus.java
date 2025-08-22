package com.chrono.tenant.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Tenant Status Enumeration
 * 
 * Defines the possible states of a tenant in the system.
 */
@Getter
@RequiredArgsConstructor
public enum TenantStatus {
    
    /**
     * Tenant is active and fully operational
     */
    ACTIVE("ACTIVE", "Active", "Tenant is fully operational"),
    
    /**
     * Tenant is inactive (not yet activated or deactivated)
     */
    INACTIVE("INACTIVE", "Inactive", "Tenant is not active"),
    
    /**
     * Tenant is suspended (temporarily disabled)
     */
    SUSPENDED("SUSPENDED", "Suspended", "Tenant is temporarily suspended"),
    
    /**
     * Tenant is pending activation (newly created)
     */
    PENDING("PENDING", "Pending", "Tenant is pending activation"),
    
    /**
     * Tenant is being set up (configuration in progress)
     */
    SETUP("SETUP", "Setup", "Tenant is being configured"),
    
    /**
     * Tenant is archived (disabled permanently but data retained)
     */
    ARCHIVED("ARCHIVED", "Archived", "Tenant is archived");

    private final String code;
    private final String displayName;
    private final String description;

    /**
     * Get status by code
     */
    public static TenantStatus fromCode(String code) {
        for (TenantStatus status : values()) {
            if (status.getCode().equalsIgnoreCase(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown tenant status code: " + code);
    }

    /**
     * Check if status allows tenant operations
     */
    public boolean isOperational() {
        return this == ACTIVE;
    }

    /**
     * Check if status allows user operations
     */
    public boolean allowsUserOperations() {
        return this == ACTIVE || this == SETUP;
    }

    /**
     * Check if status is a terminal state
     */
    public boolean isTerminal() {
        return this == ARCHIVED;
    }
}
