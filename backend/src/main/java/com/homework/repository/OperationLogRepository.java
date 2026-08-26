package com.homework.repository;

import com.homework.entity.OperationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OperationLogRepository extends JpaRepository<OperationLog, Long> {

    @Query("SELECT o FROM OperationLog o WHERE " +
           "(:userId IS NULL OR o.userId = :userId) AND " +
           "(:operationType IS NULL OR o.operationType = :operationType) AND " +
           "(:operationModule IS NULL OR o.operationModule = :operationModule) AND " +
           "(:isAbnormal IS NULL OR o.isAbnormal = :isAbnormal) AND " +
           "(:startTime IS NULL OR o.createTime >= :startTime) AND " +
           "(:endTime IS NULL OR o.createTime <= :endTime) " +
           "ORDER BY o.createTime DESC")
    Page<OperationLog> findByConditions(
            @Param("userId") Long userId,
            @Param("operationType") String operationType,
            @Param("operationModule") String operationModule,
            @Param("isAbnormal") Boolean isAbnormal,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    @Query("SELECT o.operationType, COUNT(o) FROM OperationLog o " +
           "WHERE o.createTime >= :startTime AND o.createTime <= :endTime " +
           "GROUP BY o.operationType")
    List<Object[]> countByOperationType(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    @Query("SELECT DATE(o.createTime), COUNT(o) FROM OperationLog o " +
           "WHERE o.createTime >= :startTime AND o.createTime <= :endTime " +
           "GROUP BY DATE(o.createTime) ORDER BY DATE(o.createTime)")
    List<Object[]> countByDate(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    @Query("SELECT COUNT(o) FROM OperationLog o WHERE o.isAbnormal = true AND o.isProcessed = false")
    Long countUnprocessedAbnormalLogs();

    @Query("SELECT o FROM OperationLog o WHERE o.userId = :userId " +
           "AND o.createTime >= :startTime ORDER BY o.createTime DESC")
    List<OperationLog> findUserRecentOperations(
            @Param("userId") Long userId,
            @Param("startTime") LocalDateTime startTime);

    @Query("SELECT o FROM OperationLog o WHERE " +
           "(:startTime IS NULL OR o.createTime >= :startTime) AND " +
           "(:endTime IS NULL OR o.createTime <= :endTime) " +
           "ORDER BY o.createTime DESC")
    List<OperationLog> findLogsForExport(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}
