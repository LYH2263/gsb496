package com.homework.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "preview_history")
public class PreviewHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "submission_id", nullable = false)
    private Long submissionId;

    @Column(name = "file_name", length = 255)
    private String fileName;

    @Column(name = "preview_time")
    private LocalDateTime previewTime;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "page_count")
    private Integer pageCount;

    @Column(name = "last_page")
    private Integer lastPage;

    @PrePersist
    protected void onCreate() {
        previewTime = LocalDateTime.now();
        if (durationSeconds == null) {
            durationSeconds = 0;
        }
    }
}
