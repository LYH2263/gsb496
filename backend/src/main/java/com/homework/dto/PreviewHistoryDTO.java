package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PreviewHistoryDTO {
    private Long id;
    private Long submissionId;
    private Long userId;
    private String userName;
    private String fileName;
    private String previewTime;
    private Integer durationSeconds;
    private Integer pageCount;
    private Integer lastPage;
}
