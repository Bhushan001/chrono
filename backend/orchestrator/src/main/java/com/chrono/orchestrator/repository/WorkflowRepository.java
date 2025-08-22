package com.chrono.orchestrator.repository;

import com.chrono.commons.enums.ProcessingStatus;
import com.chrono.orchestrator.entity.Workflow;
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
public interface WorkflowRepository extends JpaRepository<Workflow, Long> {

    Optional<Workflow> findByWorkflowId(String workflowId);

    List<Workflow> findByTenantIdAndStatus(String tenantId, ProcessingStatus status);

    Page<Workflow> findByTenantId(String tenantId, Pageable pageable);

    @Query("SELECT w FROM Workflow w WHERE w.tenantId = :tenantId AND w.workflowType = :workflowType AND w.status = :status")
    List<Workflow> findByTenantIdAndWorkflowTypeAndStatus(@Param("tenantId") String tenantId, 
                                                         @Param("workflowType") String workflowType, 
                                                         @Param("status") ProcessingStatus status);

    @Query("SELECT w FROM Workflow w WHERE w.status = :status AND w.retryCount < w.maxRetries")
    List<Workflow> findWorkflowsForRetry(@Param("status") ProcessingStatus status);

    @Query("SELECT w FROM Workflow w WHERE w.tenantId = :tenantId AND w.createdAt >= :startDate AND w.createdAt <= :endDate")
    List<Workflow> findByTenantIdAndDateRange(@Param("tenantId") String tenantId, 
                                             @Param("startDate") LocalDateTime startDate, 
                                             @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(w) FROM Workflow w WHERE w.tenantId = :tenantId AND w.status = :status")
    Long countByTenantIdAndStatus(@Param("tenantId") String tenantId, @Param("status") ProcessingStatus status);

    @Query("SELECT w FROM Workflow w WHERE w.status = :status AND w.currentStep IS NOT NULL")
    List<Workflow> findActiveWorkflows(@Param("status") ProcessingStatus status);
}
