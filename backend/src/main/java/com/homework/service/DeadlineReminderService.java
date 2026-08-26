package com.homework.service;

import com.homework.entity.Assignment;
import com.homework.entity.User;
import com.homework.repository.AssignmentRepository;
import com.homework.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class DeadlineReminderService {

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    @Scheduled(cron = "0 0 * * * *")
    public void checkDeadlinesAndSendReminders() {
        LocalDateTime now = LocalDateTime.now();
        List<Assignment> assignments = assignmentRepository.findAll();

        for (Assignment assignment : assignments) {
            if (assignment.getDeadline() == null) continue;

            long hoursUntilDeadline = ChronoUnit.HOURS.between(now, assignment.getDeadline());

            if (hoursUntilDeadline <= 24 && hoursUntilDeadline > 23) {
                sendReminder(assignment, "24小时");
            } else if (hoursUntilDeadline <= 12 && hoursUntilDeadline > 11) {
                sendReminder(assignment, "12小时");
            } else if (hoursUntilDeadline <= 1 && hoursUntilDeadline > 0) {
                sendReminder(assignment, "1小时");
            }
        }
    }

    private void sendReminder(Assignment assignment, String timeFrame) {
        List<User> students = userRepository.findByRole("ROLE_STUDENT");

        for (User student : students) {
            String title = "作业截止提醒";
            String content = String.format("作业「%s」将在%s后截止，请及时提交！", assignment.getTitle(), timeFrame);

            notificationService.createNotification(
                    createRequest(student.getId(), "DEADLINE_REMINDER", title, content, assignment.getId(), "ASSIGNMENT")
            );
        }
    }

    private com.homework.dto.CreateNotificationRequest createRequest(Long userId, String type, String title, String content, Long relatedId, String relatedType) {
        com.homework.dto.CreateNotificationRequest request = new com.homework.dto.CreateNotificationRequest();
        request.setUserId(userId);
        request.setType(type);
        request.setTitle(title);
        request.setContent(content);
        request.setRelatedId(relatedId);
        request.setRelatedType(relatedType);
        return request;
    }
}
