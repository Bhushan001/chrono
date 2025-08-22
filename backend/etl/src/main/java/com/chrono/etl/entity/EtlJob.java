package com.chrono.etl.entity;

import com.chrono.commons.base.BaseEntity;
import com.chrono.commons.enums.ProcessingStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Entity
@Table(name = "etl_jobs")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EtlJob extends BaseEntity {

    @Column(name = "job_id", nullable = false, unique = true)
    private String jobId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "job_type", nullable = false)
    private String jobType;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private ProcessingStatus status;

    @Column(name = "source_system", nullable = false)
    private String sourceSystem;

    @Column(name = "target_system", nullable = false)
    private String targetSystem;

    @Column(name = "extract_query", columnDefinition = "TEXT")
    private String extractQuery;

    @Column(name = "transform_rules", columnDefinition = "TEXT")
    private String transformRules;

    @Column(name = "load_configuration", columnDefinition = "TEXT")
    private String loadConfiguration;

    @Column(name = "input_data", columnDefinition = "TEXT")
    private String inputData;

    @Column(name = "output_data", columnDefinition = "TEXT")
    private String outputData;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "processing_time_ms")
    private Long processingTimeMs;

    @Column(name = "records_processed")
    private Long recordsProcessed;

    @Column(name = "records_failed")
    private Long recordsFailed;

    @Column(name = "batch_size")
    private Integer batchSize;

    @Column(name = "priority")
    private Integer priority;

    @Column(name = "retry_count")
    @Builder.Default
    private Integer retryCount = 0;

    @Column(name = "max_retries")
    @Builder.Default
    private Integer maxRetries = 3;
}
