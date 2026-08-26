package com.homework.dto;

import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class BatchApproveDTO {
    @NotEmpty(message = "申请ID列表不能为空")
    private List<Long> requestIds;

    @NotNull(message = "审批状态不能为空")
    private Boolean approved;

    private LocalDateTime approvedDeadline;

    private String approveComment;
}
