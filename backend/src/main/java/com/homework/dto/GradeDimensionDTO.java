package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GradeDimensionDTO {
    private Long id;
    private Long assignmentId;
    private String name;
    private String description;
    private BigDecimal weight;
    private BigDecimal maxScore;
}
