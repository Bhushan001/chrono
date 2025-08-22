package com.chrono.mapper.controller;

import com.chrono.commons.base.BaseController;
import com.chrono.commons.dto.ApiResponse;
import com.chrono.mapper.dto.MappingConfigurationDto;
import com.chrono.mapper.service.MappingConfigurationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/v1/mapping-configurations")
@RequiredArgsConstructor
@Slf4j
public class MappingConfigurationController extends BaseController {

    private final MappingConfigurationService mappingConfigurationService;

    @PostMapping
    public ResponseEntity<ApiResponse<MappingConfigurationDto>> createMappingConfiguration(
            @Valid @RequestBody MappingConfigurationDto dto) {
        log.info("Creating mapping configuration: {}", dto.getName());
        
        MappingConfigurationDto created = mappingConfigurationService.createMappingConfiguration(dto);
        return created(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MappingConfigurationDto>> updateMappingConfiguration(
            @PathVariable Long id,
            @Valid @RequestBody MappingConfigurationDto dto) {
        log.info("Updating mapping configuration with id: {}", id);
        
        MappingConfigurationDto updated = mappingConfigurationService.updateMappingConfiguration(id, dto);
        return success(updated, "Mapping configuration updated successfully");
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MappingConfigurationDto>> getMappingConfiguration(
            @PathVariable Long id,
            @RequestParam String tenantId) {
        log.info("Getting mapping configuration with id: {} for tenant: {}", id, tenantId);
        
        MappingConfigurationDto dto = mappingConfigurationService.getMappingConfiguration(id, tenantId);
        return success(dto, "Mapping configuration retrieved successfully");
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MappingConfigurationDto>>> getAllMappingConfigurations(
            @RequestParam String tenantId) {
        log.info("Getting all mapping configurations for tenant: {}", tenantId);
        
        List<MappingConfigurationDto> configurations = mappingConfigurationService.getAllMappingConfigurations(tenantId);
        return success(configurations, "Mapping configurations retrieved successfully");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMappingConfiguration(
            @PathVariable Long id,
            @RequestParam String tenantId) {
        log.info("Deleting mapping configuration with id: {} for tenant: {}", id, tenantId);
        
        mappingConfigurationService.deleteMappingConfiguration(id, tenantId);
        return noContent();
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<ApiResponse<MappingConfigurationDto>> getMappingConfigurationByName(
            @PathVariable String name,
            @RequestParam String tenantId) {
        log.info("Getting mapping configuration with name: {} for tenant: {}", name, tenantId);
        
        MappingConfigurationDto dto = mappingConfigurationService.getMappingConfigurationByName(name, tenantId);
        return success(dto, "Mapping configuration retrieved successfully");
    }

    @GetMapping("/version/{version}")
    public ResponseEntity<ApiResponse<List<MappingConfigurationDto>>> getMappingConfigurationsByVersion(
            @PathVariable String version,
            @RequestParam String tenantId) {
        log.info("Getting mapping configurations with version: {} for tenant: {}", version, tenantId);
        
        List<MappingConfigurationDto> configurations = mappingConfigurationService.getMappingConfigurationsByVersion(version, tenantId);
        return success(configurations, "Mapping configurations retrieved successfully");
    }

    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<Boolean>> validateMappingConfiguration(
            @Valid @RequestBody MappingConfigurationDto dto) {
        log.info("Validating mapping configuration for tenant: {}", dto.getTenantId());
        
        boolean isValid = mappingConfigurationService.validateMappingConfiguration(dto);
        return success(isValid, "Mapping configuration validation completed");
    }
}
