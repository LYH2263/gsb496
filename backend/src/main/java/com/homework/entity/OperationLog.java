package com.homework.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "operation_log")
public class OperationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "operation_type", nullable = false, length = 50)
    private String operationType;

    @Column(name = "operation_module", nullable = false, length = 100)
    private String operationModule;

    @Column(name = "operation_desc", length = 500)
    private String operationDesc;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "username", length = 50)
    private String username;

    @Column(name = "user_name", length = 50)
    private String displayName;

    @Column(name = "target_id")
    private Long targetId;

    @Column(name = "target_type", length = 100)
    private String targetType;

    @Column(name = "target_name", length = 200)
    private String targetName;

    @Column(name = "before_data", columnDefinition = "TEXT")
    private String beforeData;

    @Column(name = "after_data", columnDefinition = "TEXT")
    private String afterData;

    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "request_url", length = 500)
    private String requestUrl;

    @Column(name = "request_method", length = 20)
    private String requestMethod;

    @Column(name = "execution_time")
    private Long executionTime;

    @Column(name = "is_success", nullable = false)
    private Boolean isSuccess = true;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "is_abnormal", nullable = false)
    private Boolean isAbnormal = false;

    @Column(name = "abnormal_type", length = 50)
    private String abnormalType;

    @Column(name = "is_processed", nullable = false)
    private Boolean isProcessed = false;

    @Column(name = "processed_by")
    private Long processedBy;

    @Column(name = "processed_time")
    private LocalDateTime processedTime;

    @Column(name = "process_note", length = 500)
    private String processNote;

    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
}
