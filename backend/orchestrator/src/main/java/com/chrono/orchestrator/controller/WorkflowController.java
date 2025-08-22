package com.chrono.orchestrator.controller;

import com.chrono.commons.base.BaseController;
import com.chrono.commons.dto.ApiResponse;
import com.chrono.commons.enums.ProcessingStatus;
import com.chrono.orchestrator.dto.WorkflowDto;
import com.chrono.orchestrator.service.WorkflowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/workflows")
@RequiredArgsConstructor
@Slf4j
public class WorkflowController extends BaseController {

    private final WorkflowService workflowService;

    @PostMapping
    public ResponseEntity<ApiResponse<WorkflowDto>> createWorkflow(
            @Valid @RequestBody WorkflowDto dto) {
        log.info("Creating workflow for tenant: {}", dto.getTenantId());
        
        WorkflowDto created = workflowService.createWorkflow(dto);
        return created(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkflowDto>> updateWorkflow(
            @PathVariable Long id,
            @Valid @RequestBody WorkflowDto dto) {
        log.info("Updating workflow with id: {}", id);
        
        WorkflowDto updated = workflowService.updateWorkflow(id, dto);
        return success(updated, "Workflow updated successfully");
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkflowDto>> getWorkflow(
            @PathVariable Long id,
            @RequestParam String tenantId) {
        log.info("Getting workflow with id: {} for tenant: {}", id, tenantId);
        
        WorkflowDto dto = workflowService.getWorkflow(id, tenantId);
        return success(dto, "Workflow retrieved successfully");
    }

    @GetMapping("/workflow-id/{workflowId}")
    public ResponseEntity<ApiResponse<WorkflowDto>> getWorkflowByWorkflowId(
            @PathVariable String workflowId) {
        log.info("Getting workflow with workflow ID: {}", workflowId);
        
        WorkflowDto dto = workflowService.getWorkflowByWorkflowId(workflowId);
        return success(dto, "Workflow retrieved successfully");
    }

    @GetMapping
    public ResponseEntity<ApiResponse<ApiResponse<List<WorkflowDto>>>> getAllWorkflows(
            @RequestParam String tenantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("Getting all workflows for tenant: {} with page: {} and size: {}", tenantId, page, size);
        
        ApiResponse<List<WorkflowDto>> workflows = workflowService.getAllWorkflows(tenantId, page, size);
        return success(workflows, "Workflows retrieved successfully");
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<WorkflowDto>>> getWorkflowsByStatus(
            @PathVariable ProcessingStatus status,
            @RequestParam String tenantId) {
        log.info("Getting workflows with status: {} for tenant: {}", status, tenantId);
        
        List<WorkflowDto> workflows = workflowService.getWorkflowsByStatus(tenantId, status);
        return success(workflows, "Workflows retrieved successfully");
    }

    @GetMapping("/type/{workflowType}")
    public ResponseEntity<ApiResponse<List<WorkflowDto>>> getWorkflowsByType(
            @PathVariable String workflowType,
            @RequestParam ProcessingStatus status,
            @RequestParam String tenantId) {
        log.info("Getting workflows with type: {} and status: {} for tenant: {}", workflowType, status, tenantId);
        
        List<WorkflowDto> workflows = workflowService.getWorkflowsByType(tenantId, workflowType, status);
        return success(workflows, "Workflows retrieved successfully");
    }

    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<WorkflowDto>>> getWorkflowsByDateRange(
            @RequestParam String tenantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("Getting workflows for tenant: {} between {} and {}", tenantId, startDate, endDate);
        
        List<WorkflowDto> workflows = workflowService.getWorkflowsByDateRange(tenantId, startDate, endDate);
        return success(workflows, "Workflows retrieved successfully");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteWorkflow(
            @PathVariable Long id,
            @RequestParam String tenantId) {
        log.info("Deleting workflow with id: {} for tenant: {}", id, tenantId);
        
        workflowService.deleteWorkflow(id, tenantId);
        return noContent();
    }

    @PostMapping("/{workflowId}/start")
    public ResponseEntity<ApiResponse<WorkflowDto>> startWorkflow(
            @PathVariable String workflowId) {
        log.info("Starting workflow with workflow ID: {}", workflowId);
        
        WorkflowDto workflow = workflowService.startWorkflow(workflowId);
        return success(workflow, "Workflow started successfully");
    }

    @PostMapping("/{workflowId}/complete")
    public ResponseEntity<ApiResponse<WorkflowDto>> completeWorkflow(
            @PathVariable String workflowId,
            @RequestParam String outputData) {
        log.info("Completing workflow with workflow ID: {}", workflowId);
        
        WorkflowDto workflow = workflowService.completeWorkflow(workflowId, outputData);
        return success(workflow, "Workflow completed successfully");
    }

    @PostMapping("/{workflowId}/fail")
    public ResponseEntity<ApiResponse<WorkflowDto>> failWorkflow(
            @PathVariable String workflowId,
            @RequestParam String errorMessage) {
        log.info("Failing workflow with workflow ID: {}", workflowId);
        
        WorkflowDto workflow = workflowService.failWorkflow(workflowId, errorMessage);
        return success(workflow, "Workflow failed successfully");
    }

    @PostMapping("/{workflowId}/retry")
    public ResponseEntity<ApiResponse<WorkflowDto>> retryWorkflow(
            @PathVariable String workflowId) {
        log.info("Retrying workflow with workflow ID: {}", workflowId);
        
        WorkflowDto workflow = workflowService.retryWorkflow(workflowId);
        return success(workflow, "Workflow retry initiated successfully");
    }

    @PostMapping("/{workflowId}/step")
    public ResponseEntity<ApiResponse<WorkflowDto>> updateWorkflowStep(
            @PathVariable String workflowId,
            @RequestParam String currentStep,
            @RequestParam Integer completedSteps) {
        log.info("Updating workflow step with workflow ID: {}", workflowId);
        
        WorkflowDto workflow = workflowService.updateWorkflowStep(workflowId, currentStep, completedSteps);
        return success(workflow, "Workflow step updated successfully");
    }

    @GetMapping("/retry-candidates")
    public ResponseEntity<ApiResponse<List<WorkflowDto>>> getWorkflowsForRetry() {
        log.info("Getting workflows for retry");
        
        List<WorkflowDto> workflows = workflowService.getWorkflowsForRetry();
        return success(workflows, "Retry candidates retrieved successfully");
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<WorkflowDto>>> getActiveWorkflows() {
        log.info("Getting active workflows");
        
        List<WorkflowDto> workflows = workflowService.getActiveWorkflows();
        return success(workflows, "Active workflows retrieved successfully");
    }

    @GetMapping("/count/{status}")
    public ResponseEntity<ApiResponse<Long>> getWorkflowCountByStatus(
            @PathVariable ProcessingStatus status,
            @RequestParam String tenantId) {
        log.info("Getting workflow count with status: {} for tenant: {}", status, tenantId);
        
        Long count = workflowService.getWorkflowCountByStatus(tenantId, status);
        return success(count, "Workflow count retrieved successfully");
    }
}
