package com.chrono.tenant.entity;

import com.chrono.commons.base.BaseEntity;
import com.chrono.tenant.enums.TenantStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.Builder;

/**
 * Tenant Entity
 * 
 * Represents a client organization (tenant) in the Chrono system.
 * Each tenant is a separate financial institution with isolated data.
 */
@Entity
@Table(name = "tenants", schema = "tenant_service")
@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Tenant extends BaseEntity {

    /**
     * Tenant name (organization name)
     */
    @NotBlank(message = "Tenant name is required")
    @Size(min = 2, max = 255, message = "Tenant name must be between 2 and 255 characters")
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * Tenant domain (unique identifier, e.g., "bankofamerica.com")
     */
    @NotBlank(message = "Domain is required")
    @Size(min = 3, max = 255, message = "Domain must be between 3 and 255 characters")
    @Pattern(regexp = "^[a-zA-Z0-9][a-zA-Z0-9-\\.]*[a-zA-Z0-9]$", 
             message = "Domain must be a valid domain format")
    @Column(name = "domain", unique = true, nullable = false)
    private String domain;

    /**
     * Tenant status
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private TenantStatus status = TenantStatus.ACTIVE;

    /**
     * Primary contact email for the tenant
     */
    @Email(message = "Contact email must be valid")
    @Size(max = 255, message = "Contact email must not exceed 255 characters")
    @Column(name = "contact_email")
    private String contactEmail;

    /**
     * Primary contact phone for the tenant
     */
    @Size(max = 20, message = "Contact phone must not exceed 20 characters")
    @Column(name = "contact_phone")
    private String contactPhone;

    /**
     * Tenant description
     */
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    @Column(name = "description")
    private String description;

    /**
     * Tenant address line 1
     */
    @Size(max = 255, message = "Address line 1 must not exceed 255 characters")
    @Column(name = "address_line1")
    private String addressLine1;

    /**
     * Tenant address line 2
     */
    @Size(max = 255, message = "Address line 2 must not exceed 255 characters")
    @Column(name = "address_line2")
    private String addressLine2;

    /**
     * Tenant city
     */
    @Size(max = 100, message = "City must not exceed 100 characters")
    @Column(name = "city")
    private String city;

    /**
     * Tenant state/province
     */
    @Size(max = 100, message = "State must not exceed 100 characters")
    @Column(name = "state")
    private String state;

    /**
     * Tenant postal code
     */
    @Size(max = 20, message = "Postal code must not exceed 20 characters")
    @Column(name = "postal_code")
    private String postalCode;

    /**
     * Tenant country
     */
    @Size(max = 100, message = "Country must not exceed 100 characters")
    @Column(name = "country")
    private String country;

    /**
     * Tenant timezone (e.g., "America/New_York")
     */
    @Size(max = 50, message = "Timezone must not exceed 50 characters")
    @Column(name = "timezone")
    @Builder.Default
    private String timezone = "UTC";

    /**
     * Maximum number of users allowed for this tenant
     */
    @Column(name = "max_users")
    private Integer maxUsers;

    /**
     * Current number of active users for this tenant
     */
    @Column(name = "current_users")
    @Builder.Default
    private Integer currentUsers = 0;

    /**
     * Tenant configuration in JSON format
     */
    @Column(name = "configuration", columnDefinition = "TEXT")
    private String configuration;

    /**
     * Helper method to check if tenant is active
     */
    public boolean isActive() {
        return TenantStatus.ACTIVE.equals(this.status);
    }

    /**
     * Helper method to check if tenant is suspended
     */
    public boolean isSuspended() {
        return TenantStatus.SUSPENDED.equals(this.status);
    }

    /**
     * Helper method to check if tenant can add more users
     */
    public boolean canAddUsers() {
        return maxUsers == null || currentUsers == null || currentUsers < maxUsers;
    }

    /**
     * Helper method to increment user count
     */
    public void incrementUserCount() {
        this.currentUsers = (this.currentUsers == null ? 0 : this.currentUsers) + 1;
    }

    /**
     * Helper method to decrement user count
     */
    public void decrementUserCount() {
        this.currentUsers = Math.max(0, (this.currentUsers == null ? 0 : this.currentUsers) - 1);
    }
}
