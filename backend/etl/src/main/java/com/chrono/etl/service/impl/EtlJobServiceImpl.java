package com.chrono.etl.service.impl;

import com.chrono.commons.dto.ApiResponse;
import com.chrono.commons.dto.PaginationInfo;
import com.chrono.commons.enums.ProcessingStatus;
import com.chrono.commons.exceptions.ChronoException;
import com.chrono.etl.dto.EtlJobDto;
import com.chrono.etl.entity.EtlJob;
import com.chrono.etl.repository.EtlJobRepository;
import com.chrono.etl.service.EtlJobService;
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
public class EtlJobServiceImpl implements EtlJobService {

    private final EtlJobRepository etlJobRepository;

    @Override
    public EtlJobDto createEtlJob(EtlJobDto dto) {
        log.info("Creating ETL job for tenant: {}", dto.getTenantId());

        String jobId = UUID.randomUUID().toString();
        
        EtlJob entity = EtlJob.builder()
            .jobId(jobId)
            .tenantId(dto.getTenantId())
            .name(dto.getName())
            .description(dto.getDescription())
            .jobType(dto.getJobType())
            .status(ProcessingStatus.PENDING)
            .sourceSystem(dto.getSourceSystem())
            .targetSystem(dto.getTargetSystem())
            .extractQuery(dto.getExtractQuery())
            .transformRules(dto.getTransformRules())
            .loadConfiguration(dto.getLoadConfiguration())
            .inputData(dto.getInputData())
            .batchSize(dto.getBatchSize())
            .priority(dto.getPriority())
            .maxRetries(dto.getMaxRetries() != null ? dto.getMaxRetries() : 3)
            .retryCount(0)
            .createdBy(dto.getCreatedBy())
            .updatedBy(dto.getUpdatedBy())
            .build();

        EtlJob savedEntity = etlJobRepository.save(entity);
        return convertToDto(savedEntity);
    }

    @Override
    public EtlJobDto updateEtlJob(Long id, EtlJobDto dto) {
        log.info("Updating ETL job with id: {} for tenant: {}", id, dto.getTenantId());

        EtlJob existingEntity = etlJobRepository
            .findById(id)
            .orElseThrow(() -> new ChronoException("ETL_JOB_NOT_FOUND", "ETL job not found with id: " + id));

        if (!existingEntity.getTenantId().equals(dto.getTenantId())) {
            throw new ChronoException("UNAUTHORIZED", "Access denied to ETL job");
        }

        existingEntity.setName(dto.getName());
        existingEntity.setDescription(dto.getDescription());
        existingEntity.setJobType(dto.getJobType());
        existingEntity.setStatus(dto.getStatus());
        existingEntity.setSourceSystem(dto.getSourceSystem());
        existingEntity.setTargetSystem(dto.getTargetSystem());
        existingEntity.setExtractQuery(dto.getExtractQuery());
        existingEntity.setTransformRules(dto.getTransformRules());
        existingEntity.setLoadConfiguration(dto.getLoadConfiguration());
        existingEntity.setInputData(dto.getInputData());
        existingEntity.setOutputData(dto.getOutputData());
        existingEntity.setErrorMessage(dto.getErrorMessage());
        existingEntity.setBatchSize(dto.getBatchSize());
        existingEntity.setPriority(dto.getPriority());
        existingEntity.setUpdatedBy(dto.getUpdatedBy());

        EtlJob updatedEntity = etlJobRepository.save(existingEntity);
        return convertToDto(updatedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public EtlJobDto getEtlJob(Long id, String tenantId) {
        log.info("Getting ETL job with id: {} for tenant: {}", id, tenantId);

        EtlJob entity = etlJobRepository
            .findById(id)
            .orElseThrow(() -> new ChronoException("ETL_JOB_NOT_FOUND", "ETL job not found with id: " + id));

        if (!entity.getTenantId().equals(tenantId)) {
            throw new ChronoException("UNAUTHORIZED", "Access denied to ETL job");
        }

        return convertToDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public EtlJobDto getEtlJobByJobId(String jobId) {
        log.info("Getting ETL job with job ID: {}", jobId);

        EtlJob entity = etlJobRepository
            .findByJobId(jobId)
            .orElseThrow(() -> new ChronoException("ETL_JOB_NOT_FOUND", "ETL job not found with job ID: " + jobId));

        return convertToDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<EtlJobDto>> getAllEtlJobs(String tenantId, int page, int size) {
        log.info("Getting all ETL jobs for tenant: {} with page: {} and size: {}", tenantId, page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<EtlJob> etlJobPage = etlJobRepository.findByTenantId(tenantId, pageable);

        List<EtlJobDto> etlJobs = etlJobPage.getContent().stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());

        PaginationInfo pagination = PaginationInfo.from(etlJobPage);
        return ApiResponse.success(etlJobs, pagination);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EtlJobDto> getEtlJobsByStatus(String tenantId, ProcessingStatus status) {
        log.info("Getting ETL jobs with status: {} for tenant: {}", status, tenantId);

        List<EtlJob> entities = etlJobRepository.findByTenantIdAndStatus(tenantId, status);
        return entities.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EtlJobDto> getEtlJobsByType(String tenantId, String jobType, ProcessingStatus status) {
        log.info("Getting ETL jobs with type: {} and status: {} for tenant: {}", jobType, status, tenantId);

        List<EtlJob> entities = etlJobRepository.findByTenantIdAndJobTypeAndStatus(tenantId, jobType, status);
        return entities.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EtlJobDto> getEtlJobsByDateRange(String tenantId, LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Getting ETL jobs for tenant: {} between {} and {}", tenantId, startDate, endDate);

        List<EtlJob> entities = etlJobRepository.findByTenantIdAndDateRange(tenantId, startDate, endDate);
        return entities.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    @Override
    public void deleteEtlJob(Long id, String tenantId) {
        log.info("Deleting ETL job with id: {} for tenant: {}", id, tenantId);

        EtlJob entity = etlJobRepository
            .findById(id)
            .orElseThrow(() -> new ChronoException("ETL_JOB_NOT_FOUND", "ETL job not found with id: " + id));

        if (!entity.getTenantId().equals(tenantId)) {
            throw new ChronoException("UNAUTHORIZED", "Access denied to ETL job");
        }

        etlJobRepository.delete(entity);
    }

    @Override
    public EtlJobDto startEtlJob(String jobId) {
        log.info("Starting ETL job with job ID: {}", jobId);

        EtlJob entity = etlJobRepository
            .findByJobId(jobId)
            .orElseThrow(() -> new ChronoException("ETL_JOB_NOT_FOUND", "ETL job not found with job ID: " + jobId));

        if (entity.getStatus() != ProcessingStatus.PENDING) {
            throw new ChronoException("INVALID_STATUS", "ETL job is not in PENDING status");
        }

        entity.setStatus(ProcessingStatus.PROCESSING);
        entity.setStartedAt(LocalDateTime.now());

        EtlJob updatedEntity = etlJobRepository.save(entity);
        return convertToDto(updatedEntity);
    }

    @Override
    public EtlJobDto completeEtlJob(String jobId, String outputData) {
        log.info("Completing ETL job with job ID: {}", jobId);

        EtlJob entity = etlJobRepository
            .findByJobId(jobId)
            .orElseThrow(() -> new ChronoException("ETL_JOB_NOT_FOUND", "ETL job not found with job ID: " + jobId));

        if (entity.getStatus() != ProcessingStatus.PROCESSING) {
            throw new ChronoException("INVALID_STATUS", "ETL job is not in PROCESSING status");
        }

        entity.setStatus(ProcessingStatus.COMPLETED);
        entity.setOutputData(outputData);
        entity.setCompletedAt(LocalDateTime.now());
        
        if (entity.getStartedAt() != null) {
            entity.setProcessingTimeMs(java.time.Duration.between(entity.getStartedAt(), entity.getCompletedAt()).toMillis());
        }

        EtlJob updatedEntity = etlJobRepository.save(entity);
        return convertToDto(updatedEntity);
    }

    @Override
    public EtlJobDto failEtlJob(String jobId, String errorMessage) {
        log.info("Failing ETL job with job ID: {}", jobId);

        EtlJob entity = etlJobRepository
            .findByJobId(jobId)
            .orElseThrow(() -> new ChronoException("ETL_JOB_NOT_FOUND", "ETL job not found with job ID: " + jobId));

        entity.setStatus(ProcessingStatus.FAILED);
        entity.setErrorMessage(errorMessage);
        entity.setCompletedAt(LocalDateTime.now());

        EtlJob updatedEntity = etlJobRepository.save(entity);
        return convertToDto(updatedEntity);
    }

    @Override
    public EtlJobDto retryEtlJob(String jobId) {
        log.info("Retrying ETL job with job ID: {}", jobId);

        EtlJob entity = etlJobRepository
            .findByJobId(jobId)
            .orElseThrow(() -> new ChronoException("ETL_JOB_NOT_FOUND", "ETL job not found with job ID: " + jobId));

        if (entity.getRetryCount() >= entity.getMaxRetries()) {
            throw new ChronoException("MAX_RETRIES_EXCEEDED", "Maximum retry count exceeded");
        }

        entity.setStatus(ProcessingStatus.PENDING);
        entity.setRetryCount(entity.getRetryCount() + 1);
        entity.setErrorMessage(null);
        entity.setStartedAt(null);
        entity.setCompletedAt(null);
        entity.setProcessingTimeMs(null);
        entity.setRecordsProcessed(null);
        entity.setRecordsFailed(null);

        EtlJob updatedEntity = etlJobRepository.save(entity);
        return convertToDto(updatedEntity);
    }

    @Override
    public EtlJobDto updateEtlJobProgress(String jobId, Long recordsProcessed, Long recordsFailed) {
        log.info("Updating ETL job progress with job ID: {}", jobId);

        EtlJob entity = etlJobRepository
            .findByJobId(jobId)
            .orElseThrow(() -> new ChronoException("ETL_JOB_NOT_FOUND", "ETL job not found with job ID: " + jobId));

        if (entity.getStatus() != ProcessingStatus.PROCESSING) {
            throw new ChronoException("INVALID_STATUS", "ETL job is not in PROCESSING status");
        }

        entity.setRecordsProcessed(recordsProcessed);
        entity.setRecordsFailed(recordsFailed);

        EtlJob updatedEntity = etlJobRepository.save(entity);
        return convertToDto(updatedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EtlJobDto> getEtlJobsForRetry() {
        log.info("Getting ETL jobs for retry");

        List<EtlJob> entities = etlJobRepository.findJobsForRetry(ProcessingStatus.FAILED);
        return entities.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EtlJobDto> getActiveEtlJobs() {
        log.info("Getting active ETL jobs");

        List<EtlJob> entities = etlJobRepository.findJobsByPriority(ProcessingStatus.PROCESSING);
        return entities.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Long getEtlJobCountByStatus(String tenantId, ProcessingStatus status) {
        log.info("Getting ETL job count with status: {} for tenant: {}", status, tenantId);

        return etlJobRepository.countByTenantIdAndStatus(tenantId, status);
    }

    @Override
    public boolean validateEtlJobConfiguration(EtlJobDto dto) {
        log.info("Validating ETL job configuration for job: {}", dto.getName());
        
        // Basic validation logic
        return dto.getName() != null && !dto.getName().trim().isEmpty() &&
               dto.getSourceSystem() != null && !dto.getSourceSystem().trim().isEmpty() &&
               dto.getTargetSystem() != null && !dto.getTargetSystem().trim().isEmpty();
    }

    private EtlJobDto convertToDto(EtlJob entity) {
        return EtlJobDto.builder()
            .id(entity.getId())
            .jobId(entity.getJobId())
            .tenantId(entity.getTenantId())
            .name(entity.getName())
            .description(entity.getDescription())
            .jobType(entity.getJobType())
            .status(entity.getStatus())
            .sourceSystem(entity.getSourceSystem())
            .targetSystem(entity.getTargetSystem())
            .extractQuery(entity.getExtractQuery())
            .transformRules(entity.getTransformRules())
            .loadConfiguration(entity.getLoadConfiguration())
            .inputData(entity.getInputData())
            .outputData(entity.getOutputData())
            .errorMessage(entity.getErrorMessage())
            .startedAt(entity.getStartedAt())
            .completedAt(entity.getCompletedAt())
            .processingTimeMs(entity.getProcessingTimeMs())
            .recordsProcessed(entity.getRecordsProcessed())
            .recordsFailed(entity.getRecordsFailed())
            .batchSize(entity.getBatchSize())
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
