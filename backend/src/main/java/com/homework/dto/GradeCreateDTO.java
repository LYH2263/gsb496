package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GradeCreateDTO {
    private Long submissionId;
    private Long assignmentId;
    private Long studentId;
    private String gradeType;
    private BigDecimal overallScore;
    private String overallComment;
    private List<DimensionGradeDTO> dimensionGrades;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class DimensionGradeDTO {
    private Long dimensionId;
    private BigDecimal score;
    private String comment;
}
