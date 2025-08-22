package com.chrono.etl.dto;

import com.chrono.commons.dto.AuditInfo;
import com.chrono.commons.enums.ProcessingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EtlJobDto {

    private Long id;

    @NotBlank(message = "Job ID is required")
    private String jobId;

    @NotBlank(message = "Tenant ID is required")
    private String tenantId;

    @NotBlank(message = "Name is required")
    private String name;

    private String description;

    @NotBlank(message = "Job type is required")
    private String jobType;

    @NotNull(message = "Status is required")
    private ProcessingStatus status;

    @NotBlank(message = "Source system is required")
    private String sourceSystem;

    @NotBlank(message = "Target system is required")
    private String targetSystem;

    private String extractQuery;
    private String transformRules;
    private String loadConfiguration;
    private String inputData;
    private String outputData;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private Long processingTimeMs;
    private Long recordsProcessed;
    private Long recordsFailed;
    private Integer batchSize;
    private Integer priority;
    private Integer retryCount;
    private Integer maxRetries;
    private String createdBy;
    private String updatedBy;
    private AuditInfo auditInfo;
}
