package com.chrono.engine.controller;

import com.chrono.commons.base.BaseController;
import com.chrono.commons.dto.ApiResponse;
import com.chrono.commons.enums.ProcessingStatus;
import com.chrono.engine.dto.ProcessingJobDto;
import com.chrono.engine.service.ProcessingJobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/processing-jobs")
@RequiredArgsConstructor
@Slf4j
public class ProcessingJobController extends BaseController {

    private final ProcessingJobService processingJobService;

    @PostMapping
    public ResponseEntity<ApiResponse<ProcessingJobDto>> createProcessingJob(
            @Valid @RequestBody ProcessingJobDto dto) {
        log.info("Creating processing job for tenant: {}", dto.getTenantId());
        
        ProcessingJobDto created = processingJobService.createProcessingJob(dto);
        return created(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProcessingJobDto>> updateProcessingJob(
            @PathVariable Long id,
            @Valid @RequestBody ProcessingJobDto dto) {
        log.info("Updating processing job with id: {}", id);
        
        ProcessingJobDto updated = processingJobService.updateProcessingJob(id, dto);
        return success(updated, "Processing job updated successfully");
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProcessingJobDto>> getProcessingJob(
            @PathVariable Long id,
            @RequestParam String tenantId) {
        log.info("Getting processing job with id: {} for tenant: {}", id, tenantId);
        
        ProcessingJobDto dto = processingJobService.getProcessingJob(id, tenantId);
        return success(dto, "Processing job retrieved successfully");
    }

    @GetMapping("/job-id/{jobId}")
    public ResponseEntity<ApiResponse<ProcessingJobDto>> getProcessingJobByJobId(
            @PathVariable String jobId) {
        log.info("Getting processing job with job ID: {}", jobId);
        
        ProcessingJobDto dto = processingJobService.getProcessingJobByJobId(jobId);
        return success(dto, "Processing job retrieved successfully");
    }

    @GetMapping
    public ResponseEntity<ApiResponse<ApiResponse<List<ProcessingJobDto>>>> getAllProcessingJobs(
            @RequestParam String tenantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("Getting all processing jobs for tenant: {} with page: {} and size: {}", tenantId, page, size);
        
        ApiResponse<List<ProcessingJobDto>> jobs = processingJobService.getAllProcessingJobs(tenantId, page, size);
        return success(jobs, "Processing jobs retrieved successfully");
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<ProcessingJobDto>>> getProcessingJobsByStatus(
            @PathVariable ProcessingStatus status,
            @RequestParam String tenantId) {
        log.info("Getting processing jobs with status: {} for tenant: {}", status, tenantId);
        
        List<ProcessingJobDto> jobs = processingJobService.getProcessingJobsByStatus(tenantId, status);
        return success(jobs, "Processing jobs retrieved successfully");
    }

    @GetMapping("/type/{jobType}")
    public ResponseEntity<ApiResponse<List<ProcessingJobDto>>> getProcessingJobsByType(
            @PathVariable String jobType,
            @RequestParam ProcessingStatus status,
            @RequestParam String tenantId) {
        log.info("Getting processing jobs with type: {} and status: {} for tenant: {}", jobType, status, tenantId);
        
        List<ProcessingJobDto> jobs = processingJobService.getProcessingJobsByType(tenantId, jobType, status);
        return success(jobs, "Processing jobs retrieved successfully");
    }

    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<ProcessingJobDto>>> getProcessingJobsByDateRange(
            @RequestParam String tenantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("Getting processing jobs for tenant: {} between {} and {}", tenantId, startDate, endDate);
        
        List<ProcessingJobDto> jobs = processingJobService.getProcessingJobsByDateRange(tenantId, startDate, endDate);
        return success(jobs, "Processing jobs retrieved successfully");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProcessingJob(
            @PathVariable Long id,
            @RequestParam String tenantId) {
        log.info("Deleting processing job with id: {} for tenant: {}", id, tenantId);
        
        processingJobService.deleteProcessingJob(id, tenantId);
        return noContent();
    }

    @PostMapping("/{jobId}/start")
    public ResponseEntity<ApiResponse<ProcessingJobDto>> startProcessingJob(
            @PathVariable String jobId) {
        log.info("Starting processing job with job ID: {}", jobId);
        
        ProcessingJobDto job = processingJobService.startProcessingJob(jobId);
        return success(job, "Processing job started successfully");
    }

    @PostMapping("/{jobId}/complete")
    public ResponseEntity<ApiResponse<ProcessingJobDto>> completeProcessingJob(
            @PathVariable String jobId,
            @RequestParam String outputData) {
        log.info("Completing processing job with job ID: {}", jobId);
        
        ProcessingJobDto job = processingJobService.completeProcessingJob(jobId, outputData);
        return success(job, "Processing job completed successfully");
    }

    @PostMapping("/{jobId}/fail")
    public ResponseEntity<ApiResponse<ProcessingJobDto>> failProcessingJob(
            @PathVariable String jobId,
            @RequestParam String errorMessage) {
        log.info("Failing processing job with job ID: {}", jobId);
        
        ProcessingJobDto job = processingJobService.failProcessingJob(jobId, errorMessage);
        return success(job, "Processing job failed successfully");
    }

    @PostMapping("/{jobId}/retry")
    public ResponseEntity<ApiResponse<ProcessingJobDto>> retryProcessingJob(
            @PathVariable String jobId) {
        log.info("Retrying processing job with job ID: {}", jobId);
        
        ProcessingJobDto job = processingJobService.retryProcessingJob(jobId);
        return success(job, "Processing job retry initiated successfully");
    }

    @GetMapping("/retry-candidates")
    public ResponseEntity<ApiResponse<List<ProcessingJobDto>>> getJobsForRetry() {
        log.info("Getting jobs for retry");
        
        List<ProcessingJobDto> jobs = processingJobService.getJobsForRetry();
        return success(jobs, "Retry candidates retrieved successfully");
    }

    @GetMapping("/count/{status}")
    public ResponseEntity<ApiResponse<Long>> getJobCountByStatus(
            @PathVariable ProcessingStatus status,
            @RequestParam String tenantId) {
        log.info("Getting job count with status: {} for tenant: {}", status, tenantId);
        
        Long count = processingJobService.getJobCountByStatus(tenantId, status);
        return success(count, "Job count retrieved successfully");
    }
}
