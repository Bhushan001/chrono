package com.chrono.engine.repository;

import com.chrono.commons.enums.ProcessingStatus;
import com.chrono.engine.entity.ProcessingJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProcessingJobRepository extends JpaRepository<ProcessingJob, Long> {

    Optional<ProcessingJob> findByJobId(String jobId);

    List<ProcessingJob> findByTenantIdAndStatus(String tenantId, ProcessingStatus status);

    Page<ProcessingJob> findByTenantId(String tenantId, Pageable pageable);

    @Query("SELECT pj FROM ProcessingJob pj WHERE pj.tenantId = :tenantId AND pj.jobType = :jobType AND pj.status = :status")
    List<ProcessingJob> findByTenantIdAndJobTypeAndStatus(@Param("tenantId") String tenantId, 
                                                         @Param("jobType") String jobType, 
                                                         @Param("status") ProcessingStatus status);

    @Query("SELECT pj FROM ProcessingJob pj WHERE pj.status = :status AND pj.retryCount < pj.maxRetries")
    List<ProcessingJob> findJobsForRetry(@Param("status") ProcessingStatus status);

    @Query("SELECT pj FROM ProcessingJob pj WHERE pj.tenantId = :tenantId AND pj.createdAt >= :startDate AND pj.createdAt <= :endDate")
    List<ProcessingJob> findByTenantIdAndDateRange(@Param("tenantId") String tenantId, 
                                                  @Param("startDate") LocalDateTime startDate, 
                                                  @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(pj) FROM ProcessingJob pj WHERE pj.tenantId = :tenantId AND pj.status = :status")
    Long countByTenantIdAndStatus(@Param("tenantId") String tenantId, @Param("status") ProcessingStatus status);
}
