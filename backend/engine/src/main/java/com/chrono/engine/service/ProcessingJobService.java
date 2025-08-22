package com.chrono.engine.service;

import com.chrono.commons.dto.ApiResponse;
import com.chrono.commons.dto.PaginationInfo;
import com.chrono.commons.enums.ProcessingStatus;
import com.chrono.engine.dto.ProcessingJobDto;

import java.time.LocalDateTime;
import java.util.List;

public interface ProcessingJobService {

    ProcessingJobDto createProcessingJob(ProcessingJobDto dto);

    ProcessingJobDto updateProcessingJob(Long id, ProcessingJobDto dto);

    ProcessingJobDto getProcessingJob(Long id, String tenantId);

    ProcessingJobDto getProcessingJobByJobId(String jobId);

    ApiResponse<List<ProcessingJobDto>> getAllProcessingJobs(String tenantId, int page, int size);

    List<ProcessingJobDto> getProcessingJobsByStatus(String tenantId, ProcessingStatus status);

    List<ProcessingJobDto> getProcessingJobsByType(String tenantId, String jobType, ProcessingStatus status);

    List<ProcessingJobDto> getProcessingJobsByDateRange(String tenantId, LocalDateTime startDate, LocalDateTime endDate);

    void deleteProcessingJob(Long id, String tenantId);

    ProcessingJobDto startProcessingJob(String jobId);

    ProcessingJobDto completeProcessingJob(String jobId, String outputData);

    ProcessingJobDto failProcessingJob(String jobId, String errorMessage);

    ProcessingJobDto retryProcessingJob(String jobId);

    List<ProcessingJobDto> getJobsForRetry();

    Long getJobCountByStatus(String tenantId, ProcessingStatus status);
}
