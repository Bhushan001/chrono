package com.chrono.mapper.dto;

import com.chrono.commons.dto.AuditInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MappingConfigurationDto {

    private Long id;

    @NotBlank(message = "Name is required")
    private String name;

    private String description;

    @NotBlank(message = "Tenant ID is required")
    private String tenantId;

    private String sourceSchema;

    private String targetSchema;

    private String mappingRules;

    private String mappingVersion;

    @NotNull(message = "Active status is required")
    private Boolean isActive;

    private String createdBy;
    private String updatedBy;
    private AuditInfo auditInfo;
}
