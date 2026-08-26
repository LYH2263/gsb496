package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GradeDetailDTO {
    private Long id;
    private Long submissionId;
    private Long assignmentId;
    private String assignmentTitle;
    private Long studentId;
    private String studentName;
    private String studentUsername;
    private Long graderId;
    private String graderName;
    private BigDecimal overallScore;
    private String gradeLevel;
    private String gradeType;
    private String overallComment;
    private List<DimensionGradeDetailDTO> dimensionGrades;
    private LocalDateTime gradedTime;
    private LocalDateTime updateTime;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class DimensionGradeDetailDTO {
    private Long dimensionId;
    private String dimensionName;
    private BigDecimal score;
    private BigDecimal maxScore;
    private BigDecimal weight;
    private String comment;
}
