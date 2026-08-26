package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SimilarSegmentDTO {
    private String text1;
    private String text2;
    private Integer startIndex1;
    private Integer endIndex1;
    private Integer startIndex2;
    private Integer endIndex2;
    private Double similarity;
}
