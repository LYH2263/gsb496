package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassRanking {
    private Long classId;
    private String className;
    private Long studentCount;
    private Long submissionCount;
    private BigDecimal submissionRate;
    private BigDecimal averageScore;
    private Integer rank;
}
