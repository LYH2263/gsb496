package com.homework.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StudentDTO {
    private Long id;
    private String username;
    private String name;
    private Long classId;
    private String className;
    private LocalDateTime createTime;
    private Integer submissionCount;
    private Double submissionRate;
}
