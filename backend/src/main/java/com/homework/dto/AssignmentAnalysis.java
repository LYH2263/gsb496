package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentAnalysis {
    private Long assignmentId;
    private String title;
    private Long totalStudents;
    private Long submittedCount;
    private Long gradedCount;
    private BigDecimal submissionRate;
    private BigDecimal averageScore;
    private BigDecimal highestScore;
    private BigDecimal lowestScore;
    private List<TimeDistribution> timeDistribution;
    private List<ScoreDistribution> scoreDistribution;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeDistribution {
        private String period;
        private Long count;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScoreDistribution {
        private String range;
        private Long count;
    }
}
