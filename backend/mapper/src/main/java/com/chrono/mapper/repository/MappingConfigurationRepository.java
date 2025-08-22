package com.chrono.mapper.repository;

import com.chrono.mapper.entity.MappingConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MappingConfigurationRepository extends JpaRepository<MappingConfiguration, Long> {

    List<MappingConfiguration> findByTenantIdAndIsActiveTrue(String tenantId);

    Optional<MappingConfiguration> findByIdAndTenantIdAndIsActiveTrue(Long id, String tenantId);

    @Query("SELECT mc FROM MappingConfiguration mc WHERE mc.tenantId = :tenantId AND mc.name = :name AND mc.isActive = true")
    Optional<MappingConfiguration> findByTenantIdAndNameAndIsActiveTrue(@Param("tenantId") String tenantId, @Param("name") String name);

    @Query("SELECT mc FROM MappingConfiguration mc WHERE mc.tenantId = :tenantId AND mc.mappingVersion = :version AND mc.isActive = true")
    List<MappingConfiguration> findByTenantIdAndMappingVersionAndIsActiveTrue(@Param("tenantId") String tenantId, @Param("version") String version);

    boolean existsByNameAndTenantIdAndIsActiveTrue(String name, String tenantId);
}
