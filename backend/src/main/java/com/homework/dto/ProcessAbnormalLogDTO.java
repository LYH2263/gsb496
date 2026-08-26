package com.homework.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProcessAbnormalLogDTO {
    @NotNull(message = "日志ID不能为空")
    private Long logId;
    
    @NotBlank(message = "处理备注不能为空")
    private String processNote;
}
