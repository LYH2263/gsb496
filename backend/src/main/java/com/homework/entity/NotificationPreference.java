package com.homework.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "notification_preference")
public class NotificationPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "assignment_publish_in_app", nullable = false)
    private Boolean assignmentPublishInApp = true;

    @Column(name = "assignment_publish_email", nullable = false)
    private Boolean assignmentPublishEmail = false;

    @Column(name = "assignment_publish_browser", nullable = false)
    private Boolean assignmentPublishBrowser = true;

    @Column(name = "deadline_reminder_in_app", nullable = false)
    private Boolean deadlineReminderInApp = true;

    @Column(name = "deadline_reminder_email", nullable = false)
    private Boolean deadlineReminderEmail = false;

    @Column(name = "deadline_reminder_browser", nullable = false)
    private Boolean deadlineReminderBrowser = true;

    @Column(name = "grade_publish_in_app", nullable = false)
    private Boolean gradePublishInApp = true;

    @Column(name = "grade_publish_email", nullable = false)
    private Boolean gradePublishEmail = true;

    @Column(name = "grade_publish_browser", nullable = false)
    private Boolean gradePublishBrowser = true;

    @Column(name = "extension_result_in_app", nullable = false)
    private Boolean extensionResultInApp = true;

    @Column(name = "extension_result_email", nullable = false)
    private Boolean extensionResultEmail = true;

    @Column(name = "extension_result_browser", nullable = false)
    private Boolean extensionResultBrowser = true;

    @Column(name = "system_announcement_in_app", nullable = false)
    private Boolean systemAnnouncementInApp = true;

    @Column(name = "system_announcement_email", nullable = false)
    private Boolean systemAnnouncementEmail = true;

    @Column(name = "system_announcement_browser", nullable = false)
    private Boolean systemAnnouncementBrowser = true;

    @Column(name = "reminder_24h", nullable = false)
    private Boolean reminder24h = true;

    @Column(name = "reminder_12h", nullable = false)
    private Boolean reminder12h = true;

    @Column(name = "reminder_1h", nullable = false)
    private Boolean reminder1h = true;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}
