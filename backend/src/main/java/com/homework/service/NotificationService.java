package com.homework.service;

import com.homework.dto.CreateNotificationRequest;
import com.homework.dto.NotificationDTO;
import com.homework.dto.NotificationPreferenceDTO;
import com.homework.entity.Notification;
import com.homework.entity.NotificationPreference;
import com.homework.repository.NotificationPreferenceRepository;
import com.homework.repository.NotificationRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private NotificationPreferenceRepository preferenceRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public NotificationDTO createNotification(CreateNotificationRequest request) {
        Notification notification = new Notification();
        BeanUtils.copyProperties(request, notification);
        notification.setIsRead(false);
        notification.setCreateTime(LocalDateTime.now());

        Notification saved = notificationRepository.save(notification);
        NotificationDTO dto = convertToDTO(saved);

        messagingTemplate.convertAndSend("/topic/notifications/" + request.getUserId(), dto);

        return dto;
    }

    public void createNotificationForAllStudents(String type, String title, String content, Long relatedId, String relatedType) {
    }

    public Page<NotificationDTO> getUserNotifications(Long userId, String type, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Notification> notifications;

        if (type != null && !type.isEmpty()) {
            notifications = notificationRepository.findByUserIdAndType(userId, type, pageable);
        } else {
            notifications = notificationRepository.findByUserId(userId, pageable);
        }

        return notifications.map(this::convertToDTO);
    }

    public List<NotificationDTO> getRecentUnreadNotifications(Long userId, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<Notification> notifications = notificationRepository.findUnreadByUserId(userId, pageable);
        return notifications.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countUnreadByUserId(userId);
    }

    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.markAsRead(notificationId);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsRead(userId);
    }

    @Transactional
    public void deleteNotification(Long userId, Long notificationId) {
        notificationRepository.deleteByUserIdAndId(userId, notificationId);
    }

    public NotificationPreferenceDTO getPreference(Long userId) {
        Optional<NotificationPreference> opt = preferenceRepository.findByUserId(userId);
        if (opt.isPresent()) {
            return convertToPreferenceDTO(opt.get());
        }
        NotificationPreference preference = createDefaultPreference(userId);
        return convertToPreferenceDTO(preference);
    }

    @Transactional
    public NotificationPreferenceDTO updatePreference(Long userId, NotificationPreferenceDTO dto) {
        Optional<NotificationPreference> opt = preferenceRepository.findByUserId(userId);
        NotificationPreference preference;

        if (opt.isPresent()) {
            preference = opt.get();
        } else {
            preference = new NotificationPreference();
            preference.setUserId(userId);
        }

        updatePreferenceFromDTO(preference, dto);
        NotificationPreference saved = preferenceRepository.save(preference);
        return convertToPreferenceDTO(saved);
    }

    private NotificationPreference createDefaultPreference(Long userId) {
        NotificationPreference preference = new NotificationPreference();
        preference.setUserId(userId);
        return preferenceRepository.save(preference);
    }

    private NotificationDTO convertToDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        BeanUtils.copyProperties(notification, dto);
        dto.setFormattedTime(notification.getCreateTime().format(FORMATTER));
        return dto;
    }

    private NotificationPreferenceDTO convertToPreferenceDTO(NotificationPreference preference) {
        NotificationPreferenceDTO dto = new NotificationPreferenceDTO();
        BeanUtils.copyProperties(preference, dto);
        return dto;
    }

    private void updatePreferenceFromDTO(NotificationPreference preference, NotificationPreferenceDTO dto) {
        if (dto.getAssignmentPublishInApp() != null) preference.setAssignmentPublishInApp(dto.getAssignmentPublishInApp());
        if (dto.getAssignmentPublishEmail() != null) preference.setAssignmentPublishEmail(dto.getAssignmentPublishEmail());
        if (dto.getAssignmentPublishBrowser() != null) preference.setAssignmentPublishBrowser(dto.getAssignmentPublishBrowser());
        if (dto.getDeadlineReminderInApp() != null) preference.setDeadlineReminderInApp(dto.getDeadlineReminderInApp());
        if (dto.getDeadlineReminderEmail() != null) preference.setDeadlineReminderEmail(dto.getDeadlineReminderEmail());
        if (dto.getDeadlineReminderBrowser() != null) preference.setDeadlineReminderBrowser(dto.getDeadlineReminderBrowser());
        if (dto.getGradePublishInApp() != null) preference.setGradePublishInApp(dto.getGradePublishInApp());
        if (dto.getGradePublishEmail() != null) preference.setGradePublishEmail(dto.getGradePublishEmail());
        if (dto.getGradePublishBrowser() != null) preference.setGradePublishBrowser(dto.getGradePublishBrowser());
        if (dto.getExtensionResultInApp() != null) preference.setExtensionResultInApp(dto.getExtensionResultInApp());
        if (dto.getExtensionResultEmail() != null) preference.setExtensionResultEmail(dto.getExtensionResultEmail());
        if (dto.getExtensionResultBrowser() != null) preference.setExtensionResultBrowser(dto.getExtensionResultBrowser());
        if (dto.getSystemAnnouncementInApp() != null) preference.setSystemAnnouncementInApp(dto.getSystemAnnouncementInApp());
        if (dto.getSystemAnnouncementEmail() != null) preference.setSystemAnnouncementEmail(dto.getSystemAnnouncementEmail());
        if (dto.getSystemAnnouncementBrowser() != null) preference.setSystemAnnouncementBrowser(dto.getSystemAnnouncementBrowser());
        if (dto.getReminder24h() != null) preference.setReminder24h(dto.getReminder24h());
        if (dto.getReminder12h() != null) preference.setReminder12h(dto.getReminder12h());
        if (dto.getReminder1h() != null) preference.setReminder1h(dto.getReminder1h());
    }
}
