package com.chrono.etl.controller;

import com.chrono.commons.base.BaseController;
import com.chrono.commons.dto.ApiResponse;
import com.chrono.commons.enums.ProcessingStatus;
import com.chrono.etl.dto.EtlJobDto;
import com.chrono.etl.service.EtlJobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/etl-jobs")
@RequiredArgsConstructor
@Slf4j
public class EtlJobController extends BaseController {

    private final EtlJobService etlJobService;

    @PostMapping
    public ResponseEntity<ApiResponse<EtlJobDto>> createEtlJob(
            @Valid @RequestBody EtlJobDto dto) {
        log.info("Creating ETL job for tenant: {}", dto.getTenantId());
        
        EtlJobDto created = etlJobService.createEtlJob(dto);
        return created(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EtlJobDto>> updateEtlJob(
            @PathVariable Long id,
            @Valid @RequestBody EtlJobDto dto) {
        log.info("Updating ETL job with id: {}", id);
        
        EtlJobDto updated = etlJobService.updateEtlJob(id, dto);
        return success(updated, "ETL job updated successfully");
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EtlJobDto>> getEtlJob(
            @PathVariable Long id,
            @RequestParam String tenantId) {
        log.info("Getting ETL job with id: {} for tenant: {}", id, tenantId);
        
        EtlJobDto dto = etlJobService.getEtlJob(id, tenantId);
        return success(dto, "ETL job retrieved successfully");
    }

    @GetMapping("/job-id/{jobId}")
    public ResponseEntity<ApiResponse<EtlJobDto>> getEtlJobByJobId(
            @PathVariable String jobId) {
        log.info("Getting ETL job with job ID: {}", jobId);
        
        EtlJobDto dto = etlJobService.getEtlJobByJobId(jobId);
        return success(dto, "ETL job retrieved successfully");
    }

    @GetMapping
    public ResponseEntity<ApiResponse<ApiResponse<List<EtlJobDto>>>> getAllEtlJobs(
            @RequestParam String tenantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("Getting all ETL jobs for tenant: {} with page: {} and size: {}", tenantId, page, size);
        
        ApiResponse<List<EtlJobDto>> etlJobs = etlJobService.getAllEtlJobs(tenantId, page, size);
        return success(etlJobs, "ETL jobs retrieved successfully");
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<EtlJobDto>>> getEtlJobsByStatus(
            @PathVariable ProcessingStatus status,
            @RequestParam String tenantId) {
        log.info("Getting ETL jobs with status: {} for tenant: {}", status, tenantId);
        
        List<EtlJobDto> etlJobs = etlJobService.getEtlJobsByStatus(tenantId, status);
        return success(etlJobs, "ETL jobs retrieved successfully");
    }

    @GetMapping("/type/{jobType}")
    public ResponseEntity<ApiResponse<List<EtlJobDto>>> getEtlJobsByType(
            @PathVariable String jobType,
            @RequestParam ProcessingStatus status,
            @RequestParam String tenantId) {
        log.info("Getting ETL jobs with type: {} and status: {} for tenant: {}", jobType, status, tenantId);
        
        List<EtlJobDto> etlJobs = etlJobService.getEtlJobsByType(tenantId, jobType, status);
        return success(etlJobs, "ETL jobs retrieved successfully");
    }

    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<EtlJobDto>>> getEtlJobsByDateRange(
            @RequestParam String tenantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("Getting ETL jobs for tenant: {} between {} and {}", tenantId, startDate, endDate);
        
        List<EtlJobDto> etlJobs = etlJobService.getEtlJobsByDateRange(tenantId, startDate, endDate);
        return success(etlJobs, "ETL jobs retrieved successfully");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEtlJob(
            @PathVariable Long id,
            @RequestParam String tenantId) {
        log.info("Deleting ETL job with id: {} for tenant: {}", id, tenantId);
        
        etlJobService.deleteEtlJob(id, tenantId);
        return noContent();
    }

    @PostMapping("/{jobId}/start")
    public ResponseEntity<ApiResponse<EtlJobDto>> startEtlJob(
            @PathVariable String jobId) {
        log.info("Starting ETL job with job ID: {}", jobId);
        
        EtlJobDto etlJob = etlJobService.startEtlJob(jobId);
        return success(etlJob, "ETL job started successfully");
    }

    @PostMapping("/{jobId}/complete")
    public ResponseEntity<ApiResponse<EtlJobDto>> completeEtlJob(
            @PathVariable String jobId,
            @RequestParam String outputData) {
        log.info("Completing ETL job with job ID: {}", jobId);
        
        EtlJobDto etlJob = etlJobService.completeEtlJob(jobId, outputData);
        return success(etlJob, "ETL job completed successfully");
    }

    @PostMapping("/{jobId}/fail")
    public ResponseEntity<ApiResponse<EtlJobDto>> failEtlJob(
            @PathVariable String jobId,
            @RequestParam String errorMessage) {
        log.info("Failing ETL job with job ID: {}", jobId);
        
        EtlJobDto etlJob = etlJobService.failEtlJob(jobId, errorMessage);
        return success(etlJob, "ETL job failed successfully");
    }

    @PostMapping("/{jobId}/retry")
    public ResponseEntity<ApiResponse<EtlJobDto>> retryEtlJob(
            @PathVariable String jobId) {
        log.info("Retrying ETL job with job ID: {}", jobId);
        
        EtlJobDto etlJob = etlJobService.retryEtlJob(jobId);
        return success(etlJob, "ETL job retry initiated successfully");
    }

    @PostMapping("/{jobId}/progress")
    public ResponseEntity<ApiResponse<EtlJobDto>> updateEtlJobProgress(
            @PathVariable String jobId,
            @RequestParam Long recordsProcessed,
            @RequestParam Long recordsFailed) {
        log.info("Updating ETL job progress with job ID: {}", jobId);
        
        EtlJobDto etlJob = etlJobService.updateEtlJobProgress(jobId, recordsProcessed, recordsFailed);
        return success(etlJob, "ETL job progress updated successfully");
    }

    @GetMapping("/retry-candidates")
    public ResponseEntity<ApiResponse<List<EtlJobDto>>> getEtlJobsForRetry() {
        log.info("Getting ETL jobs for retry");
        
        List<EtlJobDto> etlJobs = etlJobService.getEtlJobsForRetry();
        return success(etlJobs, "Retry candidates retrieved successfully");
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<EtlJobDto>>> getActiveEtlJobs() {
        log.info("Getting active ETL jobs");
        
        List<EtlJobDto> etlJobs = etlJobService.getActiveEtlJobs();
        return success(etlJobs, "Active ETL jobs retrieved successfully");
    }

    @GetMapping("/count/{status}")
    public ResponseEntity<ApiResponse<Long>> getEtlJobCountByStatus(
            @PathVariable ProcessingStatus status,
            @RequestParam String tenantId) {
        log.info("Getting ETL job count with status: {} for tenant: {}", status, tenantId);
        
        Long count = etlJobService.getEtlJobCountByStatus(tenantId, status);
        return success(count, "ETL job count retrieved successfully");
    }

    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<Boolean>> validateEtlJobConfiguration(
            @Valid @RequestBody EtlJobDto dto) {
        log.info("Validating ETL job configuration for tenant: {}", dto.getTenantId());
        
        boolean isValid = etlJobService.validateEtlJobConfiguration(dto);
        return success(isValid, "ETL job configuration validation completed");
    }
}
