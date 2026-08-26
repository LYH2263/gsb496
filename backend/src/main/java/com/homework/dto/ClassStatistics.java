package com.homework.dto;

import lombok.Data;

@Data
public class ClassStatistics {
    private Long classId;
    private String className;
    private Integer studentCount;
    private Double submissionRate;
    private Double avgSubmissionCount;
    private Integer totalAssignments;
    private Integer totalSubmissions;
}
