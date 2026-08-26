package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GradeStatisticsDTO {
    private Long assignmentId;
    private String assignmentTitle;
    private Integer totalStudents;
    private Integer gradedCount;
    private Integer ungradedCount;
    private BigDecimal averageScore;
    private BigDecimal highestScore;
    private BigDecimal lowestScore;
    private BigDecimal passRate;
    private List<ScoreDistributionDTO> scoreDistribution;
    private Map<String, Integer> gradeLevelDistribution;
    private List<DimensionStatisticsDTO> dimensionStatistics;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class ScoreDistributionDTO {
    private String range;
    private Integer count;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class DimensionStatisticsDTO {
    private Long dimensionId;
    private String dimensionName;
    private BigDecimal averageScore;
    private BigDecimal highestScore;
    private BigDecimal lowestScore;
}
