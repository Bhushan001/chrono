package com.chrono.engine.service.impl;

import com.chrono.commons.dto.ApiResponse;
import com.chrono.commons.dto.PaginationInfo;
import com.chrono.commons.enums.ProcessingStatus;
import com.chrono.commons.exceptions.ChronoException;
import com.chrono.engine.dto.ProcessingJobDto;
import com.chrono.engine.entity.ProcessingJob;
import com.chrono.engine.repository.ProcessingJobRepository;
import com.chrono.engine.service.ProcessingJobService;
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
public class ProcessingJobServiceImpl implements ProcessingJobService {

    private final ProcessingJobRepository processingJobRepository;

    @Override
    public ProcessingJobDto createProcessingJob(ProcessingJobDto dto) {
        log.info("Creating processing job for tenant: {}", dto.getTenantId());

        String jobId = UUID.randomUUID().toString();
        
        ProcessingJob entity = ProcessingJob.builder()
            .jobId(jobId)
            .tenantId(dto.getTenantId())
            .jobType(dto.getJobType())
            .status(ProcessingStatus.PENDING)
            .inputData(dto.getInputData())
            .priority(dto.getPriority())
            .maxRetries(dto.getMaxRetries() != null ? dto.getMaxRetries() : 3)
            .retryCount(0)
            .createdBy(dto.getCreatedBy())
            .updatedBy(dto.getUpdatedBy())
            .build();

        ProcessingJob savedEntity = processingJobRepository.save(entity);
        return convertToDto(savedEntity);
    }

    @Override
    public ProcessingJobDto updateProcessingJob(Long id, ProcessingJobDto dto) {
        log.info("Updating processing job with id: {} for tenant: {}", id, dto.getTenantId());

        ProcessingJob existingEntity = processingJobRepository
            .findById(id)
            .orElseThrow(() -> new ChronoException("PROCESSING_JOB_NOT_FOUND", "Processing job not found with id: " + id));

        if (!existingEntity.getTenantId().equals(dto.getTenantId())) {
            throw new ChronoException("UNAUTHORIZED", "Access denied to processing job");
        }

        existingEntity.setJobType(dto.getJobType());
        existingEntity.setStatus(dto.getStatus());
        existingEntity.setInputData(dto.getInputData());
        existingEntity.setOutputData(dto.getOutputData());
        existingEntity.setErrorMessage(dto.getErrorMessage());
        existingEntity.setPriority(dto.getPriority());
        existingEntity.setUpdatedBy(dto.getUpdatedBy());

        ProcessingJob updatedEntity = processingJobRepository.save(existingEntity);
        return convertToDto(updatedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public ProcessingJobDto getProcessingJob(Long id, String tenantId) {
        log.info("Getting processing job with id: {} for tenant: {}", id, tenantId);

        ProcessingJob entity = processingJobRepository
            .findById(id)
            .orElseThrow(() -> new ChronoException("PROCESSING_JOB_NOT_FOUND", "Processing job not found with id: " + id));

        if (!entity.getTenantId().equals(tenantId)) {
            throw new ChronoException("UNAUTHORIZED", "Access denied to processing job");
        }

        return convertToDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public ProcessingJobDto getProcessingJobByJobId(String jobId) {
        log.info("Getting processing job with job ID: {}", jobId);

        ProcessingJob entity = processingJobRepository
            .findByJobId(jobId)
            .orElseThrow(() -> new ChronoException("PROCESSING_JOB_NOT_FOUND", "Processing job not found with job ID: " + jobId));

        return convertToDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<ProcessingJobDto>> getAllProcessingJobs(String tenantId, int page, int size) {
        log.info("Getting all processing jobs for tenant: {} with page: {} and size: {}", tenantId, page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<ProcessingJob> jobPage = processingJobRepository.findByTenantId(tenantId, pageable);

        List<ProcessingJobDto> jobs = jobPage.getContent().stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());

        PaginationInfo pagination = PaginationInfo.from(jobPage);
        return ApiResponse.success(jobs, pagination);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcessingJobDto> getProcessingJobsByStatus(String tenantId, ProcessingStatus status) {
        log.info("Getting processing jobs with status: {} for tenant: {}", status, tenantId);

        List<ProcessingJob> entities = processingJobRepository.findByTenantIdAndStatus(tenantId, status);
        return entities.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcessingJobDto> getProcessingJobsByType(String tenantId, String jobType, ProcessingStatus status) {
        log.info("Getting processing jobs with type: {} and status: {} for tenant: {}", jobType, status, tenantId);

        List<ProcessingJob> entities = processingJobRepository.findByTenantIdAndJobTypeAndStatus(tenantId, jobType, status);
        return entities.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcessingJobDto> getProcessingJobsByDateRange(String tenantId, LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Getting processing jobs for tenant: {} between {} and {}", tenantId, startDate, endDate);

        List<ProcessingJob> entities = processingJobRepository.findByTenantIdAndDateRange(tenantId, startDate, endDate);
        return entities.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    @Override
    public void deleteProcessingJob(Long id, String tenantId) {
        log.info("Deleting processing job with id: {} for tenant: {}", id, tenantId);

        ProcessingJob entity = processingJobRepository
            .findById(id)
            .orElseThrow(() -> new ChronoException("PROCESSING_JOB_NOT_FOUND", "Processing job not found with id: " + id));

        if (!entity.getTenantId().equals(tenantId)) {
            throw new ChronoException("UNAUTHORIZED", "Access denied to processing job");
        }

        processingJobRepository.delete(entity);
    }

    @Override
    public ProcessingJobDto startProcessingJob(String jobId) {
        log.info("Starting processing job with job ID: {}", jobId);

        ProcessingJob entity = processingJobRepository
            .findByJobId(jobId)
            .orElseThrow(() -> new ChronoException("PROCESSING_JOB_NOT_FOUND", "Processing job not found with job ID: " + jobId));

        if (entity.getStatus() != ProcessingStatus.PENDING) {
            throw new ChronoException("INVALID_STATUS", "Job is not in PENDING status");
        }

        entity.setStatus(ProcessingStatus.PROCESSING);
        entity.setStartedAt(LocalDateTime.now());

        ProcessingJob updatedEntity = processingJobRepository.save(entity);
        return convertToDto(updatedEntity);
    }

    @Override
    public ProcessingJobDto completeProcessingJob(String jobId, String outputData) {
        log.info("Completing processing job with job ID: {}", jobId);

        ProcessingJob entity = processingJobRepository
            .findByJobId(jobId)
            .orElseThrow(() -> new ChronoException("PROCESSING_JOB_NOT_FOUND", "Processing job not found with job ID: " + jobId));

        if (entity.getStatus() != ProcessingStatus.PROCESSING) {
            throw new ChronoException("INVALID_STATUS", "Job is not in PROCESSING status");
        }

        entity.setStatus(ProcessingStatus.COMPLETED);
        entity.setOutputData(outputData);
        entity.setCompletedAt(LocalDateTime.now());
        
        if (entity.getStartedAt() != null) {
            entity.setProcessingTimeMs(java.time.Duration.between(entity.getStartedAt(), entity.getCompletedAt()).toMillis());
        }

        ProcessingJob updatedEntity = processingJobRepository.save(entity);
        return convertToDto(updatedEntity);
    }

    @Override
    public ProcessingJobDto failProcessingJob(String jobId, String errorMessage) {
        log.info("Failing processing job with job ID: {}", jobId);

        ProcessingJob entity = processingJobRepository
            .findByJobId(jobId)
            .orElseThrow(() -> new ChronoException("PROCESSING_JOB_NOT_FOUND", "Processing job not found with job ID: " + jobId));

        entity.setStatus(ProcessingStatus.FAILED);
        entity.setErrorMessage(errorMessage);
        entity.setCompletedAt(LocalDateTime.now());

        ProcessingJob updatedEntity = processingJobRepository.save(entity);
        return convertToDto(updatedEntity);
    }

    @Override
    public ProcessingJobDto retryProcessingJob(String jobId) {
        log.info("Retrying processing job with job ID: {}", jobId);

        ProcessingJob entity = processingJobRepository
            .findByJobId(jobId)
            .orElseThrow(() -> new ChronoException("PROCESSING_JOB_NOT_FOUND", "Processing job not found with job ID: " + jobId));

        if (entity.getRetryCount() >= entity.getMaxRetries()) {
            throw new ChronoException("MAX_RETRIES_EXCEEDED", "Maximum retry count exceeded");
        }

        entity.setStatus(ProcessingStatus.PENDING);
        entity.setRetryCount(entity.getRetryCount() + 1);
        entity.setErrorMessage(null);
        entity.setStartedAt(null);
        entity.setCompletedAt(null);
        entity.setProcessingTimeMs(null);

        ProcessingJob updatedEntity = processingJobRepository.save(entity);
        return convertToDto(updatedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcessingJobDto> getJobsForRetry() {
        log.info("Getting jobs for retry");

        List<ProcessingJob> entities = processingJobRepository.findJobsForRetry(ProcessingStatus.FAILED);
        return entities.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Long getJobCountByStatus(String tenantId, ProcessingStatus status) {
        log.info("Getting job count with status: {} for tenant: {}", status, tenantId);

        return processingJobRepository.countByTenantIdAndStatus(tenantId, status);
    }

    private ProcessingJobDto convertToDto(ProcessingJob entity) {
        return ProcessingJobDto.builder()
            .id(entity.getId())
            .jobId(entity.getJobId())
            .tenantId(entity.getTenantId())
            .jobType(entity.getJobType())
            .status(entity.getStatus())
            .inputData(entity.getInputData())
            .outputData(entity.getOutputData())
            .errorMessage(entity.getErrorMessage())
            .startedAt(entity.getStartedAt())
            .completedAt(entity.getCompletedAt())
            .processingTimeMs(entity.getProcessingTimeMs())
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
