package com.chrono.orchestrator.dto;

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
public class WorkflowDto {

    private Long id;

    @NotBlank(message = "Workflow ID is required")
    private String workflowId;

    @NotBlank(message = "Tenant ID is required")
    private String tenantId;

    @NotBlank(message = "Name is required")
    private String name;

    private String description;

    @NotBlank(message = "Workflow type is required")
    private String workflowType;

    @NotNull(message = "Status is required")
    private ProcessingStatus status;

    private String workflowDefinition;
    private String inputData;
    private String outputData;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private Long executionTimeMs;
    private String currentStep;
    private Integer totalSteps;
    private Integer completedSteps;
    private Integer priority;
    private Integer retryCount;
    private Integer maxRetries;
    private String createdBy;
    private String updatedBy;
    private AuditInfo auditInfo;
}
