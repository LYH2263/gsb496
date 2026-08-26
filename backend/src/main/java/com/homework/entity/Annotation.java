package com.homework.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "annotation")
public class Annotation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "submission_id", nullable = false)
    private Long submissionId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "page_number", nullable = false)
    private Integer pageNumber;

    @Column(name = "annotation_type", length = 50)
    private String annotationType;

    @Column(name = "color", length = 20)
    private String color;

    @Column(name = "stroke_width")
    private Float strokeWidth;

    @Column(name = "opacity")
    private Float opacity;

    @Column(name = "points", columnDefinition = "TEXT")
    private String points;

    @Column(name = "text_content", columnDefinition = "TEXT")
    private String textContent;

    @Column(name = "x_position")
    private Float xPosition;

    @Column(name = "y_position")
    private Float yPosition;

    @Column(name = "width")
    private Float width;

    @Column(name = "height")
    private Float height;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}
