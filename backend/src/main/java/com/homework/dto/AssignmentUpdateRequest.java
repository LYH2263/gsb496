package com.homework.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class AssignmentUpdateRequest {
    @NotBlank(message = "作业标题不能为空")
    @Size(max = 200, message = "作业标题不能超过200个字符")
    private String title;

    @Size(max = 5000, message = "作业说明不能超过5000个字符")
    private String description;

    @NotBlank(message = "允许的文件类型不能为空")
    @Pattern(regexp = "^[a-z0-9]+(,[a-z0-9]+)*$", message = "文件类型格式不正确，应为小写字母和数字，用逗号分隔")
    private String allowedTypes;

    @NotNull(message = "文件大小限制不能为空")
    @Min(value = 1, message = "文件大小限制至少为1MB")
    @Max(value = 100, message = "文件大小限制最大为100MB")
    private Integer maxFileSizeMb;

    @NotNull(message = "提交次数限制不能为空")
    @Min(value = 1, message = "提交次数限制至少为1次")
    @Max(value = 10, message = "提交次数限制最大为10次")
    private Integer maxSubmitTimes;
}
