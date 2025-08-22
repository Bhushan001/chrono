package com.chrono.engine.dto;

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
public class ProcessingJobDto {

    private Long id;

    @NotBlank(message = "Job ID is required")
    private String jobId;

    @NotBlank(message = "Tenant ID is required")
    private String tenantId;

    @NotBlank(message = "Job type is required")
    private String jobType;

    @NotNull(message = "Status is required")
    private ProcessingStatus status;

    private String inputData;
    private String outputData;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private Long processingTimeMs;
    private Integer priority;
    private Integer retryCount;
    private Integer maxRetries;
    private String createdBy;
    private String updatedBy;
    private AuditInfo auditInfo;
}
