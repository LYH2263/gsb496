package com.homework.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OperationLogDTO {
    private Long id;
    private String operationType;
    private String operationModule;
    private String operationDesc;
    private Long userId;
    private String username;
    private String displayName;
    private Long targetId;
    private String targetType;
    private String targetName;
    private String beforeData;
    private String afterData;
    private String ipAddress;
    private String requestUrl;
    private String requestMethod;
    private Long executionTime;
    private Boolean isSuccess;
    private String errorMessage;
    private Boolean isAbnormal;
    private String abnormalType;
    private Boolean isProcessed;
    private Long processedBy;
    private LocalDateTime processedTime;
    private String processNote;
    private LocalDateTime createTime;
}
