package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DimensionGradeDTO {
    private Long dimensionId;
    private BigDecimal score;
    private String comment;
}
