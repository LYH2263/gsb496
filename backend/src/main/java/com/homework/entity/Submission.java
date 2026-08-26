package com.homework.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "submission")
public class Submission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "assignment_id", nullable = false)
    private Long assignmentId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "submit_count", nullable = false)
    private Integer submitCount;

    @Column(name = "file_original_name", length = 255)
    private String fileOriginalName;

    @Column(name = "file_storage_name", length = 255)
    private String fileStorageName;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "file_ext", length = 20)
    private String fileExt;

    @Column(name = "converted_pdf_name", length = 255)
    private String convertedPdfName;

    @Column(name = "convert_status", length = 50)
    private String convertStatus;

    @Column(name = "submit_time")
    private LocalDateTime submitTime;

    @PrePersist
    protected void onCreate() {
        submitTime = LocalDateTime.now();
    }
}
