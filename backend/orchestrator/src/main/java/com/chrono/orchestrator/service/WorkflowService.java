package com.chrono.orchestrator.service;

import com.chrono.commons.dto.ApiResponse;
import com.chrono.commons.dto.PaginationInfo;
import com.chrono.commons.enums.ProcessingStatus;
import com.chrono.orchestrator.dto.WorkflowDto;

import java.time.LocalDateTime;
import java.util.List;

public interface WorkflowService {

    WorkflowDto createWorkflow(WorkflowDto dto);

    WorkflowDto updateWorkflow(Long id, WorkflowDto dto);

    WorkflowDto getWorkflow(Long id, String tenantId);

    WorkflowDto getWorkflowByWorkflowId(String workflowId);

    ApiResponse<List<WorkflowDto>> getAllWorkflows(String tenantId, int page, int size);

    List<WorkflowDto> getWorkflowsByStatus(String tenantId, ProcessingStatus status);

    List<WorkflowDto> getWorkflowsByType(String tenantId, String workflowType, ProcessingStatus status);

    List<WorkflowDto> getWorkflowsByDateRange(String tenantId, LocalDateTime startDate, LocalDateTime endDate);

    void deleteWorkflow(Long id, String tenantId);

    WorkflowDto startWorkflow(String workflowId);

    WorkflowDto completeWorkflow(String workflowId, String outputData);

    WorkflowDto failWorkflow(String workflowId, String errorMessage);

    WorkflowDto retryWorkflow(String workflowId);

    WorkflowDto updateWorkflowStep(String workflowId, String currentStep, Integer completedSteps);

    List<WorkflowDto> getWorkflowsForRetry();

    List<WorkflowDto> getActiveWorkflows();

    Long getWorkflowCountByStatus(String tenantId, ProcessingStatus status);
}
