package com.chrono.mapper.service.impl;

import com.chrono.commons.exceptions.ChronoException;
import com.chrono.mapper.dto.MappingConfigurationDto;
import com.chrono.mapper.entity.MappingConfiguration;
import com.chrono.mapper.repository.MappingConfigurationRepository;
import com.chrono.mapper.service.MappingConfigurationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MappingConfigurationServiceImpl implements MappingConfigurationService {

    private final MappingConfigurationRepository mappingConfigurationRepository;

    @Override
    public MappingConfigurationDto createMappingConfiguration(MappingConfigurationDto dto) {
        log.info("Creating mapping configuration for tenant: {}", dto.getTenantId());

        if (mappingConfigurationRepository.existsByNameAndTenantIdAndIsActiveTrue(dto.getName(), dto.getTenantId())) {
            throw new ChronoException("MAPPING_CONFIG_EXISTS", "Mapping configuration with name " + dto.getName() + " already exists");
        }

        MappingConfiguration entity = MappingConfiguration.builder()
            .name(dto.getName())
            .description(dto.getDescription())
            .tenantId(dto.getTenantId())
            .sourceSchema(dto.getSourceSchema())
            .targetSchema(dto.getTargetSchema())
            .mappingRules(dto.getMappingRules())
            .mappingVersion(dto.getMappingVersion())
            .isActive(dto.getIsActive())
            .createdBy(dto.getCreatedBy())
            .updatedBy(dto.getUpdatedBy())
            .build();

        MappingConfiguration savedEntity = mappingConfigurationRepository.save(entity);
        return convertToDto(savedEntity);
    }

    @Override
    public MappingConfigurationDto updateMappingConfiguration(Long id, MappingConfigurationDto dto) {
        log.info("Updating mapping configuration with id: {} for tenant: {}", id, dto.getTenantId());

        MappingConfiguration existingEntity = mappingConfigurationRepository
            .findByIdAndTenantIdAndIsActiveTrue(id, dto.getTenantId())
            .orElseThrow(() -> new ChronoException("MAPPING_CONFIG_NOT_FOUND", "Mapping configuration not found with id: " + id));

        existingEntity.setName(dto.getName());
        existingEntity.setDescription(dto.getDescription());
        existingEntity.setSourceSchema(dto.getSourceSchema());
        existingEntity.setTargetSchema(dto.getTargetSchema());
        existingEntity.setMappingRules(dto.getMappingRules());
        existingEntity.setMappingVersion(dto.getMappingVersion());
        existingEntity.setIsActive(dto.getIsActive());
        existingEntity.setUpdatedBy(dto.getUpdatedBy());

        MappingConfiguration updatedEntity = mappingConfigurationRepository.save(existingEntity);
        return convertToDto(updatedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public MappingConfigurationDto getMappingConfiguration(Long id, String tenantId) {
        log.info("Getting mapping configuration with id: {} for tenant: {}", id, tenantId);

        MappingConfiguration entity = mappingConfigurationRepository
            .findByIdAndTenantIdAndIsActiveTrue(id, tenantId)
            .orElseThrow(() -> new ChronoException("MAPPING_CONFIG_NOT_FOUND", "Mapping configuration not found with id: " + id));

        return convertToDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MappingConfigurationDto> getAllMappingConfigurations(String tenantId) {
        log.info("Getting all mapping configurations for tenant: {}", tenantId);

        List<MappingConfiguration> entities = mappingConfigurationRepository.findByTenantIdAndIsActiveTrue(tenantId);
        return entities.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    @Override
    public void deleteMappingConfiguration(Long id, String tenantId) {
        log.info("Deleting mapping configuration with id: {} for tenant: {}", id, tenantId);

        MappingConfiguration entity = mappingConfigurationRepository
            .findByIdAndTenantIdAndIsActiveTrue(id, tenantId)
            .orElseThrow(() -> new ChronoException("MAPPING_CONFIG_NOT_FOUND", "Mapping configuration not found with id: " + id));

        entity.setIsActive(false);
        mappingConfigurationRepository.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public MappingConfigurationDto getMappingConfigurationByName(String name, String tenantId) {
        log.info("Getting mapping configuration with name: {} for tenant: {}", name, tenantId);

        MappingConfiguration entity = mappingConfigurationRepository
            .findByTenantIdAndNameAndIsActiveTrue(tenantId, name)
            .orElseThrow(() -> new ChronoException("MAPPING_CONFIG_NOT_FOUND", "Mapping configuration not found with name: " + name));

        return convertToDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MappingConfigurationDto> getMappingConfigurationsByVersion(String version, String tenantId) {
        log.info("Getting mapping configurations with version: {} for tenant: {}", version, tenantId);

        List<MappingConfiguration> entities = mappingConfigurationRepository.findByTenantIdAndMappingVersionAndIsActiveTrue(tenantId, version);
        return entities.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    @Override
    public boolean validateMappingConfiguration(MappingConfigurationDto dto) {
        log.info("Validating mapping configuration for tenant: {}", dto.getTenantId());

        // Basic validation logic
        if (dto.getSourceSchema() == null || dto.getSourceSchema().trim().isEmpty()) {
            throw new ChronoException("INVALID_SOURCE_SCHEMA", "Source schema is required");
        }

        if (dto.getTargetSchema() == null || dto.getTargetSchema().trim().isEmpty()) {
            throw new ChronoException("INVALID_TARGET_SCHEMA", "Target schema is required");
        }

        if (dto.getMappingRules() == null || dto.getMappingRules().trim().isEmpty()) {
            throw new ChronoException("INVALID_MAPPING_RULES", "Mapping rules are required");
        }

        return true;
    }

    private MappingConfigurationDto convertToDto(MappingConfiguration entity) {
        return MappingConfigurationDto.builder()
            .id(entity.getId())
            .name(entity.getName())
            .description(entity.getDescription())
            .tenantId(entity.getTenantId())
            .sourceSchema(entity.getSourceSchema())
            .targetSchema(entity.getTargetSchema())
            .mappingRules(entity.getMappingRules())
            .mappingVersion(entity.getMappingVersion())
            .isActive(entity.getIsActive())
            .createdBy(entity.getCreatedBy())
            .updatedBy(entity.getUpdatedBy())
            .auditInfo(com.chrono.commons.dto.AuditInfo.builder()
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build())
            .build();
    }
}
