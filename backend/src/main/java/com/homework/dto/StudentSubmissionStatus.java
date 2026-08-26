package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentSubmissionStatus {
    private Long studentId;
    private String studentName;
    private String username;
    private Boolean hasSubmitted;
    private String latestSubmitTime;
    private Integer submitCount;
    private Integer maxSubmitTimes;
}
