package com.chrono.mapper.entity;

import com.chrono.commons.base.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "mapping_configurations")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MappingConfiguration extends BaseEntity {

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "source_schema", columnDefinition = "TEXT")
    private String sourceSchema;

    @Column(name = "target_schema", columnDefinition = "TEXT")
    private String targetSchema;

    @Column(name = "mapping_rules", columnDefinition = "TEXT")
    private String mappingRules;

    @Column(name = "mapping_version")
    private String mappingVersion;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;
}
