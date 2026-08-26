package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnnotationDTO {
    private Long id;
    private Long submissionId;
    private Long userId;
    private String userName;
    private Integer pageNumber;
    private String annotationType;
    private String color;
    private Float strokeWidth;
    private Float opacity;
    private String points;
    private String textContent;
    private Float xPosition;
    private Float yPosition;
    private Float width;
    private Float height;
    private String createTime;
    private String updateTime;
}
