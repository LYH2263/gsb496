package com.homework.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class OperationStatisticsDTO {
    private Long totalCount;
    private Long abnormalCount;
    private Long successCount;
    private Long failCount;
    private List<Map<String, Object>> operationTypeDistribution;
    private List<Map<String, Object>> dailyTrend;
}
