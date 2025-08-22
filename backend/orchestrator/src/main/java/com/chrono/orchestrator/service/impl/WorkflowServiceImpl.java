package com.chrono.orchestrator.service.impl;

import com.chrono.commons.dto.ApiResponse;
import com.chrono.commons.dto.PaginationInfo;
import com.chrono.commons.enums.ProcessingStatus;
import com.chrono.commons.exceptions.ChronoException;
import com.chrono.orchestrator.dto.WorkflowDto;
import com.chrono.orchestrator.entity.Workflow;
import com.chrono.orchestrator.repository.WorkflowRepository;
import com.chrono.orchestrator.service.WorkflowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class WorkflowServiceImpl implements WorkflowService {

    private final WorkflowRepository workflowRepository;

    @Override
    public WorkflowDto createWorkflow(WorkflowDto dto) {
        log.info("Creating workflow for tenant: {}", dto.getTenantId());

        String workflowId = UUID.randomUUID().toString();
        
        Workflow entity = Workflow.builder()
            .workflowId(workflowId)
            .tenantId(dto.getTenantId())
            .name(dto.getName())
            .description(dto.getDescription())
            .workflowType(dto.getWorkflowType())
            .status(ProcessingStatus.PENDING)
            .workflowDefinition(dto.getWorkflowDefinition())
            .inputData(dto.getInputData())
            .totalSteps(dto.getTotalSteps())
            .completedSteps(0)
            .priority(dto.getPriority())
            .maxRetries(dto.getMaxRetries() != null ? dto.getMaxRetries() : 3)
            .retryCount(0)
            .createdBy(dto.getCreatedBy())
            .updatedBy(dto.getUpdatedBy())
            .build();

        Workflow savedEntity = workflowRepository.save(entity);
        return convertToDto(savedEntity);
    }

    @Override
    public WorkflowDto updateWorkflow(Long id, WorkflowDto dto) {
        log.info("Updating workflow with id: {} for tenant: {}", id, dto.getTenantId());

        Workflow existingEntity = workflowRepository
            .findById(id)
            .orElseThrow(() -> new ChronoException("WORKFLOW_NOT_FOUND", "Workflow not found with id: " + id));

        if (!existingEntity.getTenantId().equals(dto.getTenantId())) {
            throw new ChronoException("UNAUTHORIZED", "Access denied to workflow");
        }

        existingEntity.setName(dto.getName());
        existingEntity.setDescription(dto.getDescription());
        existingEntity.setWorkflowType(dto.getWorkflowType());
        existingEntity.setStatus(dto.getStatus());
        existingEntity.setWorkflowDefinition(dto.getWorkflowDefinition());
        existingEntity.setInputData(dto.getInputData());
        existingEntity.setOutputData(dto.getOutputData());
        existingEntity.setErrorMessage(dto.getErrorMessage());
        existingEntity.setCurrentStep(dto.getCurrentStep());
        existingEntity.setTotalSteps(dto.getTotalSteps());
        existingEntity.setCompletedSteps(dto.getCompletedSteps());
        existingEntity.setPriority(dto.getPriority());
        existingEntity.setUpdatedBy(dto.getUpdatedBy());

        Workflow updatedEntity = workflowRepository.save(existingEntity);
        return convertToDto(updatedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public WorkflowDto getWorkflow(Long id, String tenantId) {
        log.info("Getting workflow with id: {} for tenant: {}", id, tenantId);

        Workflow entity = workflowRepository
            .findById(id)
            .orElseThrow(() -> new ChronoException("WORKFLOW_NOT_FOUND", "Workflow not found with id: " + id));

        if (!entity.getTenantId().equals(tenantId)) {
            throw new ChronoException("UNAUTHORIZED", "Access denied to workflow");
        }

        return convertToDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public WorkflowDto getWorkflowByWorkflowId(String workflowId) {
        log.info("Getting workflow with workflow ID: {}", workflowId);

        Workflow entity = workflowRepository
            .findByWorkflowId(workflowId)
            .orElseThrow(() -> new ChronoException("WORKFLOW_NOT_FOUND", "Workflow not found with workflow ID: " + workflowId));

        return convertToDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<WorkflowDto>> getAllWorkflows(String tenantId, int page, int size) {
        log.info("Getting all workflows for tenant: {} with page: {} and size: {}", tenantId, page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<Workflow> workflowPage = workflowRepository.findByTenantId(tenantId, pageable);

        List<WorkflowDto> workflows = workflowPage.getContent().stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());

        PaginationInfo pagination = PaginationInfo.from(workflowPage);
        return ApiResponse.success(workflows, pagination);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkflowDto> getWorkflowsByStatus(String tenantId, ProcessingStatus status) {
        log.info("Getting workflows with status: {} for tenant: {}", status, tenantId);

        List<Workflow> entities = workflowRepository.findByTenantIdAndStatus(tenantId, status);
        return entities.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkflowDto> getWorkflowsByType(String tenantId, String workflowType, ProcessingStatus status) {
        log.info("Getting workflows with type: {} and status: {} for tenant: {}", workflowType, status, tenantId);

        List<Workflow> entities = workflowRepository.findByTenantIdAndWorkflowTypeAndStatus(tenantId, workflowType, status);
        return entities.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkflowDto> getWorkflowsByDateRange(String tenantId, LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Getting workflows for tenant: {} between {} and {}", tenantId, startDate, endDate);

        List<Workflow> entities = workflowRepository.findByTenantIdAndDateRange(tenantId, startDate, endDate);
        return entities.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    @Override
    public void deleteWorkflow(Long id, String tenantId) {
        log.info("Deleting workflow with id: {} for tenant: {}", id, tenantId);

        Workflow entity = workflowRepository
            .findById(id)
            .orElseThrow(() -> new ChronoException("WORKFLOW_NOT_FOUND", "Workflow not found with id: " + id));

        if (!entity.getTenantId().equals(tenantId)) {
            throw new ChronoException("UNAUTHORIZED", "Access denied to workflow");
        }

        workflowRepository.delete(entity);
    }

    @Override
    public WorkflowDto startWorkflow(String workflowId) {
        log.info("Starting workflow with workflow ID: {}", workflowId);

        Workflow entity = workflowRepository
            .findByWorkflowId(workflowId)
            .orElseThrow(() -> new ChronoException("WORKFLOW_NOT_FOUND", "Workflow not found with workflow ID: " + workflowId));

        if (entity.getStatus() != ProcessingStatus.PENDING) {
            throw new ChronoException("INVALID_STATUS", "Workflow is not in PENDING status");
        }

        entity.setStatus(ProcessingStatus.PROCESSING);
        entity.setStartedAt(LocalDateTime.now());

        Workflow updatedEntity = workflowRepository.save(entity);
        return convertToDto(updatedEntity);
    }

    @Override
    public WorkflowDto completeWorkflow(String workflowId, String outputData) {
        log.info("Completing workflow with workflow ID: {}", workflowId);

        Workflow entity = workflowRepository
            .findByWorkflowId(workflowId)
            .orElseThrow(() -> new ChronoException("WORKFLOW_NOT_FOUND", "Workflow not found with workflow ID: " + workflowId));

        if (entity.getStatus() != ProcessingStatus.PROCESSING) {
            throw new ChronoException("INVALID_STATUS", "Workflow is not in PROCESSING status");
        }

        entity.setStatus(ProcessingStatus.COMPLETED);
        entity.setOutputData(outputData);
        entity.setCompletedAt(LocalDateTime.now());
        entity.setCompletedSteps(entity.getTotalSteps());
        
        if (entity.getStartedAt() != null) {
            entity.setExecutionTimeMs(java.time.Duration.between(entity.getStartedAt(), entity.getCompletedAt()).toMillis());
        }

        Workflow updatedEntity = workflowRepository.save(entity);
        return convertToDto(updatedEntity);
    }

    @Override
    public WorkflowDto failWorkflow(String workflowId, String errorMessage) {
        log.info("Failing workflow with workflow ID: {}", workflowId);

        Workflow entity = workflowRepository
            .findByWorkflowId(workflowId)
            .orElseThrow(() -> new ChronoException("WORKFLOW_NOT_FOUND", "Workflow not found with workflow ID: " + workflowId));

        entity.setStatus(ProcessingStatus.FAILED);
        entity.setErrorMessage(errorMessage);
        entity.setCompletedAt(LocalDateTime.now());

        Workflow updatedEntity = workflowRepository.save(entity);
        return convertToDto(updatedEntity);
    }

    @Override
    public WorkflowDto retryWorkflow(String workflowId) {
        log.info("Retrying workflow with workflow ID: {}", workflowId);

        Workflow entity = workflowRepository
            .findByWorkflowId(workflowId)
            .orElseThrow(() -> new ChronoException("WORKFLOW_NOT_FOUND", "Workflow not found with workflow ID: " + workflowId));

        if (entity.getRetryCount() >= entity.getMaxRetries()) {
            throw new ChronoException("MAX_RETRIES_EXCEEDED", "Maximum retry count exceeded");
        }

        entity.setStatus(ProcessingStatus.PENDING);
        entity.setRetryCount(entity.getRetryCount() + 1);
        entity.setErrorMessage(null);
        entity.setStartedAt(null);
        entity.setCompletedAt(null);
        entity.setExecutionTimeMs(null);
        entity.setCurrentStep(null);
        entity.setCompletedSteps(0);

        Workflow updatedEntity = workflowRepository.save(entity);
        return convertToDto(updatedEntity);
    }

    @Override
    public WorkflowDto updateWorkflowStep(String workflowId, String currentStep, Integer completedSteps) {
        log.info("Updating workflow step with workflow ID: {}", workflowId);

        Workflow entity = workflowRepository
            .findByWorkflowId(workflowId)
            .orElseThrow(() -> new ChronoException("WORKFLOW_NOT_FOUND", "Workflow not found with workflow ID: " + workflowId));

        if (entity.getStatus() != ProcessingStatus.PROCESSING) {
            throw new ChronoException("INVALID_STATUS", "Workflow is not in PROCESSING status");
        }

        entity.setCurrentStep(currentStep);
        entity.setCompletedSteps(completedSteps);

        Workflow updatedEntity = workflowRepository.save(entity);
        return convertToDto(updatedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkflowDto> getWorkflowsForRetry() {
        log.info("Getting workflows for retry");

        List<Workflow> entities = workflowRepository.findWorkflowsForRetry(ProcessingStatus.FAILED);
        return entities.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkflowDto> getActiveWorkflows() {
        log.info("Getting active workflows");

        List<Workflow> entities = workflowRepository.findActiveWorkflows(ProcessingStatus.PROCESSING);
        return entities.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Long getWorkflowCountByStatus(String tenantId, ProcessingStatus status) {
        log.info("Getting workflow count with status: {} for tenant: {}", status, tenantId);

        return workflowRepository.countByTenantIdAndStatus(tenantId, status);
    }

    private WorkflowDto convertToDto(Workflow entity) {
        return WorkflowDto.builder()
            .id(entity.getId())
            .workflowId(entity.getWorkflowId())
            .tenantId(entity.getTenantId())
            .name(entity.getName())
            .description(entity.getDescription())
            .workflowType(entity.getWorkflowType())
            .status(entity.getStatus())
            .workflowDefinition(entity.getWorkflowDefinition())
            .inputData(entity.getInputData())
            .outputData(entity.getOutputData())
            .errorMessage(entity.getErrorMessage())
            .startedAt(entity.getStartedAt())
            .completedAt(entity.getCompletedAt())
            .executionTimeMs(entity.getExecutionTimeMs())
            .currentStep(entity.getCurrentStep())
            .totalSteps(entity.getTotalSteps())
            .completedSteps(entity.getCompletedSteps())
            .priority(entity.getPriority())
            .retryCount(entity.getRetryCount())
            .maxRetries(entity.getMaxRetries())
            .createdBy(entity.getCreatedBy())
            .updatedBy(entity.getUpdatedBy())
            .auditInfo(com.chrono.commons.dto.AuditInfo.builder()
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build())
            .build();
    }
}
