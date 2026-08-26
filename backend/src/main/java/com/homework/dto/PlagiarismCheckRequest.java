package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlagiarismCheckRequest {
    private Long assignmentId;
    private String checkType;
    private List<Long> submissionIds;
    private Double similarityThreshold;
    private Boolean includeHistorical;
    private Boolean crossClassCheck;
}
