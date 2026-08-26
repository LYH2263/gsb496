package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PreviewResponse {
    private Long submissionId;
    private String fileName;
    private String fileType;
    private String previewUrl;
    private String convertedUrl;
    private Integer pageCount;
    private Boolean needConvert;
    private String convertStatus;
    private Long fileSize;
}
