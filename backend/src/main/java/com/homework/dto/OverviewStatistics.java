package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OverviewStatistics {
    private Long totalStudents;
    private Long totalAssignments;
    private Long totalSubmissions;
    private BigDecimal averageSubmissionRate;
    private Long gradedCount;
    private BigDecimal averageScore;
}
