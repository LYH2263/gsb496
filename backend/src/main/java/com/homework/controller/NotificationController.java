package com.homework.controller;

import com.homework.dto.ApiResponse;
import com.homework.dto.CreateNotificationRequest;
import com.homework.dto.NotificationDTO;
import com.homework.dto.NotificationPreferenceDTO;
import com.homework.service.NotificationService;
import com.homework.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping
    public ApiResponse<Page<NotificationDTO>> getNotifications(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        Page<NotificationDTO> notifications = notificationService.getUserNotifications(userId, type, page, size);
        return ApiResponse.success(notifications);
    }

    @GetMapping("/unread/count")
    public ApiResponse<Long> getUnreadCount(HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        long count = notificationService.getUnreadCount(userId);
        return ApiResponse.success(count);
    }

    @GetMapping("/unread/recent")
    public ApiResponse<List<NotificationDTO>> getRecentUnread(
            @RequestParam(defaultValue = "5") int limit,
            HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        List<NotificationDTO> notifications = notificationService.getRecentUnreadNotifications(userId, limit);
        return ApiResponse.success(notifications);
    }

    @PutMapping("/{id}/read")
    public ApiResponse<Void> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return ApiResponse.success(null);
    }

    @PutMapping("/read-all")
    public ApiResponse<Void> markAllAsRead(HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        notificationService.markAllAsRead(userId);
        return ApiResponse.success(null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteNotification(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        notificationService.deleteNotification(userId, id);
        return ApiResponse.success(null);
    }

    @GetMapping("/preferences")
    public ApiResponse<NotificationPreferenceDTO> getPreferences(HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        NotificationPreferenceDTO preference = notificationService.getPreference(userId);
        return ApiResponse.success(preference);
    }

    @PutMapping("/preferences")
    public ApiResponse<NotificationPreferenceDTO> updatePreferences(
            @RequestBody NotificationPreferenceDTO dto,
            HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        NotificationPreferenceDTO updated = notificationService.updatePreference(userId, dto);
        return ApiResponse.success(updated);
    }

    @PostMapping
    public ApiResponse<NotificationDTO> createNotification(@RequestBody CreateNotificationRequest request) {
        NotificationDTO notification = notificationService.createNotification(request);
        return ApiResponse.success(notification);
    }

    private Long getUserIdFromToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            return jwtUtil.getUserIdFromToken(token);
        }
        throw new RuntimeException("未提供有效的认证令牌");
    }
}
