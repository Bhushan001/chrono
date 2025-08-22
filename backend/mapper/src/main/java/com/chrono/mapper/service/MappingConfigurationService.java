package com.chrono.mapper.service;

import com.chrono.mapper.dto.MappingConfigurationDto;

import java.util.List;

public interface MappingConfigurationService {

    MappingConfigurationDto createMappingConfiguration(MappingConfigurationDto dto);

    MappingConfigurationDto updateMappingConfiguration(Long id, MappingConfigurationDto dto);

    MappingConfigurationDto getMappingConfiguration(Long id, String tenantId);

    List<MappingConfigurationDto> getAllMappingConfigurations(String tenantId);

    void deleteMappingConfiguration(Long id, String tenantId);

    MappingConfigurationDto getMappingConfigurationByName(String name, String tenantId);

    List<MappingConfigurationDto> getMappingConfigurationsByVersion(String version, String tenantId);

    boolean validateMappingConfiguration(MappingConfigurationDto dto);
}
