package com.chrono.commons.enums;

/**
 * User roles for the Chrono application
 */
public enum UserRole {
    
    /**
     * Platform Administrator - Full system access
     */
    PLATFORM_ADMIN("PLATFORM_ADMIN", "Platform Administrator", "Full system access and administration"),
    
    /**
     * Tenant Administrator - Tenant-level administration
     */
    TENANT_ADMIN("TENANT_ADMIN", "Tenant Administrator", "Tenant-level administration and management"),
    
    /**
     * Tenant User - Regular user within a tenant
     */
    TENANT_USER("TENANT_USER", "Tenant User", "Regular user with tenant-specific access"),
    
    /**
     * Read Only User - Read-only access
     */
    READ_ONLY("READ_ONLY", "Read Only User", "Read-only access to tenant data"),
    
    /**
     * System User - Internal system operations
     */
    SYSTEM_USER("SYSTEM_USER", "System User", "Internal system operations and automation");
    
    private final String code;
    private final String displayName;
    private final String description;
    
    UserRole(String code, String displayName, String description) {
        this.code = code;
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * Get UserRole by code
     */
    public static UserRole fromCode(String code) {
        for (UserRole role : values()) {
            if (role.code.equals(code)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown user role code: " + code);
    }
    
    /**
     * Check if role has admin privileges
     */
    public boolean isAdmin() {
        return this == PLATFORM_ADMIN || this == TENANT_ADMIN;
    }
    
    /**
     * Check if role has platform-level access
     */
    public boolean isPlatformLevel() {
        return this == PLATFORM_ADMIN || this == SYSTEM_USER;
    }
    
    /**
     * Check if role has tenant-level access
     */
    public boolean isTenantLevel() {
        return this == TENANT_ADMIN || this == TENANT_USER || this == READ_ONLY;
    }
    
    /**
     * Check if role has write access
     */
    public boolean hasWriteAccess() {
        return this != READ_ONLY;
    }
    
    /**
     * Check if role has read access
     */
    public boolean hasReadAccess() {
        return true; // All roles have read access
    }
    
    @Override
    public String toString() {
        return code;
    }
}
