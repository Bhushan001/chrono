package com.chrono.etl.repository;

import com.chrono.commons.enums.ProcessingStatus;
import com.chrono.etl.entity.EtlJob;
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
public interface EtlJobRepository extends JpaRepository<EtlJob, Long> {

    Optional<EtlJob> findByJobId(String jobId);

    List<EtlJob> findByTenantIdAndStatus(String tenantId, ProcessingStatus status);

    Page<EtlJob> findByTenantId(String tenantId, Pageable pageable);

    @Query("SELECT ej FROM EtlJob ej WHERE ej.tenantId = :tenantId AND ej.jobType = :jobType AND ej.status = :status")
    List<EtlJob> findByTenantIdAndJobTypeAndStatus(@Param("tenantId") String tenantId, 
                                                   @Param("jobType") String jobType, 
                                                   @Param("status") ProcessingStatus status);

    @Query("SELECT ej FROM EtlJob ej WHERE ej.tenantId = :tenantId AND ej.sourceSystem = :sourceSystem AND ej.status = :status")
    List<EtlJob> findByTenantIdAndSourceSystemAndStatus(@Param("tenantId") String tenantId, 
                                                        @Param("sourceSystem") String sourceSystem, 
                                                        @Param("status") ProcessingStatus status);

    @Query("SELECT ej FROM EtlJob ej WHERE ej.status = :status AND ej.retryCount < ej.maxRetries")
    List<EtlJob> findJobsForRetry(@Param("status") ProcessingStatus status);

    @Query("SELECT ej FROM EtlJob ej WHERE ej.tenantId = :tenantId AND ej.createdAt >= :startDate AND ej.createdAt <= :endDate")
    List<EtlJob> findByTenantIdAndDateRange(@Param("tenantId") String tenantId, 
                                           @Param("startDate") LocalDateTime startDate, 
                                           @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(ej) FROM EtlJob ej WHERE ej.tenantId = :tenantId AND ej.status = :status")
    Long countByTenantIdAndStatus(@Param("tenantId") String tenantId, @Param("status") ProcessingStatus status);

    @Query("SELECT ej FROM EtlJob ej WHERE ej.status = :status AND ej.priority IS NOT NULL ORDER BY ej.priority DESC")
    List<EtlJob> findJobsByPriority(@Param("status") ProcessingStatus status);
}
