package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionWithGradeDTO {
    private Long submissionId;
    private Long assignmentId;
    private Long studentId;
    private String studentName;
    private String studentUsername;
    private String className;
    private Integer submitCount;
    private String submitTime;
    private String fileOriginalName;
    private Long fileSize;
    private Boolean isGraded;
    private BigDecimal currentScore;
}
