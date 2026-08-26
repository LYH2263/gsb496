package com.homework.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "plagiarism_result")
public class PlagiarismResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "check_id", nullable = false)
    private Long checkId;

    @Column(name = "submission_id", nullable = false)
    private Long submissionId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "compared_submission_id")
    private Long comparedSubmissionId;

    @Column(name = "compared_student_id")
    private Long comparedStudentId;

    @Column(name = "similarity_score", nullable = false)
    private Double similarityScore;

    @Column(name = "risk_level", length = 50)
    private String riskLevel;

    @Column(name = "similar_segments", columnDefinition = "TEXT")
    private String similarSegments;

    @Column(name = "extracted_text", columnDefinition = "TEXT")
    private String extractedText;

    @Column(name = "compared_extracted_text", columnDefinition = "TEXT")
    private String comparedExtractedText;

    @Column(name = "check_time")
    private LocalDateTime checkTime;

    @Column(name = "is_historical")
    private Boolean isHistorical;

    @Column(name = "source_type", length = 50)
    private String sourceType;

    @PrePersist
    protected void onCreate() {
        checkTime = LocalDateTime.now();
        isHistorical = false;
    }
}
