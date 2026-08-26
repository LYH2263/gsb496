package com.homework.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OperationLogQueryDTO {
    private Long userId;
    private String operationType;
    private String operationModule;
    private Boolean isAbnormal;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer page = 0;
    private Integer size = 20;
}
