package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfile {
    private Long studentId;
    private String username;
    private String name;
    private String className;
    private Long totalSubmissions;
    private Long assignmentCount;
    private BigDecimal submissionRate;
    private BigDecimal averageScore;
    private Integer activityScore;
    private List<SubmissionRecord> submissionHistory;
    private List<ScoreTrend> scoreTrend;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubmissionRecord {
        private Long assignmentId;
        private String assignmentTitle;
        private String submitTime;
        private Integer submitCount;
        private BigDecimal score;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScoreTrend {
        private String date;
        private BigDecimal score;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentSummary {
        private Long studentId;
        private String username;
        private String name;
        private String className;
        private BigDecimal submissionRate;
        private BigDecimal averageScore;
    }
}
