package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionInfo {
    private Long id;
    private Integer submitCount;
    private String fileOriginalName;
    private Long fileSize;
    private String fileExt;
    private String submitTime;
    private Long studentId;
    private String convertedPdfName;
    private String convertStatus;
}
