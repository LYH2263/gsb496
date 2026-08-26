package com.homework.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "grade_history")
public class GradeHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "grade_id", nullable = false)
    private Long gradeId;

    @Column(name = "old_score", precision = 10, scale = 2)
    private BigDecimal oldScore;

    @Column(name = "new_score", precision = 10, scale = 2)
    private BigDecimal newScore;

    @Column(name = "old_comment", columnDefinition = "TEXT")
    private String oldComment;

    @Column(name = "new_comment", columnDefinition = "TEXT")
    private String newComment;

    @Column(name = "modified_by", nullable = false)
    private Long modifiedBy;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
}
