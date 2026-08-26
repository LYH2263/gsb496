package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DimensionGradeDetailDTO {
    private Long dimensionId;
    private String dimensionName;
    private BigDecimal score;
    private BigDecimal maxScore;
    private BigDecimal weight;
    private String comment;
}
