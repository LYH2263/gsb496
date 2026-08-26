package com.homework.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class ExtensionRequestApproveDTO {
    @NotNull(message = "审批状态不能为空")
    private Boolean approved;

    private LocalDateTime approvedDeadline;

    private String approveComment;
}
