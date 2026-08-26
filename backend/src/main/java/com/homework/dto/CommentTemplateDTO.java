package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentTemplateDTO {
    private Long id;
    private Long assignmentId;
    private Long dimensionId;
    private String title;
    private String content;
    private BigDecimal scoreMin;
    private BigDecimal scoreMax;
}
