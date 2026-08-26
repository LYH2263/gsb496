package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlagiarismCheckResultDTO {
    private Long checkId;
    private Long assignmentId;
    private String checkType;
    private String status;
    private Integer totalSubmissions;
    private Integer checkedCount;
    private Integer highRiskCount;
    private Integer mediumRiskCount;
    private Integer lowRiskCount;
    private Double similarityThreshold;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<PlagiarismResultDTO> results;
}
