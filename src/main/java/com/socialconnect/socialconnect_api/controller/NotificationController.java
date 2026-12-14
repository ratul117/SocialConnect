
package com.socialconnect.socialconnect_api.controller;

import com.socialconnect.socialconnect_api.entity.Notification;
import com.socialconnect.socialconnect_api.service.NotificationService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // Get all notifications
    @GetMapping
    public List<Notification> getMyNotifications(
            Authentication authentication) {

        return notificationService.getMyNotifications(
                authentication.getName());
    }

    // Get unread notifications
    @GetMapping("/unread")
    public List<Notification> getUnreadNotifications(
            Authentication authentication) {

        return notificationService.getUnreadNotifications(
                authentication.getName());
    }

    // Count unread notifications
    @GetMapping("/unread/count")
    public Map<String, Long> getUnreadCount(
            Authentication authentication) {

        return Map.of(
                "unreadCount",
                notificationService.getUnreadCount(
                        authentication.getName())
        );
    }

    // Mark notification as read
    @PutMapping("/{id}/read")
    public Notification markAsRead(
            @PathVariable Long id,
            Authentication authentication) {

        return notificationService.markAsRead(
                id,
                authentication.getName());
    }

    // Delete notification
    @DeleteMapping("/{id}")
    public Map<String, String> deleteNotification(
            @PathVariable Long id,
            Authentication authentication) {

        notificationService.deleteNotification(
                id,
                authentication.getName());

        return Map.of("message", "Notification deleted successfully!");
    }
}
