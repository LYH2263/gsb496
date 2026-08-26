package com.homework.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "plagiarism_check")
public class PlagiarismCheck {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "assignment_id", nullable = false)
    private Long assignmentId;

    @Column(name = "check_type", length = 50, nullable = false)
    private String checkType;

    @Column(name = "status", length = 50, nullable = false)
    private String status;

    @Column(name = "total_submissions")
    private Integer totalSubmissions;

    @Column(name = "checked_count")
    private Integer checkedCount;

    @Column(name = "high_risk_count")
    private Integer highRiskCount;

    @Column(name = "medium_risk_count")
    private Integer mediumRiskCount;

    @Column(name = "low_risk_count")
    private Integer lowRiskCount;

    @Column(name = "similarity_threshold")
    private Double similarityThreshold;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @PrePersist
    protected void onCreate() {
        startTime = LocalDateTime.now();
        status = "PENDING";
        checkedCount = 0;
        highRiskCount = 0;
        mediumRiskCount = 0;
        lowRiskCount = 0;
    }
}
