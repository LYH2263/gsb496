package com.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassStatusResponse {
    private List<StudentSubmissionStatus> submitted;
    private List<StudentSubmissionStatus> notSubmitted;
}
