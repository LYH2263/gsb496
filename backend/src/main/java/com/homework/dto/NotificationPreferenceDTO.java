package com.homework.dto;

import lombok.Data;

@Data
public class NotificationPreferenceDTO {

    private Long userId;
    private Boolean assignmentPublishInApp;
    private Boolean assignmentPublishEmail;
    private Boolean assignmentPublishBrowser;
    private Boolean deadlineReminderInApp;
    private Boolean deadlineReminderEmail;
    private Boolean deadlineReminderBrowser;
    private Boolean gradePublishInApp;
    private Boolean gradePublishEmail;
    private Boolean gradePublishBrowser;
    private Boolean extensionResultInApp;
    private Boolean extensionResultEmail;
    private Boolean extensionResultBrowser;
    private Boolean systemAnnouncementInApp;
    private Boolean systemAnnouncementEmail;
    private Boolean systemAnnouncementBrowser;
    private Boolean reminder24h;
    private Boolean reminder12h;
    private Boolean reminder1h;
}
