package com.homework.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ExtensionRequestDetailDTO {
    private Long id;
    private Long assignmentId;
    private String assignmentTitle;
    private Long studentId;
    private String studentUsername;
    private String studentName;
    private String reason;
    private LocalDateTime requestedDeadline;
    private String status;
    private LocalDateTime approvedDeadline;
    private Long approverId;
    private String approverName;
    private String approveComment;
    private LocalDateTime requestTime;
    private LocalDateTime approveTime;
    private LocalDateTime originalDeadline;
}
