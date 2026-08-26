package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlagiarismResultDTO {
    private Long id;
    private Long checkId;
    private Long submissionId;
    private Long studentId;
    private String studentName;
    private String studentUsername;
    private Long comparedSubmissionId;
    private Long comparedStudentId;
    private String comparedStudentName;
    private String comparedStudentUsername;
    private Double similarityScore;
    private String riskLevel;
    private List<SimilarSegmentDTO> similarSegments;
    private String extractedText;
    private String comparedExtractedText;
    private LocalDateTime checkTime;
    private String sourceType;
    private String fileOriginalName;
}
