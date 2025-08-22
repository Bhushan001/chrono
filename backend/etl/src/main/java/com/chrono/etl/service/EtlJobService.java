package com.chrono.etl.service;

import com.chrono.commons.dto.ApiResponse;
import com.chrono.commons.dto.PaginationInfo;
import com.chrono.commons.enums.ProcessingStatus;
import com.chrono.etl.dto.EtlJobDto;

import java.time.LocalDateTime;
import java.util.List;

public interface EtlJobService {

    EtlJobDto createEtlJob(EtlJobDto dto);

    EtlJobDto updateEtlJob(Long id, EtlJobDto dto);

    EtlJobDto getEtlJob(Long id, String tenantId);

    EtlJobDto getEtlJobByJobId(String jobId);

    ApiResponse<List<EtlJobDto>> getAllEtlJobs(String tenantId, int page, int size);

    List<EtlJobDto> getEtlJobsByStatus(String tenantId, ProcessingStatus status);

    List<EtlJobDto> getEtlJobsByType(String tenantId, String jobType, ProcessingStatus status);

    List<EtlJobDto> getEtlJobsByDateRange(String tenantId, LocalDateTime startDate, LocalDateTime endDate);

    void deleteEtlJob(Long id, String tenantId);

    EtlJobDto startEtlJob(String jobId);

    EtlJobDto completeEtlJob(String jobId, String outputData);

    EtlJobDto failEtlJob(String jobId, String errorMessage);

    EtlJobDto retryEtlJob(String jobId);

    EtlJobDto updateEtlJobProgress(String jobId, Long recordsProcessed, Long recordsFailed);

    List<EtlJobDto> getEtlJobsForRetry();

    List<EtlJobDto> getActiveEtlJobs();

    Long getEtlJobCountByStatus(String tenantId, ProcessingStatus status);

    boolean validateEtlJobConfiguration(EtlJobDto dto);
}
