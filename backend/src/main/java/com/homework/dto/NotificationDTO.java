package com.homework.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NotificationDTO {

    private Long id;
    private Long userId;
    private String type;
    private String title;
    private String content;
    private Long relatedId;
    private String relatedType;
    private Boolean isRead;
    private LocalDateTime createTime;
    private String formattedTime;
}
