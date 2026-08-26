package com.homework.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class ExtensionRequestCreateDTO {
    @NotNull(message = "作业ID不能为空")
    private Long assignmentId;

    @NotBlank(message = "延期原因不能为空")
    private String reason;

    @NotNull(message = "期望延期截止时间不能为空")
    private LocalDateTime requestedDeadline;
}
