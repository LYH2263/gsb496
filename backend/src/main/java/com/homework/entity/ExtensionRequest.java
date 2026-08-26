package com.homework.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "extension_request")
public class ExtensionRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "assignment_id", nullable = false)
    private Long assignmentId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "reason", columnDefinition = "TEXT", nullable = false)
    private String reason;

    @Column(name = "requested_deadline", nullable = false)
    private LocalDateTime requestedDeadline;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private RequestStatus status;

    @Column(name = "approved_deadline")
    private LocalDateTime approvedDeadline;

    @Column(name = "approver_id")
    private Long approverId;

    @Column(name = "approve_comment", columnDefinition = "TEXT")
    private String approveComment;

    @Column(name = "request_time")
    private LocalDateTime requestTime;

    @Column(name = "approve_time")
    private LocalDateTime approveTime;

    @PrePersist
    protected void onCreate() {
        requestTime = LocalDateTime.now();
        if (status == null) {
            status = RequestStatus.PENDING;
        }
    }

    public enum RequestStatus {
        PENDING,
        APPROVED,
        REJECTED
    }
}
